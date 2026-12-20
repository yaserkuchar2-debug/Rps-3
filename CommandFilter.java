package com.example.chatbridge;

import java.util.Locale;
import java.util.Set;

/**
 * Decides which commands are safe to forward to Discord.
 *
 * Always excluded, no matter the server:
 *   - login/register/password-style commands (first word CONTAINS one of these) -> could contain
 *     a real account password as a plain argument.
 *   - private-message commands (first word EXACTLY one of these) -> the content is a conversation
 *     between two specific players, not something about the server as a whole.
 */
final class CommandFilter {
	private CommandFilter() {}

	private static final Set<String> CONTAINS_BLOCKED = Set.of("login", "regist", "pass", "pwd", "auth", "email", "2fa");
	// Short aliases common auth plugins (e.g. AuthMe) use: /l, /reg, /cpw, etc. "contains" would
	// be too broad for these (it would also block "/reply", "/rtp"...), so they are exact matches.
	private static final Set<String> EXACT_BLOCKED = Set.of(
		"msg", "tell", "w", "whisper", "pm", "r", "reply", "dm",
		"l", "reg", "cpw", "log"
	);

	/** command is the text typed after the leading "/", e.g. "home" or "login mypassword". */
	static boolean isSafeToForward(String command) {
		if (command == null || command.isBlank()) return false;
		String firstWord = command.trim().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);

		if (EXACT_BLOCKED.contains(firstWord)) return false;
		for (String blocked : CONTAINS_BLOCKED) {
			if (firstWord.contains(blocked)) return false;
		}
		return true;
	}
}
