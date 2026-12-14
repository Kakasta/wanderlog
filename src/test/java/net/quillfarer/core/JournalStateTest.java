package net.quillfarer.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.quillfarer.core.JournalEntry.Category;
import org.junit.jupiter.api.Test;

class JournalStateTest {

	@Test
	void roundTripKeepsEntriesAndSeenKeys() {
		JournalState state = new JournalState();
		state.add(new JournalEntry(Category.BIOME, 2, "Day 2: first steps in the Plains."));
		state.markSeen("biome:minecraft:plains");
		JournalState copy = JournalState.fromJson(state.toJson());
		assertEquals(state.entries(), copy.entries());
		assertTrue(copy.hasSeen("biome:minecraft:plains"));
	}

	@Test
	void corruptJsonGivesEmptyJournal() {
		assertTrue(JournalState.fromJson("{ nope").entries().isEmpty());
		assertTrue(JournalState.fromJson(null).entries().isEmpty());
		assertTrue(JournalState.fromJson("{\"entries\":[{\"c\":\"NOT_A_CATEGORY\",\"d\":1,\"t\":\"x\"}]}").entries().isEmpty());
	}

	@Test
	void oldestEntriesAreDroppedPastTheLimit() {
		JournalState state = new JournalState();
		for (int i = 0; i <= JournalState.MAX_ENTRIES; i++) {
			state.add(new JournalEntry(Category.MILESTONE, i, "entry " + i));
		}
		assertEquals(JournalState.MAX_ENTRIES, state.entries().size());
		assertEquals("entry 1", state.entries().get(0).text());
	}

	@Test
	void markSeenReportsWhetherTheKeyWasNew() {
		JournalState state = new JournalState();
		assertTrue(state.markSeen("a"));
		assertFalse(state.markSeen("a"));
	}
}
