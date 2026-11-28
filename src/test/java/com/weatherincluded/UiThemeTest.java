package com.weatherincluded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.weatherincluded.client.ui.slate.SlateTheme;
import com.weatherincluded.config.UiTheme;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class UiThemeTest {
	@Test
	void allThemesAreUniqueAndSlateThemeUpdatesPolarity() {
		Set<String> ids = new HashSet<>();
		UiTheme[] values = UiTheme.values();
		assertEquals(7, values.length);
		try {
			for (int i = 0; i < values.length; i++) {
				UiTheme theme = values[i];
				assertFalse(theme.id().isBlank());
				assertTrue(ids.add(theme.id()));
				assertEquals(theme, UiTheme.fromId(theme.id()));
				assertEquals(values[(i + 1) % values.length], theme.next());
				SlateTheme.apply(theme);
				assertEquals(!theme.isLight(), SlateTheme.TEXT_SHADOW);
				assertEquals(theme.panelBg(), SlateTheme.PANEL_BG);
			}
		} finally {
			SlateTheme.apply(UiTheme.DARK_SLATE);
		}
	}
}
