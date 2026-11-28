package com.weatherincluded.client.ui;

import com.weatherincluded.client.compat.McCompat.GuiDraw;
import com.weatherincluded.client.hud.WeatherHudRenderer;
import com.weatherincluded.client.ui.slate.BiomeIcon;
import com.weatherincluded.client.ui.slate.SlateTheme;
import com.weatherincluded.client.ui.slate.WeatherIcon;
import com.weatherincluded.config.ModConfig;
import com.weatherincluded.core.DimensionKind;
import com.weatherincluded.core.MoonPhase;
import com.weatherincluded.core.PhantomStatus;
import com.weatherincluded.core.WeatherCalculator;
import com.weatherincluded.core.WeatherCalculator.ForecastStep;
import com.weatherincluded.core.WeatherCalculator.NextTransition;
import com.weatherincluded.core.WeatherCondition;
import com.weatherincluded.core.WeatherSnapshot;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

/**
 * Renders the Draft C Atmospheric Split dashboard inside {@link WeatherConfigScreen}:
 * dynamic sky-gradient hero card on the left and forecast, sun/moon arc, phantom gauge,
 * and 8-day lunar cycle charts on the right.
 */
public final class WeatherDashboardView {
	private WeatherDashboardView() {
	}

	public static void render(
		GuiDraw graphics,
		Font font,
		WeatherSnapshot snapshot,
		ModConfig config,
		int panelLeft,
		int panelTop,
		int panelWidth,
		int panelHeight
	) {
		int pad = 8;
		int bodyX = panelLeft + pad;
		int bodyY = panelTop + 26;
		int bodyW = panelWidth - pad * 2;
		int bodyH = Math.max(150, panelHeight - 34);

		int heroW = Math.max(96, Math.round(bodyW * 0.31f));
		int gap = 6;
		int chartsX = bodyX + heroW + gap;
		int chartsW = bodyW - heroW - gap;

		drawSkyHeroCard(graphics, font, snapshot, config, bodyX, bodyY, heroW, bodyH);

		int card1H = Math.max(58, Math.round(bodyH * 0.355f));
		int row2Y = bodyY + card1H + 4;
		int row2H = Math.max(48, Math.round(bodyH * 0.305f));
		int card3Y = row2Y + row2H + 4;
		int card3H = Math.max(46, (bodyY + bodyH) - card3Y);

		drawForecastCard(graphics, font, snapshot, chartsX, bodyY, chartsW, card1H);

		int arcW = Math.max(92, (chartsW - 5) * 56 / 100);
		int phantomX = chartsX + arcW + 5;
		int phantomW = chartsW - arcW - 5;
		drawSunMoonArcCard(graphics, font, snapshot, config, chartsX, row2Y, arcW, row2H);
		drawPhantomCard(graphics, font, snapshot, phantomX, row2Y, phantomW, row2H);

		drawLunarCycleCard(graphics, font, snapshot, chartsX, card3Y, chartsW, card3H);
	}

