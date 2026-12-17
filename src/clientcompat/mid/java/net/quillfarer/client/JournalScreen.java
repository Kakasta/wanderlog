package net.quillfarer.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.quillfarer.QuillfarerMod;

/** The journal screen. This copy is for Minecraft 26.3 and 26.2: only the render method signature differs between versions. */
public final class JournalScreen extends Screen {
	private static final int KEY_LEFT = 263;
	private static final int KEY_RIGHT = 262;
	private static final int KEY_A = 65;
	private static final int KEY_D = 68;
	private static final int KEY_PAGE_UP = 266;
	private static final int KEY_PAGE_DOWN = 267;
	private static final int KEY_HOME = 268;
	private static final int KEY_END = 269;
	private static final int KEY_1 = 49;
	private static final int KEY_KP_1 = 320;
	private static final int BUTTON_H = 20;
	private static final int SIDE_BUTTON_W = 74;
	private static final int GAP = 4;

	private final JournalView view;
	private Button previous;
	private Button next;
	private Button filter;
	private int renderedMouseX = -1;
	private int renderedMouseY = -1;
	private int clicksLogged;

	public JournalScreen(JournalView view) {
		super(Component.translatable("quillfarer.ui.title"));
		this.view = view;
		QuillfarerMod.LOGGER.info("Quillfarer screen opened: {} entries, {} spreads", view.totalEntries(), view.spreadCount());
	}

	@Override
	protected void init() {
		view.layout(this.width, this.height);
		int left = view.left();
		int top = view.buttonRowTop(this.height, BUTTON_H);
		int book = JournalView.bookWidth();
		previous = addRenderableWidget(Button.builder(Component.translatable("quillfarer.ui.prev"), button -> turn(-1))
				.bounds(left, top, SIDE_BUTTON_W, BUTTON_H).build());
		filter = addRenderableWidget(Button.builder(Component.empty(), button -> changed(view.cycleFilter(1)))
				.bounds(left + SIDE_BUTTON_W + GAP, top, book - 2 * SIDE_BUTTON_W - 2 * GAP, BUTTON_H).build());
		next = addRenderableWidget(Button.builder(Component.translatable("quillfarer.ui.next"), button -> turn(1))
				.bounds(left + book - SIDE_BUTTON_W, top, SIDE_BUTTON_W, BUTTON_H).build());
		refreshButtons();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		renderedMouseX = mouseX;
		renderedMouseY = mouseY;
		view.render(new GuiPainter(graphics, this.font), mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		// The click is matched against the position the renderer drew the hover with (known to be right) as well as
		// against the event position, and the mouse button is not tested: vanilla widgets below do their own check.
		boolean byHover = view.click(renderedMouseX, renderedMouseY);
		boolean byEvent = !byHover && view.click(event.x(), event.y());
		if (clicksLogged < 8) {
			clicksLogged++;
			QuillfarerMod.LOGGER.info("Quillfarer screen click: button={} event=({}, {}) hover=({}, {}) used by the book art: hover={} event={}",
					event.button(), event.x(), event.y(), renderedMouseX, renderedMouseY, byHover, byEvent);
		}
		if (byHover || byEvent) {
			changed(true);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (scrollY != 0 && turn(scrollY > 0 ? -1 : 1)) {
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();
		int direction = key == KEY_LEFT || key == KEY_A || key == KEY_PAGE_UP ? -1
				: key == KEY_RIGHT || key == KEY_D || key == KEY_PAGE_DOWN ? 1 : 0;
		if (direction != 0) {
			turn(direction);
			return true;
		}
		if (key == KEY_HOME || key == KEY_END) {
			changed(view.jump(key == KEY_END));
			return true;
		}
		int filterKey = key >= KEY_1 && key < KEY_1 + 7 ? key - KEY_1 : key >= KEY_KP_1 && key < KEY_KP_1 + 7 ? key - KEY_KP_1 : -1;
		if (filterKey >= 0) {
			changed(view.selectFilter(filterKey));
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private boolean turn(int direction) {
		boolean moved = view.turn(direction);
		changed(moved);
		return moved;
	}

	/** Called after anything that may have changed the view: plays the page sound and updates the buttons. */
	private void changed(boolean didChange) {
		if (didChange) {
			ClientCompat.pageTurn(this.minecraft);
		}
		refreshButtons();
	}

	private void refreshButtons() {
		if (previous == null) {
			return;
		}
		previous.active = view.canTurn(-1);
		next.active = view.canTurn(1);
		filter.setMessage(Component.translatable("quillfarer.ui.filter.button", view.filterTitle()));
	}
}
