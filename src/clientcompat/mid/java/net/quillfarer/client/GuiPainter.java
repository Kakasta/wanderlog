package net.quillfarer.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;

/** Draws the journal with the GUI API of Minecraft 26.3 and 26.2. */
final class GuiPainter implements Painter {
	private final GuiGraphicsExtractor graphics;
	private final Font font;

	GuiPainter(GuiGraphicsExtractor graphics, Font font) {
		this.graphics = graphics;
		this.font = font;
	}

	@Override
	public void sheet(int x, int y, int u, int v, int width, int height) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, JournalView.SHEET, x, y, (float) u, (float) v, width, height,
				JournalView.SHEET_W, JournalView.SHEET_H);
	}

	@Override
	public void text(String text, int x, int y, int argb) {
		graphics.text(font, text, x, y, argb, false);
	}
}
