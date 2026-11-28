package com.weatherincluded.client.hud;

import com.weatherincluded.client.compat.McCompat;
import com.weatherincluded.client.compat.McCompat.GuiDraw;
import com.weatherincluded.client.ui.slate.BiomeIcon;
import com.weatherincluded.client.ui.slate.SlateTheme;
import com.weatherincluded.client.ui.slate.WeatherIcon;
import com.weatherincluded.config.ModConfig;
import com.weatherincluded.core.DimensionKind;
import com.weatherincluded.core.HudBiomeStyle;
import com.weatherincluded.core.HudDayStyle;
import com.weatherincluded.core.HudLayoutCalculator;
import com.weatherincluded.core.HudLayoutCalculator.Position;
import com.weatherincluded.core.HudLayoutFlow;
import com.weatherincluded.core.HudModuleId;
import com.weatherincluded.core.HudMoonStyle;
import com.weatherincluded.core.HudPhantomStyle;
import com.weatherincluded.core.HudSleepStyle;
import com.weatherincluded.core.HudWeatherStyle;
import com.weatherincluded.core.PhantomStatus;
import com.weatherincluded.core.WeatherCalculator;
import com.weatherincluded.core.WeatherCalculator.ForecastStep;
import com.weatherincluded.core.WeatherCalculator.NextTransition;
import com.weatherincluded.core.WeatherCondition;
import com.weatherincluded.core.WeatherForecast.ForecastEvent;
import com.weatherincluded.core.WeatherSnapshot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

/**
 * Modular HUD renderer supporting preset and custom reorderable Weather Included layouts:
 * Forecast Chips, Compact Badge, Hybrid Pill, Overlap Icon, Detailed Card, and Custom.
 */
public final class WeatherHudRenderer {
	private static final int PAD_X = 4;
	private static final int PAD_Y = 2;
	private static final int GAP_Y = 2;
	private static final int GAP_X = 4;

	public record HudSize(int baseWidth, int baseHeight) {
	}

	@FunctionalInterface
	private interface BlockDrawer {
		void draw(GuiDraw graphics, int x, int y, int slotWidth);
	}

	private record ModuleBlock(
		HudModuleId id,
		int width,
		int height,
		boolean compactStatusStrip,
		BlockDrawer drawer
	) {
	}

	private record LayoutPlan(
		int width,
		int height,
		int padX,
		int padY,
		List<PlacedBlock> placed,
		List<Integer> rowDividersX,
		int dividerTopY,
		int dividerBottomY
	) {
	}

	private record PlacedBlock(int x, int y, int slotWidth, ModuleBlock block) {
	}

	private WeatherHudRenderer() {
	}

	public static boolean shouldRenderInWorld(Minecraft mc, ModConfig config, WeatherSnapshot snapshot) {
		if (!config.hudEnabled || mc.level == null || mc.player == null || McCompat.isGuiHidden(mc)) {
			return false;
		}
		if (config.hideInDebugScreen && McCompat.isDebugOverlayVisible(mc)) {
			return false;
		}
		if (config.hideInOtherDimensions && snapshot.dimension() != DimensionKind.OVERWORLD) {
			return false;
		}
		return true;
	}

	public static Position computePosition(Font font, WeatherSnapshot snapshot, ModConfig config, int screenW, int screenH) {
		HudSize size = measure(font, snapshot, config);
		return HudLayoutCalculator.calculate(
			config.anchor,
			config.offsetX,
			config.offsetY,
			size.baseWidth(),
			size.baseHeight(),
			config.hudScale,
			screenW,
			screenH
		);
	}

	public static HudSize measure(Font font, WeatherSnapshot snapshot, ModConfig config) {
		LayoutPlan plan = buildPlan(font, snapshot, config);
		return new HudSize(plan.width(), plan.height());
	}

