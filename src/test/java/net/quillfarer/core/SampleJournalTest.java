package net.quillfarer.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.quillfarer.core.JournalEntry.Category;
import org.junit.jupiter.api.Test;

class SampleJournalTest {
	@Test
	void everyCategoryIsRepresentedInBothLanguages() {
		for (String language : List.of("en_us", "fr_fr")) {
			Set<Category> seen = EnumSet.noneOf(Category.class);
			for (JournalEntry entry : SampleJournal.entries(language)) {
				seen.add(entry.category());
			}
			assertEquals(EnumSet.allOf(Category.class), seen, language);
		}
	}

	@Test
	void entriesAreOrderedByDayAndNeverBlank() {
		List<JournalEntry> entries = SampleJournal.entries("en_us");
		int previous = -1;
		for (JournalEntry entry : entries) {
			assertTrue(entry.day() >= previous, "days must not go backwards: " + entry);
			previous = entry.day();
			assertFalse(entry.text().isBlank());
			assertFalse(entry.text().contains("%"), "unformatted placeholder in: " + entry.text());
		}
	}

	@Test
	void fillsSeveralSpreadsOfTheJournalScreen() {
		List<JournalEntry> entries = SampleJournal.entries("en_us");
		List<JournalLayout.Page> pages = JournalLayout.paginate(entries, text -> text.length() * 6, 118, 110, 9, 5);
		assertTrue(entries.size() >= 30, "expected at least 30 sample entries, got " + entries.size());
		assertTrue(pages.size() >= 5, "expected at least 5 pages, got " + pages.size());
	}

	@Test
	void textsFollowTheRequestedLanguage() {
		String english = SampleJournal.entries("en_us").get(0).text();
		String french = SampleJournal.entries("fr_fr").get(0).text();
		assertFalse(english.equals(french));
	}
}
