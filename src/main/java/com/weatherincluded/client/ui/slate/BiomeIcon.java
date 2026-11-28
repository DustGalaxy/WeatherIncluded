package com.weatherincluded.client.ui.slate;

import com.weatherincluded.client.compat.McCompat;
import com.weatherincluded.client.compat.McCompat.GuiDraw;
import com.weatherincluded.core.BiomeIconId;

/**
 * Renders 16x16 pixel-art biome icons packed in {@code textures/gui/biome_icons.png}.
 */
public final class BiomeIcon {
	private BiomeIcon() {
	}

	public static void draw(GuiDraw graphics, BiomeIconId icon, int x, int y, int size) {
		draw(graphics, icon, x, y, size, 0xFFFFFFFF);
	}

	public static void draw(GuiDraw graphics, BiomeIconId icon, int x, int y, int size, int argb) {
		BiomeIconId safe = icon == null ? BiomeIconId.PLAINS : icon;
		graphics.blitTintedScaled(
			McCompat.id("weather_included", "textures/gui/biome_icons.png"),
			x,
			y,
			size,
			size,
			safe.col() * (float) BiomeIconId.ICON_SIZE,
			safe.row() * (float) BiomeIconId.ICON_SIZE,
			BiomeIconId.ICON_SIZE,
			BiomeIconId.ICON_SIZE,
			BiomeIconId.ATLAS_WIDTH,
			BiomeIconId.ATLAS_HEIGHT,
			argb
		);
	}
}
