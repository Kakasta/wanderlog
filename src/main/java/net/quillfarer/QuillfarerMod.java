package net.quillfarer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.quillfarer.core.QuillfarerConfig;
import net.quillfarer.game.ExportCommand;
import net.quillfarer.game.QuillfarerEvents;
import net.quillfarer.game.TestCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QuillfarerMod implements ModInitializer {
	public static final String MOD_ID = "quillfarer";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static volatile QuillfarerConfig config = QuillfarerConfig.defaults();

	public static QuillfarerConfig config() {
		return config;
	}

	@Override
	public void onInitialize() {
		config = loadConfig();
		QuillfarerEvents.register();
		CommandRegistrationCallback.EVENT.register(ExportCommand::register);
		CommandRegistrationCallback.EVENT.register(TestCommand::register);
		LOGGER.info("Quillfarer loaded (journal language: {})", config.language());
	}

	private static QuillfarerConfig loadConfig() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("quillfarer.json");
		try {
			if (!Files.exists(file)) {
				Files.writeString(file, QuillfarerConfig.defaultFileContent(), StandardCharsets.UTF_8);
				return QuillfarerConfig.defaults();
			}
			String json = Files.readString(file, StandardCharsets.UTF_8);
			QuillfarerConfig parsed = QuillfarerConfig.parse(json);
			if (json.isBlank() || !json.trim().startsWith("{")) {
				LOGGER.warn("config/quillfarer.json is not valid, using the default settings");
			}
			return parsed;
		} catch (IOException e) {
			LOGGER.warn("Could not read config/quillfarer.json, using the default settings", e);
			return QuillfarerConfig.defaults();
		}
	}
}