	public static Position renderLive(GuiDraw graphics, Minecraft mc, WeatherSnapshot snapshot, ModConfig config) {
		int screenW = mc.getWindow().getGuiScaledWidth();
		int screenH = mc.getWindow().getGuiScaledHeight();
		Position pos = computePosition(mc.font, snapshot, config, screenW, screenH);
		renderAt(graphics, mc.font, snapshot, config, pos.x(), pos.y(), false);
		return pos;
	}

	public static void renderAt(
		GuiDraw graphics,
		Font font,
		WeatherSnapshot snapshot,
		ModConfig config,
		int x,
		int y,
		boolean previewHighlight
	) {
		LayoutPlan plan = buildPlan(font, snapshot, config);
		graphics.pushScale(x, y, config.hudScale);
		try {
			if (!config.frameless && config.backgroundOpacity > 0.01f) {
				SlateTheme.drawPanel(graphics, 0, 0, plan.width(), plan.height(), config.backgroundOpacity);
			}
			if (previewHighlight) {
				graphics.outline(-1, -1, plan.width() + 2, plan.height() + 2, SlateTheme.ACCENT_CYAN);
			}
			for (int divX : plan.rowDividersX()) {
				graphics.fill(divX, plan.dividerTopY(), divX + 1, plan.dividerBottomY(), SlateTheme.BORDER_SUBTLE);
			}
			for (PlacedBlock item : plan.placed()) {
				item.block().drawer().draw(graphics, item.x(), item.y(), item.slotWidth());
			}
		} finally {
			graphics.popScale();
		}
	}

