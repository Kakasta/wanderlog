package net.quillfarer.core;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Texts written into the journal, loaded from the lang files shipped in the jar. */
public final class Messages {
	private static final String[] LANGUAGES = {"en_us", "fr_fr"};
	private static final Map<String, Map<String, String>> CACHE = new HashMap<>();

	private Messages() {
	}

	public static boolean supports(String language) {
		for (String known : LANGUAGES) {
			if (known.equals(language)) {
				return true;
			}
		}
		return false;
	}

	/** True when {@code key} exists in the given language (falling back to en_us for unknown languages). */
	public static boolean has(String language, String key) {
		String lang = supports(language) ? language : QuillfarerConfig.DEFAULT_LANGUAGE;
		return table(lang).containsKey(key);
	}

	/** Formats the message {@code key} with {@link String#format}; unknown language falls back to en_us. */
	public static String format(String language, String key, Object... args) {
		String lang = supports(language) ? language : QuillfarerConfig.DEFAULT_LANGUAGE;
		String pattern = table(lang).get(key);
		if (pattern == null) {
			pattern = table(QuillfarerConfig.DEFAULT_LANGUAGE).getOrDefault(key, key);
		}
		return String.format(pattern, args);
	}

	/** All keys of a language, for tests that check both languages stay in step. */
	public static Map<String, String> table(String language) {
		synchronized (CACHE) {
			return CACHE.computeIfAbsent(language, Messages::load);
		}
	}

	private static Map<String, String> load(String language) {
		String path = "/assets/quillfarer/lang/" + language + ".json";
		try (InputStream in = Messages.class.getResourceAsStream(path)) {
			if (in == null) {
				return Map.of();
			}
			JsonObject object = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), JsonObject.class);
			Map<String, String> map = new HashMap<>();
			object.entrySet().forEach(e -> map.put(e.getKey(), e.getValue().getAsString()));
			return map;
		} catch (IOException | RuntimeException e) {
			return Map.of();
		}
	}
}
