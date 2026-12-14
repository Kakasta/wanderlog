package net.quillfarer.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.quillfarer.core.JournalEntry.Category;
import net.quillfarer.core.JournalLayout.Block;
import net.quillfarer.core.JournalLayout.Page;
import org.junit.jupiter.api.Test;

class JournalLayoutTest {
	// A monospace "font": one pixel per character, so widths are easy to reason about.
	private static final java.util.function.ToIntFunction<String> WIDTH = String::length;

	private static JournalEntry entry(String text) {
		return new JournalEntry(Category.BIOME, 1, text);
	}

	@Test
	void splitLabelHandlesEnglishAndFrenchStyles() {
		assertArrayEquals(new String[] {"Day 12", "first steps"}, JournalLayout.splitLabel("Day 12: first steps"));
		assertArrayEquals(new String[] {"Jour 12", "premiers pas"}, JournalLayout.splitLabel("Jour 12 : premiers pas"));
	}

	@Test
	void splitLabelLeavesTextWithoutALeadingLabelAlone() {
		assertArrayEquals(new String[] {"", "no label here"}, JournalLayout.splitLabel("no label here"));
		assertArrayEquals(new String[] {"", "a very long sentence before the colon: x"},
				JournalLayout.splitLabel("a very long sentence before the colon: x"));
		assertArrayEquals(new String[] {"", ""}, JournalLayout.splitLabel(null));
	}

	@Test
	void wrapBreaksOnSpacesWithinTheWidth() {
		assertEquals(List.of("aaa bbb", "ccc"), JournalLayout.wrap("aaa bbb ccc", 8, WIDTH));
		assertEquals(List.of("aaa", "bbb", "ccc"), JournalLayout.wrap("aaa   bbb\nccc", 4, WIDTH));
	}

	@Test
	void wrapCutsAWordThatIsWiderThanTheLine() {
		assertEquals(List.of("abcd", "efgh", "ij"), JournalLayout.wrap("abcdefghij", 4, WIDTH));
	}

	@Test
	void wrapOfNothingGivesNoLines() {
		assertTrue(JournalLayout.wrap("   ", 10, WIDTH).isEmpty());
		assertTrue(JournalLayout.wrap(null, 10, WIDTH).isEmpty());
	}

	@Test
	void noEntriesGiveNoPages() {
		assertTrue(JournalLayout.paginate(List.of(), WIDTH, 40, 90, 9, 4).isEmpty());
	}

	@Test
	void everyPageStaysWithinItsHeightAndNoWordIsLost() {
		List<JournalEntry> entries = new ArrayList<>();
		StringBuilder expected = new StringBuilder();
		for (int i = 0; i < 60; i++) {
			String text = "Day " + i + ": " + "word ".repeat(i % 17 + 1).trim();
			entries.add(entry(text));
			expected.append(JournalLayout.splitLabel(text)[1]).append(' ');
		}
		List<Page> pages = JournalLayout.paginate(entries, WIDTH, 40, 90, 9, 4);
		StringBuilder actual = new StringBuilder();
		for (Page page : pages) {
			int total = 0;
			for (Block block : page.blocks()) {
				total += block.height(9, 4);
				block.lines().forEach(l -> actual.append(l).append(' '));
			}
			assertTrue(total <= 90, "page too tall: " + total);
		}
		assertEquals(expected.toString().trim().replaceAll("\\s+", " "), actual.toString().trim().replaceAll("\\s+", " "));
	}

	@Test
	void anEntryThatFitsOnAFreshPageIsNotSplit() {
		// page holds 10 lines (90px / 9). First entry: label + 6 lines + gap = 7 lines + gap, second needs 5 lines: moves whole.
		JournalEntry a = entry("Day 1: " + "aaaa ".repeat(6).trim().replace(" ", "\n").replace("\n", " ") );
		List<JournalEntry> entries = List.of(
				entry("Day 1: " + String.join(" ", java.util.Collections.nCopies(6, "x".repeat(28)))),
				entry("Day 2: " + String.join(" ", java.util.Collections.nCopies(4, "y".repeat(28)))));
		List<Page> pages = JournalLayout.paginate(entries, WIDTH, 40, 90, 9, 4);
		assertEquals(2, pages.size());
		assertEquals(1, pages.get(0).blocks().size());
		assertEquals("Day 2", pages.get(1).blocks().get(0).label());
		assertEquals(4, pages.get(1).blocks().get(0).lines().size());
	}

	@Test
	void anEntryTallerThanAPageContinuesOnTheNextPages() {
		String body = String.join(" ", java.util.Collections.nCopies(25, "z".repeat(28)));
		List<Page> pages = JournalLayout.paginate(List.of(entry("Day 3: " + body)), WIDTH, 40, 90, 9, 4);
		assertTrue(pages.size() >= 3);
		assertEquals("Day 3", pages.get(0).blocks().get(0).label());
		assertEquals("", pages.get(1).blocks().get(0).label());
		int lines = pages.stream().flatMap(p -> p.blocks().stream()).mapToInt(b -> b.lines().size()).sum();
		assertEquals(25, lines);
	}

	@Test
	void anEntryWithOnlyALabelStillTakesALine() {
		List<Page> pages = JournalLayout.paginate(List.of(entry("Day 7:")), WIDTH, 40, 90, 9, 4);
		assertEquals(1, pages.size());
		assertEquals("Day 7", pages.get(0).blocks().get(0).label());
		assertTrue(pages.get(0).blocks().get(0).lines().isEmpty());
	}

	@Test
	void aTinyPageHeightNeverLoopsForever() {
		List<Page> pages = JournalLayout.paginate(List.of(entry("Day 1: " + "w ".repeat(50))), WIDTH, 40, 1, 9, 4);
		assertTrue(pages.size() >= 1);
	}
}