	private static LayoutPlan buildPlan(Font font, WeatherSnapshot snapshot, ModConfig config) {
		config.sanitize();
		List<ModuleBlock> blocks = new ArrayList<>();
		for (HudModuleId id : config.moduleOrder) {
			ModuleBlock block = buildModuleBlock(id, font, snapshot, config);
			if (block != null) {
				blocks.add(block);
			}
		}
		if (blocks.isEmpty()) {
			ModuleBlock fallback = new ModuleBlock(
				HudModuleId.WEATHER,
				16,
				16,
				false,
				(g, bx, by, sw) -> WeatherIcon.forCondition(snapshot.condition(), snapshot.moonPhase()).draw(g, bx, by, 16)
			);
			blocks.add(fallback);
		}

		boolean singleBareIcon = config.frameless && blocks.size() == 1 && blocks.getFirst().id() == HudModuleId.WEATHER
			&& (config.weatherStyle == HudWeatherStyle.ICON_ONLY || config.weatherStyle == HudWeatherStyle.OVERLAP_BADGE);
		int padX = singleBareIcon ? 1 : PAD_X;
		int topPad = singleBareIcon ? 1 : PAD_Y + 1;
		int botPad = singleBareIcon ? 1 : PAD_Y;

		List<PlacedBlock> placed = new ArrayList<>();
		List<Integer> dividersX = new ArrayList<>();
		int innerW;
		int innerH;
		int divTop = topPad + 1;
		int divBot = topPad + 13;

		if (config.layoutFlow == HudLayoutFlow.ROW) {
			int curX = padX;
			int maxH = 0;
			for (ModuleBlock b : blocks) {
				maxH = Math.max(maxH, b.height());
			}
			for (int i = 0; i < blocks.size(); i++) {
				ModuleBlock b = blocks.get(i);
				if (i > 0) {
					curX += 4;
					dividersX.add(curX);
					curX += 4;
				}
				int by = topPad + (maxH - b.height()) / 2;
				placed.add(new PlacedBlock(curX, by, b.width(), b));
				curX += b.width();
			}
			innerW = Math.max(16, curX - padX);
			innerH = Math.max(16, maxH);
			divTop = topPad + Math.max(1, (innerH - 12) / 2);
			divBot = divTop + Math.min(12, innerH);
		} else if (config.layoutFlow == HudLayoutFlow.SPLIT_LEFT && blocks.size() > 1) {
			ModuleBlock left = blocks.getFirst();
			int rightMaxW = 0;
			int rightTotalH = 0;
			for (int i = 1; i < blocks.size(); i++) {
				ModuleBlock b = blocks.get(i);
				rightMaxW = Math.max(rightMaxW, b.width());
				rightTotalH += b.height();
				if (i > 1) {
					rightTotalH += GAP_Y - 1;
				}
			}
			innerH = Math.max(left.height(), rightTotalH);
			innerW = left.width() + GAP_X + rightMaxW;

			int leftY = topPad + (innerH - left.height()) / 2;
			placed.add(new PlacedBlock(padX, leftY, left.width(), left));

			int rightX = padX + left.width() + GAP_X;
			int curY = topPad + (innerH - rightTotalH) / 2;
			for (int i = 1; i < blocks.size(); i++) {
				ModuleBlock b = blocks.get(i);
				placed.add(new PlacedBlock(rightX, curY, rightMaxW, b));
				curY += b.height() + GAP_Y - 1;
			}
		} else {
			// STACK layout with automatic Day + Status header pairing when adjacent
			record StackRow(ModuleBlock left, ModuleBlock right, int width, int height) {
			}
			List<StackRow> rows = new ArrayList<>();
			for (int i = 0; i < blocks.size(); i++) {
				ModuleBlock cur = blocks.get(i);
				if (i + 1 < blocks.size() && canPairInHeader(cur, blocks.get(i + 1))) {
					ModuleBlock next = blocks.get(i + 1);
					int rowW = cur.width() + 5 + next.width();
					int rowH = Math.max(cur.height(), next.height());
					rows.add(new StackRow(cur, next, rowW, rowH));
					i++;
				} else {
					rows.add(new StackRow(cur, null, cur.width(), cur.height()));
				}
			}
			int maxW = 0;
			int totalH = 0;
			for (int i = 0; i < rows.size(); i++) {
				StackRow r = rows.get(i);
				maxW = Math.max(maxW, r.width());
				totalH += r.height();
				if (i > 0) {
					totalH += GAP_Y;
				}
			}
			innerW = Math.max(16, maxW);
			innerH = Math.max(16, totalH);
			int curY = topPad;
			for (StackRow r : rows) {
				if (r.right() != null) {
					int ly = curY + (r.height() - r.left().height()) / 2;
					int ry = curY + (r.height() - r.right().height()) / 2;
					placed.add(new PlacedBlock(padX, ly, r.left().width(), r.left()));
					placed.add(new PlacedBlock(padX + innerW - r.right().width(), ry, r.right().width(), r.right()));
				} else {
					placed.add(new PlacedBlock(padX, curY, innerW, r.left()));
				}
				curY += r.height() + GAP_Y;
			}
		}

		return new LayoutPlan(innerW + padX * 2, innerH + topPad + botPad, padX, topPad, placed, dividersX, divTop, divBot);
	}

	private static boolean canPairInHeader(ModuleBlock a, ModuleBlock b) {
		return (a.id() == HudModuleId.DAY && b.id() == HudModuleId.STATUS_ICONS && b.compactStatusStrip())
			|| (a.id() == HudModuleId.STATUS_ICONS && a.compactStatusStrip() && b.id() == HudModuleId.DAY);
	}

	private static ModuleBlock buildModuleBlock(HudModuleId id, Font font, WeatherSnapshot snapshot, ModConfig config) {
		return switch (id) {
			case WEATHER -> buildWeatherBlock(font, snapshot, config);
			case DAY -> buildDayBlock(font, snapshot, config);
			case STATUS_ICONS -> buildStatusBlock(font, snapshot, config);
			case CLOCK -> buildClockBlock(font, snapshot, config);
			case BIOME -> buildBiomeBlock(font, snapshot, config);
		};
	}

