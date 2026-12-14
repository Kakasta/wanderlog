package net.quillfarer.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import net.quillfarer.core.JournalEntry.Category;

/**
 * Cuts journal entries into pages for the custom journal screen. Pure logic: the caller supplies how wide a string
 * is, so this is unit-tested without the game and the client only has to draw what it is given.
 */
public final class JournalLayout {
	/** Horizontal room kept free at the left of an entry for its category icon. */
	public static final int INDENT = 12;
	/** A "Day 12:" style label is only recognised when the colon is this close to the start of the text. */
	private static final int MAX_LABEL_CHARS = 16;

	private JournalLayout() {
	}

	/** One entry (or the continuation of a long one). An empty {@code label} means "continuation, no header line". */
	public record Block(Category category, String label, List<String> lines) {
		public int height(int lineHeight, int gap) {
			return ((label.isEmpty() ? 0 : 1) + lines.size()) * lineHeight + gap;
		}
	}

	public record Page(List<Block> blocks) {
	}

	/** Splits "Day 12: first steps" into {"Day 12", "first steps"}; text without a leading label gives {"", text}. */
	public static String[] splitLabel(String text) {
		String trimmed = text == null ? "" : text.trim();
		int colon = trimmed.indexOf(':');
		if (colon > 0 && colon <= MAX_LABEL_CHARS) {
			return new String[] {trimmed.substring(0, colon).trim(), trimmed.substring(colon + 1).trim()};
		}
		return new String[] {"", trimmed};
	}

	/** Greedy word wrap. Words wider than the line are cut; never returns an empty line. */
	public static List<String> wrap(String text, int maxWidth, ToIntFunction<String> width) {
		List<String> lines = new ArrayList<>();
		if (text == null) {
			return lines;
		}
		String clean = text.trim().replaceAll("\\s+", " ");
		if (clean.isEmpty()) {
			return lines;
		}
		String line = "";
		for (String word : clean.split(" ")) {
			String candidate = line.isEmpty() ? word : line + " " + word;
			if (width.applyAsInt(candidate) <= maxWidth) {
				line = candidate;
				continue;
			}
			if (!line.isEmpty()) {
				lines.add(line);
				line = "";
			}
			String rest = word;
			while (rest.length() > 1 && width.applyAsInt(rest) > maxWidth) {
				int cut = 1;
				while (cut < rest.length() && width.applyAsInt(rest.substring(0, cut + 1)) <= maxWidth) {
					cut++;
				}
				if (cut < rest.length() && Character.isHighSurrogate(rest.charAt(cut - 1))) {
					cut++;
				}
				lines.add(rest.substring(0, cut));
				rest = rest.substring(cut);
			}
			line = rest;
		}
		if (!line.isEmpty()) {
			lines.add(line);
		}
		return lines;
	}

	/**
	 * Lays the entries out, oldest first. Every page holds blocks whose total height (lines plus the gap after each
	 * block) stays within {@code pageHeight}. An entry that would fit on a fresh page is never split; one that is
	 * taller than a whole page continues on the following pages.
	 */
	public static List<Page> paginate(List<JournalEntry> entries, ToIntFunction<String> width, int textWidth,
			int pageHeight, int lineHeight, int gap) {
		int bodyWidth = Math.max(16, textWidth - INDENT);
		int usable = Math.max(lineHeight * 3 + gap, pageHeight);
		List<Page> pages = new ArrayList<>();
		List<Block> current = new ArrayList<>();
		int used = 0;
		for (JournalEntry entry : entries) {
			String[] parts = splitLabel(entry.text());
			if (parts[0].isEmpty() && parts[1].isEmpty()) {
				continue;
			}
			List<String> lines = wrap(parts[1], bodyWidth, width);
			int index = 0;
			boolean first = true;
			while (true) {
				String label = first ? parts[0] : "";
				int header = label.isEmpty() ? 0 : 1;
				int left = lines.size() - index;
				int fit = (usable - used - gap) / lineHeight - header;
				int pageCapacity = (usable - gap) / lineHeight - header;
				if (left <= fit) {
					Block block = new Block(entry.category(), label, List.copyOf(lines.subList(index, lines.size())));
					current.add(block);
					used += block.height(lineHeight, gap);
					break;
				}
				if (used > 0 && (left <= pageCapacity || fit < 1)) {
					pages.add(new Page(List.copyOf(current)));
					current = new ArrayList<>();
					used = 0;
					continue;
				}
				int take = Math.max(1, Math.min(fit, left));
				Block block = new Block(entry.category(), label, List.copyOf(lines.subList(index, index + take)));
				current.add(block);
				index += take;
				first = false;
				pages.add(new Page(List.copyOf(current)));
				current = new ArrayList<>();
				used = 0;
			}
		}
		if (!current.isEmpty()) {
			pages.add(new Page(List.copyOf(current)));
		}
		return pages;
	}
}
