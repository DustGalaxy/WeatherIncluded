package com.weatherincluded.client.ui.slate;

import com.weatherincluded.client.compat.McCompat;
import com.weatherincluded.client.compat.McCompat.GuiDraw;

/**
 * Crisp 10x10 pixel-art UI icons packed in {@code textures/gui/ui_icons.png} (128x128 atlas, 16x16 cells).
 */
public enum SlateIcon {
	CLOSE(0, 0),
	CHEVRON_DOWN(1, 0),
	CHEVRON_UP(2, 0),
	CHEVRON_LEFT(3, 0),
	CHEVRON_RIGHT(4, 0),
	PLUS(5, 0),
	MINUS(6, 0),
	CHECK(7, 0),
	RESET(2, 1),
	PALETTE_THEME(4, 1),
	STEP_FRAMING(1, 2),
	STEP_PROCESS(3, 2);

	public static final int ATLAS_SIZE = 128;
	public static final int CELL_SIZE = 16;
	public static final int ICON_SIZE = 10;

	private final int col;
	private final int row;

	SlateIcon(int col, int row) {
		this.col = col;
		this.row = row;
	}

	public void draw(GuiDraw graphics, int x, int y, int argbColor) {
		graphics.blitTinted(
			McCompat.id("weather_included", "textures/gui/ui_icons.png"),
			x,
			y,
			this.col * (float) CELL_SIZE,
			this.row * (float) CELL_SIZE,
			ICON_SIZE,
			ICON_SIZE,
			ATLAS_SIZE,
			ATLAS_SIZE,
			argbColor
		);
	}

	public void drawCentered(GuiDraw graphics, int boxX, int boxY, int boxW, int boxH, int argbColor) {
		int ix = boxX + (boxW - ICON_SIZE) / 2;
		int iy = boxY + (boxH - ICON_SIZE) / 2;
		draw(graphics, ix, iy, argbColor);
	}
}