	private static ModuleBlock buildWeatherBlock(Font font, WeatherSnapshot snapshot, ModConfig config) {
		if (config.weatherStyle == HudWeatherStyle.HIDDEN) {
			return null;
		}
		WeatherIcon mainIcon = WeatherIcon.forCondition(snapshot.condition(), snapshot.moonPhase());

		if (config.weatherStyle == HudWeatherStyle.ICON_ONLY) {
			return new ModuleBlock(HudModuleId.WEATHER, 16, 16, false, (g, x, y, sw) -> mainIcon.draw(g, x, y, 16));
		}

		if (config.weatherStyle == HudWeatherStyle.OVERLAP_BADGE) {
			NextTransition trans = config.showForecast ? WeatherCalculator.nextTransition(snapshot) : null;
			boolean showTimeInline = trans != null && config.layoutFlow == HudLayoutFlow.ROW;
			String timeStr = trans != null ? WeatherCalculator.formatMinutesCompact(trans.ticksRemaining()) : "";
			int w = 22 + (showTimeInline ? 3 + font.width(timeStr) : 0);
			int h = 18;
			int timeColor = trans != null ? transitionColor(trans.nextCondition()) : SlateTheme.TEXT_MUTED;
			return new ModuleBlock(HudModuleId.WEATHER, w, h, false, (g, x, y, sw) -> {
				mainIcon.draw(g, x, y, 16);
				if (trans != null) {
					WeatherIcon nextIcon = WeatherIcon.forCondition(trans.nextCondition(), snapshot.moonPhase());
					SlateTheme.drawCard(g, x + 10, y + 6, 12, 12, SlateTheme.PANEL_BG | 0xFF000000, SlateTheme.BORDER_HOVER);
					nextIcon.draw(g, x + 11, y + 7, 10);
					if (showTimeInline) {
						SlateTheme.drawText(g, font, timeStr, x + 25, y + 5, timeColor);
					}
				}
			});
		}

		if (config.weatherStyle == HudWeatherStyle.CHIPS) {
			if (config.showForecast && snapshot.forecast().available()) {
				List<ForecastStep> steps = WeatherCalculator.buildForecastSteps(snapshot);
				ForecastStep s0 = steps.get(0);
				ForecastStep s1 = steps.get(2);
				ForecastStep s2 = steps.get(4);
				String t1 = s1.offsetMinutes() + "m";
				String t2 = s2.offsetMinutes() + "m";
				int w0 = 14;
				int w1 = 2 + 12 + 2 + font.width(t1) + 2;
				int w2 = 2 + 12 + 2 + font.width(t2) + 2;
				int totalW = w0 + 2 + w1 + 2 + w2;
				return new ModuleBlock(HudModuleId.WEATHER, totalW, 14, false, (g, x, y, sw) -> {
					drawWeatherChip(g, font, x, y, w0, 14, WeatherIcon.forCondition(s0.condition(), snapshot.moonPhase()), null, true);
					int x1 = x + w0 + 2;
					drawWeatherChip(g, font, x1, y, w1, 14, WeatherIcon.forCondition(s1.condition(), snapshot.moonPhase()), t1, false);
					int x2 = x1 + w1 + 2;
					drawWeatherChip(g, font, x2, y, w2, 14, WeatherIcon.forCondition(s2.condition(), snapshot.moonPhase()), t2, false);
				});
			}
			String label = Component.translatable(snapshot.condition().translationKey()).getString();
			int chipW = 2 + 12 + 2 + font.width(label) + 3;
			return new ModuleBlock(HudModuleId.WEATHER, chipW, 14, false, (g, x, y, sw) ->
				drawWeatherChip(g, font, x, y, chipW, 14, mainIcon, label, true)
			);
		}

		// ICON_LABEL (classic detailed weather header + optional forecast text row)
		String label = Component.translatable(snapshot.condition().translationKey()).getString();
		ForecastEvent fcEvent = (config.showForecast && snapshot.forecast().available())
			? WeatherCalculator.computeNextForecastEvent(snapshot.forecast())
			: null;
		String fcText = fcEvent != null
			? Component.translatable(fcEvent.type().translationKey(), WeatherCalculator.formatDurationShort(fcEvent.ticksRemaining())).getString()
			: null;
		int row0W = 16 + 4 + font.width(label);
		int row1W = fcText != null ? 14 + 4 + font.width(fcText) : 0;
		int h = fcText != null ? 27 : 16;
		return new ModuleBlock(HudModuleId.WEATHER, Math.max(row0W, row1W), h, false, (g, x, y, sw) -> {
			mainIcon.draw(g, x, y, 16);
			SlateTheme.drawText(g, font, label, x + 20, y + 4, SlateTheme.TEXT_PRIMARY);
			if (fcText != null) {
				WeatherIcon.FORECAST.draw(g, x + 1, y + 15, 12);
				SlateTheme.drawText(g, font, fcText, x + 18, y + 17, SlateTheme.ACCENT_CYAN);
			}
		});
	}

