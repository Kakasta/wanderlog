package net.quillfarer.core;

import java.util.ArrayList;
import java.util.List;

/** Packs journal entries into book pages, and pages into volumes when a book is full. */
public final class PageBuilder {
	/** Characters we allow on one page so that the text stays readable in the book screen. */
	public static final int PAGE_CHAR_BUDGET = 250;
	private static final String ELLIPSIS = "...";

	private PageBuilder() {
	}

	/**
	 * Entries are kept in order and never split across pages. An entry longer than the page budget is cut.
	 * An empty journal gives one volume holding one empty page.
	 */
	public static List<List<String>> volumes(List<JournalEntry> entries, int maxPagesPerVolume) {
		int maxPages = Math.max(1, maxPagesPerVolume);
		List<String> pages = new ArrayList<>();
		StringBuilder page = new StringBuilder();
		for (JournalEntry entry : entries) {
			String text = clip(entry.text());
			int needed = page.isEmpty() ? text.length() : page.length() + 1 + text.length();
			if (!page.isEmpty() && needed > PAGE_CHAR_BUDGET) {
				pages.add(page.toString());
				page.setLength(0);
			}
			if (!page.isEmpty()) {
				page.append('\n');
			}
			page.append(text);
		}
		if (!page.isEmpty() || pages.isEmpty()) {
			pages.add(page.toString());
		}
		List<List<String>> volumes = new ArrayList<>();
		for (int from = 0; from < pages.size(); from += maxPages) {
			volumes.add(new ArrayList<>(pages.subList(from, Math.min(pages.size(), from + maxPages))));
		}
		return volumes;
	}

	private static String clip(String text) {
		if (text.length() <= PAGE_CHAR_BUDGET) {
			return text;
		}
		return text.substring(0, PAGE_CHAR_BUDGET - ELLIPSIS.length()) + ELLIPSIS;
	}
}
