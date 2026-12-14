package net.quillfarer.client;

/**
 * The few drawing operations the journal screen needs. Each supported Minecraft version implements it in
 * {@code src/clientcompat/<variant>} because the GUI drawing API changes between versions.
 */
public interface Painter {
	/** Draws a rectangle of the journal texture sheet ({@code textures/gui/journal.png}) at screen position x, y. */
	void sheet(int x, int y, int u, int v, int width, int height);

	/** Draws text without shadow. {@code argb} must have its alpha byte set (0xFF......). */
	void text(String text, int x, int y, int argb);
}
