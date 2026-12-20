package com.example.chatbridge;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

/**
 * Sends chat lines to a Discord webhook, one at a time on a background thread, spaced out so the
 * game never waits on the network and so the webhook is never hit faster than Discord allows.
 */
public final class DiscordSender {
	private DiscordSender() {}

	private record Line(String username, String content) {}

	private static final Gson GSON = new Gson();
	private static final HttpClient HTTP = HttpClient.newBuilder()
		.connectTimeout(Duration.ofSeconds(5))
		.build();

	private static final BlockingQueue<Line> QUEUE = new LinkedBlockingQueue<>(500);
	private static final ScheduledExecutorService WORKER = Executors.newSingleThreadScheduledExecutor(r -> {
		Thread t = new Thread(r, "chatbridge-sender");
		t.setDaemon(true);
		return t;
	});

	static {
		// One request every 400ms stays safely under Discord's per-webhook rate limit.
		WORKER.scheduleWithFixedDelay(DiscordSender::drainOne, 500, 400, TimeUnit.MILLISECONDS);
	}

	public static void queue(String username, String content) {
		if (content == null || content.isBlank()) return;
		if (content.length() > 1900) content = content.substring(0, 1900) + "...";
		QUEUE.offer(new Line(username == null || username.isBlank() ? "Unknown" : username, content));
	}

	private static void drainOne() {
		String url = ChatBridgeConfig.get().webhookUrl;
		if (url == null || url.isBlank()) {
			QUEUE.clear();
			return;
		}
		Line line = QUEUE.poll();
		if (line == null) return;

		JsonObject body = new JsonObject();
		body.addProperty("content", line.content());
		body.addProperty("username", line.username());

		try {
			HttpRequest request = HttpRequest.newBuilder(URI.create(url))
				.timeout(Duration.ofSeconds(8))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body), StandardCharsets.UTF_8))
				.build();
			HttpResponse<Void> response = HTTP.send(request, HttpResponse.BodyHandlers.discarding());
			if (response.statusCode() >= 300) {
				ChatBridgeClient.LOGGER.warn("Discord webhook returned {}", response.statusCode());
			}
		} catch (Exception e) {
			ChatBridgeClient.LOGGER.warn("Could not reach Discord: {}", e.toString());
		}
	}
}
