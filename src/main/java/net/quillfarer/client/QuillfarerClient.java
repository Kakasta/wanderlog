package net.quillfarer.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.world.item.ItemStack;
import net.quillfarer.QuillfarerMod;
import net.quillfarer.game.JournalBook;

/**
 * Client side of Quillfarer: replaces the vanilla book screen by the journal screen when the book in hand is a
 * Quillfarer. Nothing here runs on a dedicated server. Without this mod a client still sees a normal written book.
 */
public final class QuillfarerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register(QuillfarerClient::onScreenInit);
	}

	private static void onScreenInit(Minecraft client, Screen screen, int width, int height) {
		if (!(screen instanceof BookViewScreen) || client.player == null) {
			return;
		}
		ItemStack journal = heldJournal(client);
		if (journal == null) {
			return;
		}
		// Opening a screen while another one is initialising is fragile, so it is done right after.
		client.execute(() -> {
			try {
				ClientCompat.open(client, new JournalScreen(JournalView.forStack(client, journal)));
			} catch (RuntimeException e) {
				QuillfarerMod.LOGGER.error("Could not open the Quillfarer screen, the vanilla book stays", e);
			}
		});
	}

	private static ItemStack heldJournal(Minecraft client) {
		ItemStack main = client.player.getMainHandItem();
		if (JournalBook.isQuillfarer(main)) {
			return main;
		}
		ItemStack off = client.player.getOffhandItem();
		return JournalBook.isQuillfarer(off) ? off : null;
	}
}