	private static void drawSkyHeroCard(
		GuiDraw g,
		Font font,
		WeatherSnapshot snapshot,
		ModConfig config,
		int x,
		int y,
		int w,
		int h
	) {
		int[] skyColors = skyGradientColors(snapshot);
		g.fillGradient(x, y, x + w, y + h, skyColors[0], skyColors[1]);
		g.outline(x, y, w, h, SlateTheme.BORDER_SUBTLE);

		// Top strip: Biome left, Day calendar badge right
		String dayStr = String.valueOf(snapshot.dayNumber());
		int dayBadgeW = 10 + 3 + font.width(dayStr);
		BiomeIcon.draw(g, snapshot.biomeIcon(), x + 6, y + 5, 12);
		String biome = snapshot.biomeName() == null ? "" : snapshot.biomeName();
		String clippedBiome = SlateTheme.ellipsize(font, biome, Math.max(20, w - 26 - dayBadgeW));
		g.text(font, clippedBiome, x + 21, y + 7, 0xFFE2E8F0, true);

		int dayX = x + w - 6 - dayBadgeW;
		WeatherIcon.CALENDAR.draw(g, dayX, y + 6, 10);
		g.text(font, dayStr, dayX + 13, y + 7, 0xFFF8FAFC, true);

		// Center weather hero
		int centerAreaTop = y + 22;
		int centerAreaBot = y + h - 48;
		int heroCenterY = centerAreaTop + Math.max(0, (centerAreaBot - centerAreaTop - 52) / 2);
		WeatherIcon.forCondition(snapshot.condition(), snapshot.moonPhase()).draw(g, x + (w - 32) / 2, heroCenterY, 32);

		String condLabel = SlateTheme.ellipsize(font, Component.translatable(snapshot.condition().translationKey()).getString(), w - 12);
		int condX = x + (w - font.width(condLabel)) / 2;
		g.text(font, condLabel, condX, heroCenterY + 35, 0xFFFFFFFF, true);

		String clockStr = WeatherCalculator.formatClock(snapshot.dayTimeTicks(), config.use24HourClock);
		int clockX = x + (w - font.width(clockStr)) / 2;
		g.text(font, clockStr, clockX, heroCenterY + 46, 0xFFCBD5E1, true);

		// Bottom translucent sleep & moon pills
		int pillW = w - 12;
		int sleepY = y + h - 44;
		int moonY = y + h - 23;
		SlateTheme.drawCard(g, x + 6, sleepY, pillW, 18, 0x66090D1F, 0x44FFFFFF);
		WeatherIcon.BED_SLEEP.draw(g, x + 10, sleepY + 3, 12, snapshot.canSleepNow() ? 0xFFFFFFFF : 0x66FFFFFF);
		String sleepKey = snapshot.canSleepNow() ? "weather_included.hud.sleep_ready" : "weather_included.hud.daytime_short";
		String sleepText = SlateTheme.ellipsize(font, Component.translatable(sleepKey).getString(), pillW - 22);
		g.text(font, sleepText, x + 25, sleepY + 5, snapshot.canSleepNow() ? 0xFF34D399 : 0xFFCBD5E1, true);

		SlateTheme.drawCard(g, x + 6, moonY, pillW, 18, 0x66090D1F, 0x44FFFFFF);
		WeatherIcon.forMoonPhase(snapshot.moonPhase()).draw(g, x + 10, moonY + 3, 12);
		String moonLabel = snapshot.dimension() == DimensionKind.OVERWORLD
			? Component.translatable(snapshot.moonPhase().translationKey()).getString()
			: "-";
		String moonText = SlateTheme.ellipsize(font, moonLabel, pillW - 22);
		g.text(font, moonText, x + 25, moonY + 5, 0xFFF8FAFC, true);
	}

