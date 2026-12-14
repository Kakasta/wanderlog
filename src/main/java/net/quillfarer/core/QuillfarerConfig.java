package net.quillfarer.core;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.util.EnumMap;
import java.util.Map;
import net.quillfarer.core.JournalEntry.Category;

/** Settings read from {@code config/quillfarer.json}. Any problem in the file gives the defaults. */
public final class QuillfarerConfig {
	public static final String DEFAULT_LANGUAGE = "en_us";
	public static final int MAX_PAGES_LIMIT = 100;

	private final String language;
	private final int maxPagesPerVolume;
	private final Map<Category, Boolean> categories;

	private QuillfarerConfig(String language, int maxPagesPerVolume, Map<Category, Boolean> categories) {
		this.language = language;
		this.maxPagesPerVolume = maxPagesPerVolume;
		this.categories = categories;
	}

	public static QuillfarerConfig defaults() {
		return new QuillfarerConfig(DEFAULT_LANGUAGE, MAX_PAGES_LIMIT, new EnumMap<>(Category.class));
	}

	/** Never throws: null, empty or broken input gives {@link #defaults()}. */
	public static QuillfarerConfig parse(String json) {
		if (json == null || json.isBlank()) {
			return defaults();
		}
		try {
			JsonObject root = new Gson().fromJson(json, JsonObject.class);
			if (root == null) {
				return defaults();
			}
			String language = DEFAULT_LANGUAGE;
			if (root.has("language") && root.get("language").isJsonPrimitive()) {
				String wanted = root.get("language").getAsString().toLowerCase();
				if (Messages.supports(wanted)) {
					language = wanted;
				}
			}
			int maxPages = MAX_PAGES_LIMIT;
			if (root.has("maxPagesPerVolume") && root.get("maxPagesPerVolume").isJsonPrimitive()) {
				maxPages = Math.max(1, Math.min(MAX_PAGES_LIMIT, root.get("maxPagesPerVolume").getAsInt()));
			}
			Map<Category, Boolean> categories = new EnumMap<>(Category.class);
			if (root.has("categories") && root.get("categories").isJsonObject()) {
				JsonObject object = root.getAsJsonObject("categories");
				for (Category category : Category.values()) {
					if (object.has(category.name()) && object.get(category.name()).isJsonPrimitive()) {
						categories.put(category, object.get(category.name()).getAsBoolean());
					}
				}
			}
			return new QuillfarerConfig(language, maxPages, categories);
		} catch (RuntimeException e) {
			return defaults();
		}
	}

	public String language() {
		return language;
	}

	public int maxPagesPerVolume() {
		return maxPagesPerVolume;
	}

	public boolean enabled(Category category) {
		return categories.getOrDefault(category, true);
	}

	/** The file written the first time, so that players can find every option. */
	public static String defaultFileContent() {
		return """
				{
				  "language": "en_us",
				  "maxPagesPerVolume": 100,
				  "categories": {
				    "BIOME": true,
				    "STRUCTURE": true,
				    "ADVANCEMENT": true,
				    "BOSS": true,
				    "DEATH": true,
				    "MILESTONE": true
				  }
				}
				""";
	}
}
