package net.quillfarer.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** Small differences of Minecraft 26.1.2 that are not about drawing. */
final class ClientCompat {
	private ClientCompat() {
	}

	static void open(Minecraft client, Screen screen) {
		client.setScreen(screen);
	}

	static void pageTurn(Minecraft client) {
		client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
	}
}