	private static void drawWeatherChip(
		GuiDraw g,
		Font font,
		int x,
		int y,
		int w,
		int h,
		WeatherIcon icon,
		String label,
		boolean active
	) {
		int bg = active ? SlateTheme.SURFACE_ACTIVE : SlateTheme.SURFACE_BG;
		int border = active ? SlateTheme.ACCENT_CYAN : SlateTheme.BORDER_SUBTLE;
		SlateTheme.drawCard(g, x, y, w, h, bg, border);
		boolean hasLabel = label != null && !label.isEmpty();
		int iconX = hasLabel ? x + 2 : x + (w - 12) / 2;
		int iconY = y + (h - 12) / 2;
		icon.draw(g, iconX, iconY, 12);
		if (hasLabel) {
			SlateTheme.drawText(g, font, label, x + 16, y + 3, active ? SlateTheme.TEXT_PRIMARY : SlateTheme.TEXT_SECONDARY);
		}
	}

	private static ModuleBlock buildDayBlock(Font font, WeatherSnapshot snapshot, ModConfig config) {
		if (config.dayStyle == HudDayStyle.HIDDEN) {
			return null;
		}
		NextTransition trans = (config.weatherStyle == HudWeatherStyle.OVERLAP_BADGE
			&& config.layoutFlow == HudLayoutFlow.SPLIT_LEFT
			&& config.showForecast)
			? WeatherCalculator.nextTransition(snapshot)
			: null;
		String transSuffix = trans != null ? (" " + WeatherCalculator.formatMinutesCompact(trans.ticksRemaining())) : "";
		int transColor = trans != null ? transitionColor(trans.nextCondition()) : SlateTheme.ACCENT_CYAN;

		if (config.dayStyle == HudDayStyle.CALENDAR_ICON) {
			String num = String.valueOf(snapshot.dayNumber());
			int w = 12 + 3 + font.width(num) + (trans != null ? font.width(transSuffix) : 0);
			return new ModuleBlock(HudModuleId.DAY, w, 12, false, (g, x, y, sw) -> {
				WeatherIcon.CALENDAR.draw(g, x, y, 12);
				SlateTheme.drawText(g, font, num, x + 15, y + 2, SlateTheme.TEXT_PRIMARY);
				if (trans != null) {
					SlateTheme.drawText(g, font, transSuffix, x + 15 + font.width(num), y + 2, transColor);
				}
			});
		}

		String text = config.dayStyle == HudDayStyle.WORD
			? Component.translatable("weather_included.hud.day_word", snapshot.dayNumber()).getString()
			: ("#" + snapshot.dayNumber());
		int w = font.width(text) + (trans != null ? font.width(transSuffix) : 0);
		return new ModuleBlock(HudModuleId.DAY, w, 10, false, (g, x, y, sw) -> {
			SlateTheme.drawText(g, font, text, x, y + 1, SlateTheme.TEXT_PRIMARY);
			if (trans != null) {
				SlateTheme.drawText(g, font, transSuffix, x + font.width(text), y + 1, transColor);
			}
		});
	}

