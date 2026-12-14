package net.quillfarer.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class MessagesTest {

	@Test
	void bothLanguagesHaveTheSameKeys() {
		assertFalse(Messages.table("en_us").isEmpty());
		assertEquals(Messages.table("en_us").keySet(), Messages.table("fr_fr").keySet());
	}

	@Test
	void deathEntryUsesAllArguments() {
		String text = Messages.format("en_us", "entry.death", 3, "fell from a high place", "the Overworld", 10, 64, -20);
		assertEquals("Day 3: died (fell from a high place) at 10, 64, -20 in the Overworld.", text);
	}

	@Test
	void unknownLanguageFallsBackToEnUs() {
		assertEquals(Messages.format("en_us", "entry.boss", 5, "the Warden"), Messages.format("zz_zz", "entry.boss", 5, "the Warden"));
	}

	@Test
	void frenchEntryIsTranslated() {
		assertEquals("Jour 5 : victoire contre le Warden.", Messages.format("fr_fr", "entry.boss", 5, "le Warden"));
	}
}
