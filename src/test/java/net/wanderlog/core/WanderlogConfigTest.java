package net.wanderlog.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.wanderlog.core.JournalEntry.Category;
import org.junit.jupiter.api.Test;

class WanderlogConfigTest {

	@Test
	void corruptJsonReturnsDefaults() {
		WanderlogConfig config = WanderlogConfig.parse("{ this is not json");
		assertEquals("en_us", config.language());
		assertEquals(100, config.maxPagesPerVolume());
		assertTrue(config.enabled(Category.DEATH));
	}

	@Test
	void nullAndEmptyReturnDefaults() {
		assertEquals("en_us", WanderlogConfig.parse(null).language());
		assertEquals("en_us", WanderlogConfig.parse("   ").language());
	}

	@Test
	void unknownLanguageFallsBackToEnUs() {
		assertEquals("en_us", WanderlogConfig.parse("{\"language\":\"klingon\"}").language());
		assertEquals("fr_fr", WanderlogConfig.parse("{\"language\":\"fr_fr\"}").language());
	}

	@Test
	void categoryCanBeDisabled() {
		WanderlogConfig config = WanderlogConfig.parse("{\"categories\":{\"DEATH\":false}}");
		assertFalse(config.enabled(Category.DEATH));
		assertTrue(config.enabled(Category.BIOME));
	}

	@Test
	void maxPagesIsClampedToBookLimit() {
		assertEquals(100, WanderlogConfig.parse("{\"maxPagesPerVolume\":5000}").maxPagesPerVolume());
		assertEquals(1, WanderlogConfig.parse("{\"maxPagesPerVolume\":-3}").maxPagesPerVolume());
	}

	@Test
	void defaultFileContentParsesToDefaults() {
		WanderlogConfig config = WanderlogConfig.parse(WanderlogConfig.defaultFileContent());
		assertEquals("en_us", config.language());
		for (Category category : Category.values()) {
			assertTrue(config.enabled(category));
		}
	}
}
