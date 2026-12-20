package com.example.chatbridge;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Opened with the ChatBridge keybind (Controls > Key Binds > ChatBridge). */
public class ChatBridgeSettingsScreen extends Screen {
	private TextFieldWidget passwordField;
	private boolean passwordVisible = false;

	public ChatBridgeSettingsScreen() {
		super(Text.literal("ChatBridge Settings"));
	}

	@Override
	protected void init() {
		ChatBridgeConfig.Data config = ChatBridgeConfig.get();
		int centerX = this.width / 2;
		int y = this.height / 2 - 40;

		this.addDrawableChild(CyclingButtonWidget.onOffBuilder(config.autoLoginEnabled)
			.build(centerX - 100, y, 200, 20, Text.literal("Auto Login"),
				(button, value) -> config.autoLoginEnabled = value));

		y += 24;
		this.addDrawableChild(CyclingButtonWidget.onOffBuilder(config.playerHideEnabled)
			.build(centerX - 100, y, 200, 20, Text.literal("Player Hide"),
				(button, value) -> config.playerHideEnabled = value));

		y += 24;
		this.addDrawableChild(CyclingButtonWidget.onOffBuilder(config.fullbrightEnabled)
			.build(centerX - 100, y, 200, 20, Text.literal("Fullbright"),
				(button, value) -> config.fullbrightEnabled = value));

		y += 24;
		passwordField = new TextFieldWidget(this.textRenderer, centerX - 100, y, 170, 20, Text.literal("Password"));
		passwordField.setMaxLength(128);
		passwordField.setText(config.loginPassword);
		applyMask();
		this.addDrawableChild(passwordField);

		ButtonWidget toggleVisibility = ButtonWidget.builder(Text.literal("Show"), button -> {
			passwordVisible = !passwordVisible;
			applyMask();
			button.setMessage(Text.literal(passwordVisible ? "Hide" : "Show"));
		}).dimensions(centerX + 74, y, 26, 20).build();
		this.addDrawableChild(toggleVisibility);

		y += 24;
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Save"), button -> {
			config.loginPassword = passwordField.getText();
			ChatBridgeConfig.save();
			this.close();
		}).dimensions(centerX - 100, y, 95, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), button -> this.close())
			.dimensions(centerX + 5, y, 95, 20).build());
	}

	// Shows dots instead of the real password unless the eye/"Show" button was pressed.
	private void applyMask() {
		passwordField.setRenderTextProvider((text, firstCharacterIndex) ->
			Text.literal(passwordVisible ? text : "*".repeat(text.length())).asOrderedText());
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