	private static void drawForecastCard(GuiDraw g, Font font, WeatherSnapshot snapshot, int x, int y, int w, int h) {
		SlateTheme.drawCard(g, x, y, w, h, SlateTheme.SURFACE_BG, SlateTheme.BORDER_SUBTLE);
		SlateTheme.drawText(g, font, Component.translatable("weather_included.dashboard.forecast"), x + 6, y + 4, SlateTheme.TEXT_PRIMARY);

		boolean available = snapshot.forecast().available() && snapshot.dimension() == DimensionKind.OVERWORLD;
		NextTransition trans = available ? WeatherCalculator.nextTransition(snapshot) : null;
		String statusText = !available
			? Component.translatable("weather_included.dashboard.local_mode").getString()
			: (trans != null
				? Component.translatable(trans.nextCondition().translationKey()).getString() + " " + WeatherCalculator.formatMinutesCompact(trans.ticksRemaining())
				: Component.translatable("weather_included.dashboard.steady").getString());
		int statusColor = available ? SlateTheme.ACCENT_CYAN : SlateTheme.TEXT_MUTED;
		String clippedStatus = SlateTheme.ellipsize(font, statusText, Math.max(40, w - 90));
		SlateTheme.drawText(g, font, clippedStatus, x + w - 6 - font.width(clippedStatus), y + 4, statusColor);

		List<ForecastStep> steps = WeatherCalculator.buildForecastSteps(snapshot);
		int cols = steps.size();
		int gap = 3;
		int innerW = w - 12;
		int colW = (innerW - gap * (cols - 1)) / cols;
		int rowY = y + 15;
		int chipH = 26;

		int plotTop = rowY + chipH + 3;
		int plotBot = y + h - 4;
		int plotH = Math.max(8, plotBot - plotTop);

		int[] px = new int[cols];
		int[] py = new int[cols];

		for (int i = 0; i < cols; i++) {
			ForecastStep step = steps.get(i);
			int cx = x + 6 + i * (colW + gap);
			boolean active = i == 0;
			SlateTheme.drawCard(
				g,
				cx,
				rowY,
				colW,
				chipH,
				active ? SlateTheme.SURFACE_ACTIVE : SlateTheme.INPUT_BG,
				active ? SlateTheme.ACCENT_CYAN : SlateTheme.BORDER_SUBTLE
			);

			String timeLbl = i == 0
				? Component.translatable("weather_included.dashboard.now").getString()
				: ("+" + step.offsetMinutes() + "m");
			SlateTheme.drawCenteredText(g, font, SlateTheme.ellipsize(font, timeLbl, colW - 2), cx + colW / 2, rowY + 2, active ? SlateTheme.TEXT_PRIMARY : SlateTheme.TEXT_MUTED);
			WeatherIcon.forCondition(step.condition(), snapshot.moonPhase()).draw(g, cx + (colW - 12) / 2, rowY + 12, 12);

			px[i] = cx + colW / 2;
			py[i] = plotBot - Math.round((step.intensityPercent() / 100.0f) * plotH);

			// Subtle intensity column bar under point
			int barH = Math.max(1, plotBot - py[i]);
			int barColor = (stepColor(step.condition()) & 0x00FFFFFF) | 0x44000000;
			g.fill(cx + 2, plotBot - barH, cx + colW - 2, plotBot, barColor);
		}

		g.fill(x + 6, plotBot, x + w - 6, plotBot + 1, SlateTheme.BORDER_SUBTLE);
		for (int i = 0; i < cols - 1; i++) {
			drawLine(g, px[i], py[i], px[i + 1], py[i + 1], SlateTheme.ACCENT_CYAN);
		}
		for (int i = 0; i < cols; i++) {
			g.fill(px[i] - 1, py[i] - 1, px[i] + 2, py[i] + 2, i == 0 ? SlateTheme.WARNING : SlateTheme.ACCENT_CYAN);
		}
	}

	private static void drawSunMoonArcCard(
		GuiDraw g,
		Font font,
		WeatherSnapshot snapshot,
		ModConfig config,
		int x,
		int y,
		int w,
		int h
	) {
		SlateTheme.drawCard(g, x, y, w, h, SlateTheme.SURFACE_BG, SlateTheme.BORDER_SUBTLE);
		SlateTheme.drawText(g, font, Component.translatable("weather_included.dashboard.day_arc"), x + 6, y + 4, SlateTheme.TEXT_PRIMARY);
		String clockStr = WeatherCalculator.formatClock(snapshot.dayTimeTicks(), config.use24HourClock);
		SlateTheme.drawText(g, font, clockStr, x + w - 6 - font.width(clockStr), y + 4, SlateTheme.ACCENT_CYAN);

		int plotX = x + 8;
		int plotW = w - 16;
		int plotTop = y + 16;
		int plotBot = y + h - 11;
		int horizonY = plotTop + (plotBot - plotTop) / 2;

		// Night tint on right half (12000..24000)
		int nightX = plotX + plotW / 2;
		g.fill(nightX, plotTop, plotX + plotW, plotBot, 0x220F172A);

		// Horizon line & sleep readiness marker (tick 12542)
		for (int hx = plotX; hx < plotX + plotW; hx += 4) {
			g.fill(hx, horizonY, Math.min(plotX + plotW, hx + 2), horizonY + 1, SlateTheme.BORDER_SUBTLE);
		}
		int sleepX = plotX + (12542 * plotW) / WeatherCalculator.TICKS_PER_DAY;
		g.fill(sleepX, plotTop + 1, sleepX + 1, horizonY, SlateTheme.SUCCESS);

		// Sinusoidal 24h solar arc (tick 0 = 06:00 sunrise rising, 6000 = 12:00 peak, 12000 = sunset, 18000 = midnight)
		int segs = 24;
		int amp = Math.max(6, (plotBot - plotTop) / 2 - 2);
		int prevX = plotX;
		int prevY = horizonY;
		for (int s = 1; s <= segs; s++) {
			int curX = plotX + (s * plotW) / segs;
			double rad = (s / (double) segs) * Math.PI * 2.0;
			int curY = horizonY - (int) Math.round(Math.sin(rad) * amp);
			int arcCol = s <= segs / 2 ? SlateTheme.WARNING : SlateTheme.TEXT_MUTED;
			drawLine(g, prevX, prevY, curX, curY, arcCol);
			prevX = curX;
			prevY = curY;
		}

		// Current sun/moon orb
		int orbX = plotX + (snapshot.dayTimeTicks() * plotW) / WeatherCalculator.TICKS_PER_DAY;
		double curRad = (snapshot.dayTimeTicks() / (double) WeatherCalculator.TICKS_PER_DAY) * Math.PI * 2.0;
		int orbY = horizonY - (int) Math.round(Math.sin(curRad) * amp);
		int orbColor = Math.sin(curRad) >= 0 ? 0xFFFACC15 : 0xFFE2E8F0;
		SlateTheme.drawCard(g, orbX - 2, orbY - 2, 5, 5, orbColor, 0xFF1E293B);

		// Bottom axis markers
		int lblY = y + h - 10;
		SlateTheme.drawText(g, font, "06", plotX, lblY, SlateTheme.TEXT_MUTED);
		SlateTheme.drawCenteredText(g, font, "12", plotX + plotW / 4, lblY, SlateTheme.TEXT_MUTED);
		SlateTheme.drawCenteredText(g, font, "18", plotX + plotW / 2, lblY, SlateTheme.TEXT_MUTED);
		SlateTheme.drawText(g, font, "00", plotX + (plotW * 3) / 4 - font.width("00") / 2, lblY, SlateTheme.TEXT_MUTED);
	}

