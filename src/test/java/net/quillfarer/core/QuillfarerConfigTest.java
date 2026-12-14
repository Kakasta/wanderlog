package net.quillfarer.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.quillfarer.core.JournalEntry.Category;
import org.junit.jupiter.api.Test;

class QuillfarerConfigTest {

	@Test
	void corruptJsonReturnsDefaults() {
		QuillfarerConfig config = QuillfarerConfig.parse("{ this is not json");
		assertEquals("en_us", config.language());
		assertEquals(100, config.maxPagesPerVolume());
		assertTrue(config.enabled(Category.DEATH));
	}

	@Test
	void nullAndEmptyReturnDefaults() {
		assertEquals("en_us", QuillfarerConfig.parse(null).language());
		assertEquals("en_us", QuillfarerConfig.parse("   ").language());
	}

	@Test
	void unknownLanguageFallsBackToEnUs() {
		assertEquals("en_us", QuillfarerConfig.parse("{\"language\":\"klingon\"}").language());
		assertEquals("fr_fr", QuillfarerConfig.parse("{\"language\":\"fr_fr\"}").language());
	}

	@Test
	void categoryCanBeDisabled() {
		QuillfarerConfig config = QuillfarerConfig.parse("{\"categories\":{\"DEATH\":false}}");
		assertFalse(config.enabled(Category.DEATH));
		assertTrue(config.enabled(Category.BIOME));
	}

	@Test
	void maxPagesIsClampedToBookLimit() {
		assertEquals(100, QuillfarerConfig.parse("{\"maxPagesPerVolume\":5000}").maxPagesPerVolume());
		assertEquals(1, QuillfarerConfig.parse("{\"maxPagesPerVolume\":-3}").maxPagesPerVolume());
	}

	@Test
	void defaultFileContentParsesToDefaults() {
		QuillfarerConfig config = QuillfarerConfig.parse(QuillfarerConfig.defaultFileContent());
		assertEquals("en_us", config.language());
		for (Category category : Category.values()) {
			assertTrue(config.enabled(category));
		}
	}
}
