package com.weatherincluded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

class LocalizationParityTest {
	@Test
	void englishAndRussianTranslationsMatchKeysExactly() throws Exception {
		Map<String, String> en = loadLang("assets/weather_included/lang/en_us.json");
		Map<String, String> ru = loadLang("assets/weather_included/lang/ru_ru.json");
		assertEquals(new TreeSet<>(en.keySet()), new TreeSet<>(ru.keySet()));
		en.forEach((k, v) -> assertFalse(v == null || v.isBlank(), "Blank en_us value for " + k));
		ru.forEach((k, v) -> assertFalse(v == null || v.isBlank(), "Blank ru_ru value for " + k));
	}

	private static Map<String, String> loadLang(String resource) throws Exception {
		try (InputStream stream = LocalizationParityTest.class.getClassLoader().getResourceAsStream(resource)) {
			assertNotNull(stream, "Missing lang resource: " + resource);
			Type type = new TypeToken<Map<String, String>>() {}.getType();
			return new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), type);
		}
	}
}