	private static void drawPhantomCard(GuiDraw g, Font font, WeatherSnapshot snapshot, int x, int y, int w, int h) {
		SlateTheme.drawCard(g, x, y, w, h, SlateTheme.SURFACE_BG, SlateTheme.BORDER_SUBTLE);
		SlateTheme.drawText(g, font, Component.translatable("weather_included.dashboard.phantoms"), x + 6, y + 4, SlateTheme.TEXT_PRIMARY);

		PhantomStatus status = WeatherCalculator.phantomStatus(snapshot.timeSinceRestTicks());
		int statusColor = WeatherHudRenderer.phantomColor(status);
		String label = WeatherHudRenderer.phantomLabel(snapshot.timeSinceRestTicks(), status);

		WeatherIcon.forPhantomStatus(status).draw(g, x + 6, y + 16, 14);
		SlateTheme.drawText(g, font, SlateTheme.ellipsize(font, label, Math.max(20, w - 28)), x + 23, y + 19, statusColor);

		int barX = x + 6;
		int barW = Math.max(24, w - 12);
		int barY = y + h - 18;
		g.fill(barX, barY, barX + barW, barY + 5, SlateTheme.INPUT_BG);
		float ratio = snapshot.timeSinceRestTicks() < 0
			? 0.0f
			: Math.min(1.0f, snapshot.timeSinceRestTicks() / (float) WeatherCalculator.PHANTOM_DANGER_TICKS);
		int fillW = Math.round(barW * ratio);
		if (fillW > 0) {
			g.fill(barX, barY, barX + fillW, barY + 5, statusColor);
		}
		// 48000/72000 (2-day warning notch)
		int warnX = barX + (barW * 2) / 3;
		g.fill(warnX, barY - 1, warnX + 1, barY + 6, SlateTheme.BORDER_HOVER);

		SlateTheme.drawText(g, font, "0m", barX, y + h - 10, SlateTheme.TEXT_MUTED);
		String maxStr = "60m";
		SlateTheme.drawText(g, font, maxStr, barX + barW - font.width(maxStr), y + h - 10, SlateTheme.TEXT_MUTED);
	}

