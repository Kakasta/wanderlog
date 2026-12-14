package net.quillfarer.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** The journal screen. This copy is for Minecraft 26.3 and 26.2: only the render method signature differs between versions. */
public final class JournalScreen extends Screen {
	private static final int KEY_LEFT = 263;
	private static final int KEY_RIGHT = 262;
	private static final int KEY_A = 65;
	private static final int KEY_D = 68;

	private final JournalView view;

	public JournalScreen(JournalView view) {
		super(Component.translatable("quillfarer.ui.title"));
		this.view = view;
	}

	@Override
	protected void init() {
		view.layout(this.width, this.height);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		view.render(new GuiPainter(graphics, this.font), mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.isLeftMouse() && view.click(event.x(), event.y())) {
			ClientCompat.pageTurn(this.minecraft);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (scrollY != 0 && view.turn(scrollY > 0 ? -1 : 1)) {
			ClientCompat.pageTurn(this.minecraft);
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = event.input();
		int direction = key == KEY_LEFT || key == KEY_A ? -1 : key == KEY_RIGHT || key == KEY_D ? 1 : 0;
		if (direction != 0 && view.turn(direction)) {
			ClientCompat.pageTurn(this.minecraft);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
