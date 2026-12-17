package net.quillfarer.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.quillfarer.core.JournalEntry.Category;

/**
 * A made-up journal used by {@code /quillfarer test}: a few entries of every category, enough to fill several
 * spreads, so the screen can be checked and photographed without playing for hours. Pure logic, unit-tested.
 */
public final class SampleJournal {
	private SampleJournal() {
	}

	/** The sample entries in the given journal language, oldest day first. */
	public static List<JournalEntry> entries(String language) {
		List<JournalEntry> list = new ArrayList<>();
		String[][] biomes = {{"1", "Plains"}, {"2", "Forest"}, {"3", "Birch Forest"}, {"4", "Meadow"}, {"6", "Desert"},
				{"8", "Savanna"}, {"10", "Swamp"}, {"12", "Jungle"}, {"15", "Taiga"}, {"17", "Snowy Plains"},
				{"19", "Dark Forest"}, {"24", "Badlands"}};
		for (String[] biome : biomes) {
			int day = Integer.parseInt(biome[0]);
			list.add(entry(language, Category.BIOME, day, "entry.biome", day, biome[1]));
		}
		String[][] structures = {{"1", "Village Plains"}, {"7", "Desert Pyramid"}, {"13", "Jungle Pyramid"},
				{"16", "Pillager Outpost"}, {"22", "Stronghold"}, {"30", "Ancient City"}, {"36", "Ocean Monument"}};
		for (String[] structure : structures) {
			int day = Integer.parseInt(structure[0]);
			list.add(entry(language, Category.STRUCTURE, day, "entry.structure", day, structure[1]));
		}
		String[][] advancements = {{"5", "Adventuring Time"}, {"18", "Monsters Hunted"}, {"27", "A Balanced Diet"},
				{"38", "A Furious Cocktail"}};
		for (String[] advancement : advancements) {
			int day = Integer.parseInt(advancement[0]);
			list.add(entry(language, Category.ADVANCEMENT, day, "entry.advancement", day, advancement[1]));
		}
		String[][] bosses = {{"26", "Elder Guardian"}, {"33", "Warden"}, {"47", "Wither"}, {"60", "Ender Dragon"}};
		for (String[] boss : bosses) {
			int day = Integer.parseInt(boss[0]);
			list.add(entry(language, Category.BOSS, day, "entry.boss", day, boss[1]));
		}
		list.add(death(language, 9, Messages.format(language, "cause.fall"), "dim.overworld", 120, 63, -48));
		list.add(death(language, 14, Messages.format(language, "cause.lava"), "dim.the_nether", -35, 41, 210));
		list.add(death(language, 20, Messages.format(language, "cause.killed_by", "Creeper"), "dim.overworld", 310, 70, 95));
		list.add(death(language, 28, Messages.format(language, "cause.drown"), "dim.overworld", -214, 58, -300));
		list.add(death(language, 41, Messages.format(language, "cause.explosion"), "dim.the_end", 12, 64, 8));
		for (int day : new int[] {100, 200, 300}) {
			list.add(entry(language, Category.MILESTONE, day, "entry.milestone", day));
		}
		list.sort(Comparator.comparingInt(JournalEntry::day));
		return List.copyOf(list);
	}

	private static JournalEntry entry(String language, Category category, int day, String key, Object... args) {
		return new JournalEntry(category, day, Messages.format(language, key, args));
	}

	private static JournalEntry death(String language, int day, String cause, String dimensionKey, int x, int y, int z) {
		return entry(language, Category.DEATH, day, "entry.death", day, cause, Messages.format(language, dimensionKey), x, y, z);
	}
}