	private static ModuleBlock buildStatusBlock(Font font, WeatherSnapshot snapshot, ModConfig config) {
		boolean showMoon = config.showMoonPhase && config.moonStyle != HudMoonStyle.HIDDEN && snapshot.dimension() == DimensionKind.OVERWORLD;
		boolean showSleep = config.showSleepIndicator && config.sleepStyle != HudSleepStyle.HIDDEN
			&& (config.sleepStyle == HudSleepStyle.DIMMED_OR_LIT || snapshot.canSleepNow());
		boolean showPhantom = config.showPhantomTimer && config.phantomStyle != HudPhantomStyle.HIDDEN;
		if (!showMoon && !showSleep && !showPhantom) {
			return null;
		}

		boolean detailed = config.moonStyle == HudMoonStyle.ICON_AND_NAME || config.phantomStyle == HudPhantomStyle.ICON_AND_TIMER;
		if (!detailed) {
			List<WeatherIcon> icons = new ArrayList<>(3);
			List<Integer> tints = new ArrayList<>(3);
			if (showMoon) {
				icons.add(WeatherIcon.forMoonPhase(snapshot.moonPhase()));
				tints.add(0xFFFFFFFF);
			}
			if (showSleep) {
				icons.add(WeatherIcon.BED_SLEEP);
				tints.add(snapshot.canSleepNow() ? 0xFFFFFFFF : 0x4DFFFFFF);
			}
			if (showPhantom) {
				PhantomStatus pStatus = WeatherCalculator.phantomStatus(snapshot.timeSinceRestTicks());
				icons.add(WeatherIcon.forPhantomStatus(pStatus));
				tints.add(0xFFFFFFFF);
			}
			int w = icons.size() * 12 + Math.max(0, icons.size() - 1) * 4;
			return new ModuleBlock(HudModuleId.STATUS_ICONS, w, 12, true, (g, x, y, sw) -> {
				int cx = x;
				for (int i = 0; i < icons.size(); i++) {
					icons.get(i).draw(g, cx, y, 12, tints.get(i));
					cx += 16;
				}
			});
		}

		// Detailed rows mode
		List<DetailLine> lines = new ArrayList<>();
		if (showMoon) {
			lines.add(new DetailLine(
				WeatherIcon.forMoonPhase(snapshot.moonPhase()),
				Component.translatable(snapshot.moonPhase().translationKey()).getString(),
				SlateTheme.TEXT_SECONDARY,
				0xFFFFFFFF
			));
		}
		if (showPhantom) {
			PhantomStatus pStatus = WeatherCalculator.phantomStatus(snapshot.timeSinceRestTicks());
			lines.add(new DetailLine(
				WeatherIcon.forPhantomStatus(pStatus),
				phantomLabel(snapshot.timeSinceRestTicks(), pStatus),
				phantomColor(pStatus),
				0xFFFFFFFF
			));
		}
		if (showSleep) {
			String sleepLabel = snapshot.canSleepNow()
				? Component.translatable("weather_included.hud.sleep_ready").getString()
				: Component.translatable("weather_included.hud.daytime_short").getString();
			lines.add(new DetailLine(
				WeatherIcon.BED_SLEEP,
				sleepLabel,
				snapshot.canSleepNow() ? SlateTheme.SUCCESS : SlateTheme.TEXT_MUTED,
				snapshot.canSleepNow() ? 0xFFFFFFFF : 0x4DFFFFFF
			));
		}
		int maxW = 0;
		for (DetailLine line : lines) {
			maxW = Math.max(maxW, 16 + font.width(line.text()));
		}
		int totalH = lines.size() * 13 - 1;
		return new ModuleBlock(HudModuleId.STATUS_ICONS, maxW, totalH, false, (g, x, y, sw) -> {
			int cy = y;
			for (DetailLine line : lines) {
				line.icon().draw(g, x, cy, 12, line.tint());
				SlateTheme.drawText(g, font, line.text(), x + 16, cy + 2, line.textColor());
				cy += 13;
			}
		});
	}