	private static void drawLunarCycleCard(GuiDraw g, Font font, WeatherSnapshot snapshot, int x, int y, int w, int h) {
		SlateTheme.drawCard(g, x, y, w, h, SlateTheme.SURFACE_BG, SlateTheme.BORDER_SUBTLE);
		SlateTheme.drawText(g, font, Component.translatable("weather_included.dashboard.lunar_cycle"), x + 6, y + 4, SlateTheme.TEXT_PRIMARY);
		String slimeText = Component.translatable("weather_included.hud.slime_pct", snapshot.moonPhase().slimePercent()).getString();
		SlateTheme.drawText(g, font, slimeText, x + w - 6 - font.width(slimeText), y + 4, SlateTheme.WARNING);

		int cols = 8;
		int innerW = w - 12;
		int colW = innerW / cols;
		int iconY = y + 15;
		int plotTop = iconY + 13;
		int plotBot = y + h - 12;
		int plotH = Math.max(8, plotBot - plotTop);

		int[] px = new int[cols];
		int[] py = new int[cols];
		int baseIdx = snapshot.moonPhase().index();

		for (int d = 0; d < cols; d++) {
			MoonPhase phase = MoonPhase.fromIndex(baseIdx + d);
			int cx = x + 6 + d * colW + colW / 2;
			WeatherIcon.forMoonPhase(phase).draw(g, cx - 5, iconY, 10);

			px[d] = cx;
			py[d] = plotBot - Math.round((phase.slimePercent() / 100.0f) * plotH);

			String dayLbl = d == 0 ? ("#" + snapshot.dayNumber()) : ("+" + d);
			int lblColor = d == 0 ? SlateTheme.TEXT_PRIMARY : SlateTheme.TEXT_MUTED;
			SlateTheme.drawCenteredText(g, font, dayLbl, cx, y + h - 10, lblColor);
		}

		for (int d = 0; d < cols - 1; d++) {
			drawLine(g, px[d], py[d], px[d + 1], py[d + 1], SlateTheme.ACCENT_BLUE);
		}
		for (int d = 0; d < cols; d++) {
			MoonPhase phase = MoonPhase.fromIndex(baseIdx + d);
			int dotCol = phase == MoonPhase.FULL_MOON ? SlateTheme.WARNING : SlateTheme.ACCENT_CYAN;
			g.fill(px[d] - 1, py[d] - 1, px[d] + 2, py[d] + 2, dotCol);
		}
	}

	private static int[] skyGradientColors(WeatherSnapshot snapshot) {
		if (snapshot.dimension() == DimensionKind.NETHER) {
			return new int[] {0xFF450A0A, 0xFF7F1D1D};
		}
		if (snapshot.dimension() == DimensionKind.END) {
			return new int[] {0xFF1E1035, 0xFF4C1D95};
		}
		WeatherCondition cond = snapshot.condition();
		if (cond == WeatherCondition.THUNDER_RAIN || cond == WeatherCondition.THUNDER_SNOW || cond == WeatherCondition.DRY_THUNDER) {
			return new int[] {0xFF1E293B, 0xFF334155};
		}
		if (cond == WeatherCondition.RAIN || cond == WeatherCondition.SNOW || cond == WeatherCondition.DRY_RAIN) {
			return new int[] {0xFF334155, 0xFF64748B};
		}
		if (WeatherCalculator.isNight(snapshot.dayTimeTicks())) {
			return new int[] {0xFF090D1F, 0xFF1E1B4B};
		}
		int t = snapshot.dayTimeTicks();
		if (t >= 11000 && t < 12600) {
			return new int[] {0xFF7C2D12, 0xFFEA580C};
		}
		return new int[] {0xFF1D4ED8, 0xFF38BDF8};
	}

	private static int stepColor(WeatherCondition cond) {
		return switch (cond) {
			case THUNDER_RAIN, THUNDER_SNOW, DRY_THUNDER -> SlateTheme.WARNING;
			case RAIN, SNOW, DRY_RAIN -> SlateTheme.ACCENT_CYAN;
			default -> SlateTheme.SUCCESS;
		};
	}

	private static void drawLine(GuiDraw g, int x0, int y0, int x1, int y1, int color) {
		int dx = Math.abs(x1 - x0);
		int dy = Math.abs(y1 - y0);
		int sx = x0 < x1 ? 1 : -1;
		int sy = y0 < y1 ? 1 : -1;
		int err = dx - dy;
		int cx = x0;
		int cy = y0;
		while (true) {
			g.fill(cx, cy, cx + 1, cy + 1, color);
			if (cx == x1 && cy == y1) {
				break;
			}
			int e2 = 2 * err;
			if (e2 > -dy) {
				err -= dy;
				cx += sx;
			}
			if (e2 < dx) {
				err += dx;
				cy += sy;
			}
		}
	}
}
