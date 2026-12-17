package net.quillfarer.game;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.WrittenBookContent;
import net.quillfarer.core.JournalState;
import net.quillfarer.core.Messages;
import net.quillfarer.core.PageBuilder;
import net.quillfarer.core.QuillfarerConfig;

/** Reads and writes the journal stored inside a Quillfarer item (a vanilla written book with custom data). */
public final class JournalBook {
	/** Set by the crafting recipe in data/quillfarer/recipe/quillfarer.json. */
	static final String MARKER_KEY = "quillfarer_book";
	static final String STATE_KEY = "quillfarer_state";

	private JournalBook() {
	}

	/** A new, empty Quillfarer, identical to the result of the crafting recipe (see data/quillfarer/recipe). */
	public static ItemStack create(QuillfarerConfig config, String authorName) {
		ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(MARKER_KEY, "1"));
		stack.set(DataComponents.CUSTOM_NAME, Component.translatable("quillfarer.item.name")
				.withStyle(style -> style.withItalic(false).withColor(ChatFormatting.GOLD)));
		stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("quillfarer", "journal"));
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
		write(stack, new JournalState(), config, authorName);
		return stack;
	}

	public static boolean isQuillfarer(ItemStack stack) {
		if (stack.isEmpty() || !stack.is(holder -> holder.value() == Items.WRITTEN_BOOK)) {
			return false;
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && "1".equals(data.copyTag().getStringOr(MARKER_KEY, ""));
	}

	public static JournalState read(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return new JournalState();
		}
		return JournalState.fromJson(data.copyTag().getStringOr(STATE_KEY, ""));
	}

	/** Saves the state in the item and rewrites the visible pages (the newest volume when the book is full). */
	public static void write(ItemStack stack, JournalState state, QuillfarerConfig config, String authorName) {
		String json = state.toJson();
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(STATE_KEY, json));

		String language = config.language();
		List<List<String>> volumes = PageBuilder.volumes(state.entries(), config.maxPagesPerVolume());
		List<String> latest = volumes.get(volumes.size() - 1);
		if (state.entries().isEmpty()) {
			latest = List.of(Messages.format(language, "book.empty"));
		}
		String title = Messages.format(language, "book.title") + (volumes.size() > 1 ? " " + volumes.size() : "");
		List<Filterable<Component>> pages = latest.stream()
				.map(page -> Filterable.<Component>passThrough(Component.literal(page)))
				.toList();
		stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
				new WrittenBookContent(Filterable.passThrough(title), authorName, 0, pages, true));
	}
}
