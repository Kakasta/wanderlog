package net.wanderlog;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WanderlogMod implements ModInitializer {
	public static final String MOD_ID = "wanderlog";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Wanderlog loaded");
	}
}
