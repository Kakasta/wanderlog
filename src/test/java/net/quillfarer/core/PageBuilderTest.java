package net.quillfarer.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.quillfarer.core.JournalEntry.Category;
import org.junit.jupiter.api.Test;

class PageBuilderTest {

	private static JournalEntry entry(String text) {
		return new JournalEntry(Category.BIOME, 1, text);
	}

	@Test
	void splitsIntoVolumesWhenOverLimit() {
		List<JournalEntry> entries = new ArrayList<>();
		// each entry fills a page on its own, so 101 entries are 101 pages
		for (int i = 0; i < 101; i++) {
			entries.add(entry("x".repeat(PageBuilder.PAGE_CHAR_BUDGET)));
		}
		List<List<String>> volumes = PageBuilder.volumes(entries, 100);
		assertEquals(2, volumes.size());
		assertEquals(100, volumes.get(0).size());
		assertEquals(1, volumes.get(1).size());
	}

	@Test
	void emptyJournalGivesOneVolumeWithOneEmptyPage() {
		List<List<String>> volumes = PageBuilder.volumes(List.of(), 100);
		assertEquals(1, volumes.size());
		assertEquals(List.of(""), volumes.get(0));
	}

	@Test
	void longEntryNeverExceedsPageLength() {
		List<List<String>> volumes = PageBuilder.volumes(List.of(entry("y".repeat(5000))), 100);
		String page = volumes.get(0).get(0);
		assertEquals(PageBuilder.PAGE_CHAR_BUDGET, page.length());
		assertTrue(page.endsWith("..."));
	}

	@Test
	void shortEntriesShareAPageInOrder() {
		List<List<String>> volumes = PageBuilder.volumes(List.of(entry("one"), entry("two")), 100);
		assertEquals(List.of("one\ntwo"), volumes.get(0));
	}
}