	private static ModuleBlock buildClockBlock(Font font, WeatherSnapshot snapshot, ModConfig config) {
		if (!config.showTime) {
			return null;
		}
		String clock = WeatherCalculator.formatClock(snapshot.dayTimeTicks(), config.use24HourClock);
		int w = 12 + 3 + font.width(clock);
		return new ModuleBlock(HudModuleId.CLOCK, w, 12, false, (g, x, y, sw) -> {
			WeatherIcon.CLOCK.draw(g, x, y, 12);
			SlateTheme.drawText(g, font, clock, x + 15, y + 2, SlateTheme.TEXT_PRIMARY);
		});
	}

	private static ModuleBlock buildBiomeBlock(Font font, WeatherSnapshot snapshot, ModConfig config) {
		if (config.biomeStyle == HudBiomeStyle.HIDDEN || !config.showBiome) {
			return null;
		}
		if (config.biomeStyle == HudBiomeStyle.ICON_ONLY) {
			return new ModuleBlock(HudModuleId.BIOME, 12, 12, false, (g, x, y, sw) ->
				BiomeIcon.draw(g, snapshot.biomeIcon(), x, y, 12)
			);
		}
		String biome = snapshot.biomeName();
		boolean hasName = biome != null && !biome.isBlank();
		if (config.biomeStyle == HudBiomeStyle.NAME_ONLY) {
			if (!hasName) {
				return null;
			}
			int w = font.width(biome);
			return new ModuleBlock(HudModuleId.BIOME, w, 10, false, (g, x, y, sw) ->
				SlateTheme.drawText(g, font, biome, x, y + 1, SlateTheme.TEXT_SECONDARY)
			);
		}
		if (!hasName) {
			return new ModuleBlock(HudModuleId.BIOME, 12, 12, false, (g, x, y, sw) ->
				BiomeIcon.draw(g, snapshot.biomeIcon(), x, y, 12)
			);
		}
		int w = 12 + 4 + font.width(biome);
		return new ModuleBlock(HudModuleId.BIOME, w, 12, false, (g, x, y, sw) -> {
			BiomeIcon.draw(g, snapshot.biomeIcon(), x, y, 12);
			SlateTheme.drawText(g, font, biome, x + 16, y + 2, SlateTheme.TEXT_SECONDARY);
		});
	}

	private static int transitionColor(WeatherCondition next) {
		return switch (next) {
			case THUNDER_RAIN, THUNDER_SNOW, DRY_THUNDER -> SlateTheme.WARNING;
			case RAIN, SNOW, DRY_RAIN -> SlateTheme.ACCENT_CYAN;
			default -> SlateTheme.SUCCESS;
		};
	}

	public static String phantomLabel(int timeSinceRestTicks, PhantomStatus status) {
		return switch (status) {
			case UNKNOWN -> Component.translatable("weather_included.hud.phantom_unknown").getString();
			case SAFE -> Component.translatable(
				"weather_included.hud.phantom_safe",
				WeatherCalculator.formatDurationShort(WeatherCalculator.ticksUntilPhantoms(timeSinceRestTicks))
			).getString();
			case WARNING -> Component.translatable(
				"weather_included.hud.phantom_warning",
				WeatherCalculator.formatDurationShort(WeatherCalculator.ticksUntilPhantoms(timeSinceRestTicks))
			).getString();
			case DANGER -> Component.translatable("weather_included.hud.phantom_danger").getString();
		};
	}

	public static int phantomColor(PhantomStatus status) {
		return switch (status) {
			case DANGER -> SlateTheme.DANGER;
			case WARNING -> SlateTheme.WARNING;
			case SAFE -> SlateTheme.SUCCESS;
			case UNKNOWN -> SlateTheme.TEXT_MUTED;
		};
	}

	private record DetailLine(WeatherIcon icon, String text, int textColor, int tint) {
	}
}
