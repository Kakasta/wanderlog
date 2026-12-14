package net.quillfarer.core;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.quillfarer.core.JournalEntry.Category;

/** Everything a Quillfarer remembers: its entries and the things already written about ("seen" keys). */
public final class JournalState {
	public static final int MAX_ENTRIES = 5000;

	private final List<JournalEntry> entries = new ArrayList<>();
	private final Set<String> seen = new LinkedHashSet<>();

	public List<JournalEntry> entries() {
		return List.copyOf(entries);
	}

	public boolean hasSeen(String key) {
		return seen.contains(key);
	}

	/** Returns true when the key was new. */
	public boolean markSeen(String key) {
		return seen.add(key);
	}

	/** Adds an entry; the oldest entries are dropped when the journal grows past {@link #MAX_ENTRIES}. */
	public void add(JournalEntry entry) {
		entries.add(entry);
		while (entries.size() > MAX_ENTRIES) {
			entries.remove(0);
		}
	}

	public String toJson() {
		JsonObject root = new JsonObject();
		JsonArray list = new JsonArray();
		for (JournalEntry entry : entries) {
			JsonObject object = new JsonObject();
			object.addProperty("c", entry.category().name());
			object.addProperty("d", entry.day());
			object.addProperty("t", entry.text());
			list.add(object);
		}
		root.add("entries", list);
		JsonArray seenList = new JsonArray();
		seen.forEach(seenList::add);
		root.add("seen", seenList);
		return new Gson().toJson(root);
	}

	/** Never throws: anything unreadable gives an empty journal. */
	public static JournalState fromJson(String json) {
		JournalState state = new JournalState();
		if (json == null || json.isBlank()) {
			return state;
		}
		try {
			JsonObject root = new Gson().fromJson(json, JsonObject.class);
			if (root == null) {
				return state;
			}
			if (root.has("entries") && root.get("entries").isJsonArray()) {
				for (JsonElement element : root.getAsJsonArray("entries")) {
					JsonObject object = element.getAsJsonObject();
					Category category = Category.valueOf(object.get("c").getAsString());
					state.entries.add(new JournalEntry(category, object.get("d").getAsInt(), object.get("t").getAsString()));
				}
			}
			if (root.has("seen") && root.get("seen").isJsonArray()) {
				for (JsonElement element : root.getAsJsonArray("seen")) {
					state.seen.add(element.getAsString());
				}
			}
			return state;
		} catch (RuntimeException e) {
			return new JournalState();
		}
	}
}
