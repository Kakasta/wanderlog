package net.quillfarer.core;

/** One line of the journal. {@code text} is already written in the configured language. */
public record JournalEntry(Category category, int day, String text) {

	public enum Category {
		BIOME, STRUCTURE, ADVANCEMENT, BOSS, DEATH, MILESTONE
	}
}
