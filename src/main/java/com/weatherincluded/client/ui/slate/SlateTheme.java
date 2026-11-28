package com.weatherincluded.client.ui.slate;

import com.weatherincluded.client.compat.McCompat.GuiDraw;
import com.weatherincluded.config.UiTheme;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

/**
 * Active UI theme tokens and drawing utilities for the unified INCLUDED UI & Weather HUD.
 */
public final class SlateTheme {
	private static UiTheme currentTheme = UiTheme.DARK_SLATE;

	public static int PANEL_BG = UiTheme.DARK_SLATE.panelBg();
	public static int SURFACE_BG = UiTheme.DARK_SLATE.surfaceBg();
	public static int SURFACE_HOVER = UiTheme.DARK_SLATE.surfaceHover();
	public static int SURFACE_ACTIVE = UiTheme.DARK_SLATE.surfaceActive();
	public static int INPUT_BG = UiTheme.DARK_SLATE.inputBg();
	public static int HEADER_BG = UiTheme.DARK_SLATE.headerBg();

	public static int BORDER_SUBTLE = UiTheme.DARK_SLATE.borderSubtle();
	public static int BORDER_HOVER = UiTheme.DARK_SLATE.borderHover();
	public static int ACCENT_CYAN = UiTheme.DARK_SLATE.accentPrimary();
	public static int ACCENT_BLUE = UiTheme.DARK_SLATE.accentSecondary();
	public static int ACCENT_FILL = UiTheme.DARK_SLATE.accentFill();
	public static int ACCENT_FILL_HOVER = UiTheme.DARK_SLATE.accentFillHover();

	public static int SUCCESS = UiTheme.DARK_SLATE.success();
	public static int WARNING = UiTheme.DARK_SLATE.warning();
	public static int DANGER = UiTheme.DARK_SLATE.danger();

	public static int TEXT_PRIMARY = UiTheme.DARK_SLATE.textPrimary();
	public static int TEXT_SECONDARY = UiTheme.DARK_SLATE.textSecondary();
	public static int TEXT_MUTED = UiTheme.DARK_SLATE.textMuted();
	public static int TEXT_DISABLED = UiTheme.DARK_SLATE.textDisabled();
	public static int TEXT_ON_ACCENT = UiTheme.DARK_SLATE.textOnAccent();
	public static int DROPDOWN_SHADOW = UiTheme.DARK_SLATE.dropdownShadow();
	public static boolean TEXT_SHADOW = !UiTheme.DARK_SLATE.isLight();

	private SlateTheme() {
	}

	public static UiTheme currentTheme() {
		return currentTheme;
	}

	public static void apply(UiTheme theme) {
		UiTheme next = Objects.requireNonNull(theme, "theme");
		currentTheme = next;
		PANEL_BG = next.panelBg();
		SURFACE_BG = next.surfaceBg();
		SURFACE_HOVER = next.surfaceHover();
		SURFACE_ACTIVE = next.surfaceActive();
		INPUT_BG = next.inputBg();
		HEADER_BG = next.headerBg();
		BORDER_SUBTLE = next.borderSubtle();
		BORDER_HOVER = next.borderHover();
		ACCENT_CYAN = next.accentPrimary();
		ACCENT_BLUE = next.accentSecondary();
		ACCENT_FILL = next.accentFill();
		ACCENT_FILL_HOVER = next.accentFillHover();
		SUCCESS = next.success();
		WARNING = next.warning();
		DANGER = next.danger();
		TEXT_PRIMARY = next.textPrimary();
		TEXT_SECONDARY = next.textSecondary();
		TEXT_MUTED = next.textMuted();
		TEXT_DISABLED = next.textDisabled();
		TEXT_ON_ACCENT = next.textOnAccent();
		DROPDOWN_SHADOW = next.dropdownShadow();
		TEXT_SHADOW = !next.isLight();
	}

