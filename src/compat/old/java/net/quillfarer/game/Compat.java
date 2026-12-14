package net.quillfarer.game;

import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;

/** Game API differences between Minecraft versions. This is the variant for 26.1 and 26.2. */
final class Compat {
	private Compat() {
	}

	static Holder<Biome> biomeAt(ServerLevel level, BlockPos pos) {
		return level.getBiome(pos);
	}

	static Component title(DisplayInfo display) {
		return display.getTitle();
	}

	static boolean isTask(DisplayInfo display) {
		return display.getType() == AdvancementType.TASK;
	}
}
