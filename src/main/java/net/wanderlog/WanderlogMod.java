package net.wanderlog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.wanderlog.core.WanderlogConfig;
import net.wanderlog.game.ExportCommand;
import net.wanderlog.game.WanderlogEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WanderlogMod implements ModInitializer {
	public static final String MOD_ID = "wanderlog";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static volatile WanderlogConfig config = WanderlogConfig.defaults();

	public static WanderlogConfig config() {
		return config;
	}

	@Override
	public void onInitialize() {
		config = loadConfig();
		WanderlogEvents.register();
		CommandRegistrationCallback.EVENT.register(ExportCommand::register);
		LOGGER.info("Wanderlog loaded (journal language: {})", config.language());
	}

	private static WanderlogConfig loadConfig() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("wanderlog.json");
		try {
			if (!Files.exists(file)) {
				Files.writeString(file, WanderlogConfig.defaultFileContent(), StandardCharsets.UTF_8);
				return WanderlogConfig.defaults();
			}
			String json = Files.readString(file, StandardCharsets.UTF_8);
			WanderlogConfig parsed = WanderlogConfig.parse(json);
			if (json.isBlank() || !json.trim().startsWith("{")) {
				LOGGER.warn("config/wanderlog.json is not valid, using the default settings");
			}
			return parsed;
		} catch (IOException e) {
			LOGGER.warn("Could not read config/wanderlog.json, using the default settings", e);
			return WanderlogConfig.defaults();
		}
	}
}