	public static int withOpacity(int argb, float opacity) {
		int baseAlpha = (argb >>> 24) & 0xFF;
		int scaledAlpha = Math.max(0, Math.min(255, Math.round(baseAlpha * Math.max(0.0f, Math.min(1.0f, opacity)))));
		return (scaledAlpha << 24) | (argb & 0x00FFFFFF);
	}

	public static void drawText(GuiDraw graphics, Font font, String text, int x, int y, int color) {
		graphics.text(font, text, x, y, color, TEXT_SHADOW);
	}

	public static void drawText(GuiDraw graphics, Font font, Component text, int x, int y, int color) {
		graphics.text(font, text, x, y, color, TEXT_SHADOW);
	}

	public static void drawCenteredText(GuiDraw graphics, Font font, String text, int centerX, int y, int color) {
		graphics.text(font, text, centerX - font.width(text) / 2, y, color, TEXT_SHADOW);
	}

	public static void drawCenteredText(GuiDraw graphics, Font font, Component text, int centerX, int y, int color) {
		graphics.text(font, text, centerX - font.width(text) / 2, y, color, TEXT_SHADOW);
	}

	public static void drawCard(GuiDraw graphics, int x, int y, int width, int height, int bgColor, int borderColor) {
		graphics.fill(x, y, x + width, y + height, bgColor);
		graphics.outline(x, y, width, height, borderColor);
	}

	public static void drawPanel(GuiDraw graphics, int x, int y, int width, int height, float opacity) {
		int bg = withOpacity(PANEL_BG, opacity);
		int border = withOpacity(BORDER_SUBTLE, Math.max(0.35f, opacity));
		drawCard(graphics, x, y, width, height, bg, border);
		if (width > 4 && height > 4) {
			int accentAlpha = Math.round(0x88 * Math.max(0.25f, opacity));
			graphics.fill(x + 1, y + 1, x + width - 1, y + 2, (ACCENT_CYAN & 0x00FFFFFF) | (accentAlpha << 24));
		}
	}

	public static void drawPanel(GuiDraw graphics, int x, int y, int width, int height) {
		drawPanel(graphics, x, y, width, height, 1.0f);
	}

	public static void drawThemeSwatch(GuiDraw graphics, int x, int y, int size, UiTheme theme) {
		int half = Math.max(1, size / 2);
		graphics.fill(x, y, x + half, y + size, theme.panelBg() | 0xFF000000);
		graphics.fill(x + half, y, x + size, y + size, theme.accentPrimary() | 0xFF000000);
		graphics.outline(x, y, size, size, BORDER_HOVER);
	}

	public static void drawScrollbar(
		GuiDraw graphics,
		int trackX,
		int trackY,
		int trackH,
		double scrollOffset,
		double maxScroll,
		double visibleRatio
	) {
		if (trackH <= 0 || maxScroll <= 0.0) {
			return;
		}
		graphics.fill(trackX, trackY, trackX + 4, trackY + trackH, SURFACE_BG);
		int thumbH = Math.min(trackH, Math.max(12, (int) Math.round(trackH * Math.min(1.0, visibleRatio))));
		double clamped = Math.max(0.0, Math.min(1.0, scrollOffset / maxScroll));
		int thumbY = trackY + (int) Math.round(clamped * (trackH - thumbH));
		graphics.fill(trackX, thumbY, trackX + 4, thumbY + thumbH, ACCENT_BLUE);
	}

	public static String ellipsize(Font font, String text, int maxWidth) {
		if (text == null || text.isEmpty() || maxWidth <= 0) {
			return "";
		}
		if (font.width(text) <= maxWidth) {
			return text;
		}
		String ellipsis = "...";
		int ellipsisWidth = font.width(ellipsis);
		if (maxWidth <= ellipsisWidth) {
			return font.plainSubstrByWidth(ellipsis, maxWidth);
		}
		String trimmed = font.plainSubstrByWidth(text, maxWidth - ellipsisWidth);
		return trimmed + ellipsis;
	}

	public static String ellipsize(Font font, Component text, int maxWidth) {
		return text == null ? "" : ellipsize(font, text.getString(), maxWidth);
	}
}
