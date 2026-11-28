package com.weatherincluded.client.ui;

import com.mojang.blaze3d.platform.InputConstants;
import com.weatherincluded.client.WeatherIncludedClientMod;
import com.weatherincluded.client.compat.McCompat.GuiDraw;
import com.weatherincluded.client.hud.WeatherHudRenderer;
import com.weatherincluded.client.ui.slate.SlateButton;
import com.weatherincluded.client.ui.slate.SlateDropdown;
import com.weatherincluded.client.ui.slate.SlateIcon;
import com.weatherincluded.client.ui.slate.SlateSlider;
import com.weatherincluded.client.ui.slate.SlateTheme;
import com.weatherincluded.config.ModConfig;
import com.weatherincluded.config.UiTheme;
import com.weatherincluded.core.HudAnchor;
import com.weatherincluded.core.HudLayoutCalculator.Position;
import com.weatherincluded.core.HudModuleId;
import com.weatherincluded.core.WeatherSnapshot;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//? } else if >=1.21.9 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;*/
//? } else {
/*import net.minecraft.client.gui.GuiGraphics;*/
//? }

/**
 * Interactive Draft C Atmospheric Split Weather App screen paired with a live drag-and-drop
 * modular HUD Builder. Supports 1.21.1, 1.21.11, and 26.3.
 */
public final class WeatherConfigScreen extends Screen {
	public enum ScreenMode {
		WEATHER_APP,
		HUD_BUILDER
	}

	public enum BuilderTab {
		PRESETS,
		MODULES,
		BADGES
	}

	private final Screen parent;
	private ScreenMode screenMode;
	private BuilderTab builderTab = BuilderTab.PRESETS;
	private SlateDropdown<UiTheme> themeDropdown;

	private int panelLeft;
	private int panelTop;
	private int panelWidth;
	private int panelHeight;

	private boolean draggingHud = false;
	private double dragGrabOffsetX = 0.0;
	private double dragGrabOffsetY = 0.0;

	public WeatherConfigScreen(Screen parent) {
		this(parent, ScreenMode.WEATHER_APP);
	}

	public WeatherConfigScreen(Screen parent, ScreenMode initialMode) {
		super(Component.translatable("weather_included.screen.title"));
		this.parent = parent;
		this.screenMode = initialMode == null ? ScreenMode.WEATHER_APP : initialMode;
	}

	public void switchMode(ScreenMode mode) {
		this.screenMode = mode == null ? ScreenMode.WEATHER_APP : mode;
		this.draggingHud = false;
		recomputeBounds();
		buildConfigWidgets();
	}

	public void switchBuilderTab(BuilderTab tab) {
		this.screenMode = ScreenMode.HUD_BUILDER;
		this.builderTab = tab == null ? BuilderTab.PRESETS : tab;
		recomputeBounds();
		buildConfigWidgets();
	}

	@Override
	protected void init() {
		recomputeBounds();
		buildConfigWidgets();
	}

	private void recomputeBounds() {
		if (this.screenMode == ScreenMode.WEATHER_APP) {
			this.panelWidth = Math.min(412, Math.max(304, this.width - 14));
			this.panelHeight = Math.min(220, Math.max(196, this.height - 16));
			this.panelLeft = (this.width - this.panelWidth) / 2;
			this.panelTop = Math.max(8, (this.height - this.panelHeight) / 2);
		} else {
			this.panelWidth = Math.min(372, Math.max(296, this.width - 16));
			this.panelHeight = Math.min(184, Math.max(154, this.height - 48));
			this.panelLeft = (this.width - this.panelWidth) / 2;
			this.panelTop = Math.max(38, this.height - this.panelHeight - 6);
		}
	}

	private void buildConfigWidgets() {
		clearWidgets();
		ModConfig cfg = WeatherIncludedClientMod.config();
		int pad = 8;

		int weatherBtnW = 68;
		int editorBtnW = 90;
		addRenderableWidget(new SlateButton(
			this.panelLeft + pad,
			this.panelTop + 6,
			weatherBtnW,
			16,
			Component.translatable("weather_included.mode_tab.weather"),
			b -> switchMode(ScreenMode.WEATHER_APP)
		).withUiIcon(SlateIcon.STEP_PROCESS).withSelected(this.screenMode == ScreenMode.WEATHER_APP));

		addRenderableWidget(new SlateButton(
			this.panelLeft + pad + weatherBtnW + 4,
			this.panelTop + 6,
			editorBtnW,
			16,
			Component.translatable("weather_included.mode_tab.hud_editor"),
			b -> switchMode(ScreenMode.HUD_BUILDER)
		).withUiIcon(SlateIcon.STEP_FRAMING).withSelected(this.screenMode == ScreenMode.HUD_BUILDER));

		int closeX = this.panelLeft + this.panelWidth - pad - 18;
		int themeW = Math.min(136, Math.max(96, closeX - (this.panelLeft + pad + weatherBtnW + 4 + editorBtnW + 8)));
		int themeX = closeX - 4 - themeW;

		this.themeDropdown = new SlateDropdown<>(
			themeX,
			this.panelTop + 6,
			themeW,
			16,
			Arrays.asList(UiTheme.values()),
			cfg.uiTheme,
			theme -> Component.translatable("weather_included.theme.button", Component.translatable(theme.translationKey())),
			theme -> Component.translatable(theme.translationKey()),
			WeatherIncludedClientMod::applyAndSaveTheme,
			() -> this.themeDropdown.setOpen(!this.themeDropdown.isOpen())
		).withLeadingIcon(SlateIcon.PALETTE_THEME)
			.withOptionLeadingRenderer((g, theme, sx, sy, size) -> SlateTheme.drawThemeSwatch(g, sx, sy, size, theme))
			.withTooltip(Component.translatable("weather_included.theme.tooltip"));
		addRenderableWidget(this.themeDropdown);

		addRenderableWidget(new SlateButton(
			closeX,
			this.panelTop + 6,
			18,
			16,
			Component.empty(),
			b -> onClose()
		).withUiIcon(SlateIcon.CLOSE).withTooltip(Component.translatable("weather_included.screen.close")));

		if (this.screenMode == ScreenMode.WEATHER_APP) {
			return;
		}

		// HUD Builder sub-tabs
		int tabY = this.panelTop + 26;
		int tabW = (this.panelWidth - pad * 2 - 8) / 3;
		addRenderableWidget(new SlateButton(
			this.panelLeft + pad,
			tabY,
			tabW,
			16,
			Component.translatable("weather_included.builder.tab.presets"),
			b -> {
				this.builderTab = BuilderTab.PRESETS;
				buildConfigWidgets();
			}
		).withSelected(this.builderTab == BuilderTab.PRESETS));

		addRenderableWidget(new SlateButton(
			this.panelLeft + pad + tabW + 4,
			tabY,
			tabW,
			16,
			Component.translatable("weather_included.builder.tab.modules"),
			b -> {
				this.builderTab = BuilderTab.MODULES;
				buildConfigWidgets();
			}
		).withSelected(this.builderTab == BuilderTab.MODULES));

		addRenderableWidget(new SlateButton(
			this.panelLeft + pad + (tabW + 4) * 2,
			tabY,
			tabW,
			16,
			Component.translatable("weather_included.builder.tab.badges"),
			b -> {
				this.builderTab = BuilderTab.BADGES;
				buildConfigWidgets();
			}
		).withSelected(this.builderTab == BuilderTab.BADGES));

		int colGap = 6;
		int colW = (this.panelWidth - pad * 2 - colGap) / 2;
		int leftX = this.panelLeft + pad;
		int rightX = leftX + colW + colGap;
		int y0 = this.panelTop + 46;
		int rowStep = 21;

		if (this.builderTab == BuilderTab.PRESETS) {
			addRenderableWidget(new SlateButton(
				leftX,
				y0,
				colW,
				18,
				toggleText("weather_included.option.hud_enabled", cfg.hudEnabled),
				b -> {
					cfg.hudEnabled = !cfg.hudEnabled;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.hudEnabled));

			addRenderableWidget(new SlateButton(
				rightX,
				y0,
				colW,
				18,
				Component.translatable("weather_included.option.display_mode", Component.translatable(cfg.displayMode.translationKey())),
				b -> {
					cfg.applyPreset(cfg.displayMode.nextPreset());
					saveConfig();
					buildConfigWidgets();
				}
			));

			addRenderableWidget(new SlateButton(
				leftX,
				y0 + rowStep,
				colW,
				18,
				Component.translatable("weather_included.option.layout_flow", Component.translatable(cfg.layoutFlow.translationKey())),
				b -> {
					cfg.layoutFlow = cfg.layoutFlow.next();
					cfg.displayMode = com.weatherincluded.core.HudDisplayMode.CUSTOM;
					saveConfig();
					buildConfigWidgets();
				}
			));

			addRenderableWidget(new SlateButton(
				rightX,
				y0 + rowStep,
				colW,
				18,
				toggleText("weather_included.option.frameless", cfg.frameless),
				b -> {
					cfg.frameless = !cfg.frameless;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.frameless));

			addRenderableWidget(new SlateButton(
				leftX,
				y0 + rowStep * 2,
				colW,
				18,
				Component.translatable("weather_included.option.anchor", Component.translatable(cfg.anchor.translationKey())),
				b -> {
					cfg.anchor = cfg.anchor.next();
					saveConfig();
					buildConfigWidgets();
				}
			));

			addRenderableWidget(new SlateButton(
				rightX,
				y0 + rowStep * 2,
				colW,
				18,
				toggleText("weather_included.option.time", cfg.showTime),
				b -> {
					cfg.showTime = !cfg.showTime;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.showTime));

			addRenderableWidget(new SlateSlider(
				leftX,
				y0 + rowStep * 3,
				colW,
				20,
				Component.translatable("weather_included.option.opacity"),
				0.0,
				1.0,
				0.05,
				cfg.backgroundOpacity,
				v -> Component.literal(Math.round(v * 100.0) + "%"),
				v -> {
					cfg.backgroundOpacity = (float) v;
					saveConfig();
				}
			));

			addRenderableWidget(new SlateSlider(
				rightX,
				y0 + rowStep * 3,
				colW,
				20,
				Component.translatable("weather_included.option.scale"),
				0.5,
				2.0,
				0.05,
				cfg.hudScale,
				v -> Component.literal(String.format("%.1fx", v)),
				v -> {
					cfg.hudScale = (float) v;
					saveConfig();
				}
			));
		} else if (this.builderTab == BuilderTab.MODULES) {
			cfg.sanitize();
			List<HudModuleId> order = cfg.moduleOrder;
			int orderBtnW = 19;
			int styleBtnW = Math.max(80, this.panelWidth - pad * 2 - orderBtnW * 2 - 6);
			int rowH = 17;
			int modStep = 19;

			for (int i = 0; i < order.size(); i++) {
				HudModuleId moduleId = order.get(i);
				int ry = y0 + i * modStep;
				addRenderableWidget(new SlateButton(
					leftX,
					ry,
					styleBtnW,
					rowH,
					moduleButtonLabel(cfg, moduleId),
					b -> {
						cycleModuleStyle(cfg, moduleId);
						saveConfig();
						buildConfigWidgets();
					}
				).withSelected(isModuleActive(cfg, moduleId)));

				SlateButton upBtn = new SlateButton(
					leftX + styleBtnW + 3,
					ry,
					orderBtnW,
					rowH,
					Component.empty(),
					b -> {
						if (cfg.moveModule(moduleId, -1)) {
							saveConfig();
							buildConfigWidgets();
						}
					}
				).withUiIcon(SlateIcon.CHEVRON_UP);
				upBtn.active = i > 0;
				addRenderableWidget(upBtn);

				SlateButton downBtn = new SlateButton(
					leftX + styleBtnW + 3 + orderBtnW + 3,
					ry,
					orderBtnW,
					rowH,
					Component.empty(),
					b -> {
						if (cfg.moveModule(moduleId, 1)) {
							saveConfig();
							buildConfigWidgets();
						}
					}
				).withUiIcon(SlateIcon.CHEVRON_DOWN);
				downBtn.active = i < order.size() - 1;
				addRenderableWidget(downBtn);
			}
		} else {
			int badgeH = 17;
			int badgeStep = 19;
			addRenderableWidget(new SlateButton(
				leftX,
				y0,
				colW,
				badgeH,
				Component.translatable("weather_included.option.day_style", Component.translatable(cfg.dayStyle.translationKey())),
				b -> {
					cfg.dayStyle = cfg.dayStyle.next();
					cfg.displayMode = com.weatherincluded.core.HudDisplayMode.CUSTOM;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.dayStyle != com.weatherincluded.core.HudDayStyle.HIDDEN));

			addRenderableWidget(new SlateButton(
				rightX,
				y0,
				colW,
				badgeH,
				Component.translatable("weather_included.option.sleep_style", Component.translatable(cfg.sleepStyle.translationKey())),
				b -> {
					cfg.sleepStyle = cfg.sleepStyle.next();
					cfg.showSleepIndicator = cfg.sleepStyle != com.weatherincluded.core.HudSleepStyle.HIDDEN;
					cfg.displayMode = com.weatherincluded.core.HudDisplayMode.CUSTOM;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.sleepStyle != com.weatherincluded.core.HudSleepStyle.HIDDEN));

			addRenderableWidget(new SlateButton(
				leftX,
				y0 + badgeStep,
				colW,
				badgeH,
				Component.translatable("weather_included.option.phantom_style", Component.translatable(cfg.phantomStyle.translationKey())),
				b -> {
					cfg.phantomStyle = cfg.phantomStyle.next();
					cfg.showPhantomTimer = cfg.phantomStyle != com.weatherincluded.core.HudPhantomStyle.HIDDEN;
					cfg.displayMode = com.weatherincluded.core.HudDisplayMode.CUSTOM;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.phantomStyle != com.weatherincluded.core.HudPhantomStyle.HIDDEN));

			addRenderableWidget(new SlateButton(
				rightX,
				y0 + badgeStep,
				colW,
				badgeH,
				Component.translatable("weather_included.option.moon_style", Component.translatable(cfg.moonStyle.translationKey())),
				b -> {
					cfg.moonStyle = cfg.moonStyle.next();
					cfg.showMoonPhase = cfg.moonStyle != com.weatherincluded.core.HudMoonStyle.HIDDEN;
					cfg.displayMode = com.weatherincluded.core.HudDisplayMode.CUSTOM;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.moonStyle != com.weatherincluded.core.HudMoonStyle.HIDDEN));

			addRenderableWidget(new SlateButton(
				leftX,
				y0 + badgeStep * 2,
				colW,
				badgeH,
				Component.translatable("weather_included.option.biome_style", Component.translatable(cfg.biomeStyle.translationKey())),
				b -> {
					cfg.biomeStyle = cfg.biomeStyle.next();
					cfg.showBiome = cfg.biomeStyle != com.weatherincluded.core.HudBiomeStyle.HIDDEN;
					cfg.displayMode = com.weatherincluded.core.HudDisplayMode.CUSTOM;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.biomeStyle != com.weatherincluded.core.HudBiomeStyle.HIDDEN));

			addRenderableWidget(new SlateButton(
				rightX,
				y0 + badgeStep * 2,
				colW,
				badgeH,
				toggleText("weather_included.option.time", cfg.showTime),
				b -> {
					cfg.showTime = !cfg.showTime;
					cfg.displayMode = com.weatherincluded.core.HudDisplayMode.CUSTOM;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.showTime));

			addRenderableWidget(new SlateButton(
				leftX,
				y0 + badgeStep * 3,
				colW,
				badgeH,
				Component.translatable(
					"weather_included.option.clock_24h",
					Component.translatable(cfg.use24HourClock ? "weather_included.option.clock_24h.24" : "weather_included.option.clock_24h.12")
				),
				b -> {
					cfg.use24HourClock = !cfg.use24HourClock;
					saveConfig();
					buildConfigWidgets();
				}
			));

			addRenderableWidget(new SlateButton(
				rightX,
				y0 + badgeStep * 3,
				colW,
				badgeH,
				toggleText("weather_included.option.forecast", cfg.showForecast),
				b -> {
					cfg.showForecast = !cfg.showForecast;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.showForecast));

			addRenderableWidget(new SlateButton(
				leftX,
				y0 + badgeStep * 4,
				colW,
				badgeH,
				toggleText("weather_included.option.hide_f3", cfg.hideInDebugScreen),
				b -> {
					cfg.hideInDebugScreen = !cfg.hideInDebugScreen;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.hideInDebugScreen));

			addRenderableWidget(new SlateButton(
				rightX,
				y0 + badgeStep * 4,
				colW,
				badgeH,
				toggleText("weather_included.option.hide_other_dims", cfg.hideInOtherDimensions),
				b -> {
					cfg.hideInOtherDimensions = !cfg.hideInOtherDimensions;
					saveConfig();
					buildConfigWidgets();
				}
			).withSelected(cfg.hideInOtherDimensions));
		}

		// Footer: Reset + Forecast Status + Done
		int footerY = this.panelTop + this.panelHeight - 24;
		addRenderableWidget(new SlateButton(
			leftX,
			footerY,
			74,
			18,
			Component.translatable("weather_included.screen.reset"),
			b -> {
				cfg.resetToDefaults();
				SlateTheme.apply(cfg.uiTheme);
				saveConfig();
				buildConfigWidgets();
			}
		).withUiIcon(SlateIcon.RESET));

		addRenderableWidget(new SlateButton(
			this.panelLeft + this.panelWidth - pad - 76,
			footerY,
			76,
			18,
			Component.translatable("weather_included.screen.done"),
			b -> onClose()
		).withAccent(true));
	}

	private static Component moduleButtonLabel(ModConfig cfg, HudModuleId id) {
		Component name = Component.translatable(id.translationKey());
		Component detail = switch (id) {
			case WEATHER -> Component.translatable(cfg.weatherStyle.translationKey());
			case DAY -> Component.translatable(cfg.dayStyle.translationKey());
			case STATUS_ICONS -> {
				boolean any = cfg.moonStyle != com.weatherincluded.core.HudMoonStyle.HIDDEN
					|| cfg.sleepStyle != com.weatherincluded.core.HudSleepStyle.HIDDEN
					|| cfg.phantomStyle != com.weatherincluded.core.HudPhantomStyle.HIDDEN;
				if (!any) {
					yield Component.translatable("weather_included.option.off");
				}
				boolean detailed = cfg.moonStyle == com.weatherincluded.core.HudMoonStyle.ICON_AND_NAME
					|| cfg.phantomStyle == com.weatherincluded.core.HudPhantomStyle.ICON_AND_TIMER;
				yield Component.translatable(detailed ? "weather_included.status_mode.detailed" : "weather_included.status_mode.compact");
			}
			case CLOCK -> Component.translatable(cfg.showTime ? "weather_included.option.on" : "weather_included.option.off");
			case BIOME -> Component.translatable(cfg.biomeStyle.translationKey());
		};
		return Component.translatable("weather_included.module.row", name, detail);
	}

	private static boolean isModuleActive(ModConfig cfg, HudModuleId id) {
		return switch (id) {
			case WEATHER -> cfg.weatherStyle != com.weatherincluded.core.HudWeatherStyle.HIDDEN;
			case DAY -> cfg.dayStyle != com.weatherincluded.core.HudDayStyle.HIDDEN;
			case STATUS_ICONS -> cfg.moonStyle != com.weatherincluded.core.HudMoonStyle.HIDDEN
				|| cfg.sleepStyle != com.weatherincluded.core.HudSleepStyle.HIDDEN
				|| cfg.phantomStyle != com.weatherincluded.core.HudPhantomStyle.HIDDEN;
			case CLOCK -> cfg.showTime;
			case BIOME -> cfg.biomeStyle != com.weatherincluded.core.HudBiomeStyle.HIDDEN;
		};
	}

	private static void cycleModuleStyle(ModConfig cfg, HudModuleId id) {
		switch (id) {
			case WEATHER -> cfg.weatherStyle = cfg.weatherStyle.next();
			case DAY -> cfg.dayStyle = cfg.dayStyle.next();
			case STATUS_ICONS -> {
				boolean compact = cfg.moonStyle == com.weatherincluded.core.HudMoonStyle.ICON
					&& cfg.phantomStyle == com.weatherincluded.core.HudPhantomStyle.EYES_ICON;
				boolean off = cfg.moonStyle == com.weatherincluded.core.HudMoonStyle.HIDDEN
					&& cfg.sleepStyle == com.weatherincluded.core.HudSleepStyle.HIDDEN
					&& cfg.phantomStyle == com.weatherincluded.core.HudPhantomStyle.HIDDEN;
				if (off) {
					cfg.moonStyle = com.weatherincluded.core.HudMoonStyle.ICON;
					cfg.sleepStyle = com.weatherincluded.core.HudSleepStyle.DIMMED_OR_LIT;
					cfg.phantomStyle = com.weatherincluded.core.HudPhantomStyle.EYES_ICON;
				} else if (compact) {
					cfg.moonStyle = com.weatherincluded.core.HudMoonStyle.ICON_AND_NAME;
					cfg.sleepStyle = com.weatherincluded.core.HudSleepStyle.ONLY_WHEN_READY;
					cfg.phantomStyle = com.weatherincluded.core.HudPhantomStyle.ICON_AND_TIMER;
				} else {
					cfg.moonStyle = com.weatherincluded.core.HudMoonStyle.HIDDEN;
					cfg.sleepStyle = com.weatherincluded.core.HudSleepStyle.HIDDEN;
					cfg.phantomStyle = com.weatherincluded.core.HudPhantomStyle.HIDDEN;
				}
				cfg.showMoonPhase = cfg.moonStyle != com.weatherincluded.core.HudMoonStyle.HIDDEN;
				cfg.showSleepIndicator = cfg.sleepStyle != com.weatherincluded.core.HudSleepStyle.HIDDEN;
				cfg.showPhantomTimer = cfg.phantomStyle != com.weatherincluded.core.HudPhantomStyle.HIDDEN;
			}
			case CLOCK -> cfg.showTime = !cfg.showTime;
			case BIOME -> {
				cfg.biomeStyle = cfg.biomeStyle.next();
				cfg.showBiome = cfg.biomeStyle != com.weatherincluded.core.HudBiomeStyle.HIDDEN;
			}
		}
		cfg.displayMode = com.weatherincluded.core.HudDisplayMode.CUSTOM;
	}

	private static Component toggleText(String key, boolean enabled) {
		return Component.translatable(key, Component.translatable(enabled ? "weather_included.option.on" : "weather_included.option.off"));
	}

	private static void saveConfig() {
		WeatherIncludedClientMod.configManager().save();
	}

	//? if >=26.1 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		renderScreenContent(new GuiDraw(graphics), mouseX, mouseY);
		super.extractRenderState(graphics, isDropdownOpen() ? -1 : mouseX, isDropdownOpen() ? -1 : mouseY, delta);
		renderDropdownOverlay(new GuiDraw(graphics), mouseX, mouseY);
	}
	//? } else {
	/*@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		renderScreenContent(new GuiDraw(graphics), mouseX, mouseY);
		super.render(graphics, isDropdownOpen() ? -1 : mouseX, isDropdownOpen() ? -1 : mouseY, delta);
		renderDropdownOverlay(new GuiDraw(graphics), mouseX, mouseY);
	}*/
	//? }

	private void renderScreenContent(GuiDraw graphics, int mouseX, int mouseY) {
		ModConfig cfg = WeatherIncludedClientMod.config();
		if (this.themeDropdown != null && this.themeDropdown.selected() != cfg.uiTheme) {
			this.themeDropdown.setSelected(cfg.uiTheme);
		}
		WeatherSnapshot snapshot = WeatherIncludedClientMod.tracker().snapshot();

		if (this.screenMode == ScreenMode.HUD_BUILDER) {
			Position hudPos = WeatherHudRenderer.computePosition(this.font, snapshot, cfg, this.width, this.height);
			boolean hudHovered = !isDropdownOpen() && hudPos.contains(mouseX, mouseY) && !isInsidePanel(mouseX, mouseY);
			WeatherHudRenderer.renderAt(graphics, this.font, snapshot, cfg, hudPos.x(), hudPos.y(), this.draggingHud || hudHovered);
		}

		SlateTheme.drawPanel(graphics, this.panelLeft, this.panelTop, this.panelWidth, this.panelHeight);

		if (this.screenMode == ScreenMode.WEATHER_APP) {
			WeatherDashboardView.render(
				graphics,
				this.font,
				snapshot,
				cfg,
				this.panelLeft,
				this.panelTop,
				this.panelWidth,
				this.panelHeight
			);
			return;
		}

		if (this.builderTab == BuilderTab.PRESETS) {
			SlateTheme.drawText(
				graphics,
				this.font,
				SlateTheme.ellipsize(this.font, Component.translatable("weather_included.screen.drag_hint"), this.panelWidth - 16),
				this.panelLeft + 8,
				this.panelTop + 134,
				SlateTheme.TEXT_MUTED
			);
		}

		String statusKey = snapshot.forecast().available()
			? "weather_included.forecast_status.active"
			: "weather_included.forecast_status.unavailable";
		SlateTheme.drawText(
			graphics,
			this.font,
			SlateTheme.ellipsize(this.font, Component.translatable(statusKey), Math.max(20, this.panelWidth - 170)),
			this.panelLeft + 86,
			this.panelTop + this.panelHeight - 19,
			SlateTheme.TEXT_MUTED
		);
	}

	private void renderDropdownOverlay(GuiDraw graphics, int mouseX, int mouseY) {
		if (isDropdownOpen()) {
			this.themeDropdown.renderMenuOverlay(graphics, mouseX, mouseY, this.height);
		}
	}

	private boolean isDropdownOpen() {
		return this.themeDropdown != null && this.themeDropdown.isOpen();
	}

	private boolean isInsidePanel(double mx, double my) {
		return mx >= this.panelLeft
			&& mx < this.panelLeft + this.panelWidth
			&& my >= this.panelTop
			&& my < this.panelTop + this.panelHeight;
	}

	//? if >=1.21.9 {
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (isDropdownOpen()) {
			return this.themeDropdown.handleOverlayClick(event.x(), event.y(), this.height);
		}
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		return this.screenMode == ScreenMode.HUD_BUILDER && tryStartHudDrag(event.x(), event.y(), event.button());
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (this.draggingHud && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			updateHudDrag(event.x(), event.y());
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (this.draggingHud && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			finishHudDrag();
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (isDropdownOpen() && event.isEscape()) {
			this.themeDropdown.close();
			return true;
		}
		return super.keyPressed(event);
	}
	//? } else {
	/*@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (isDropdownOpen()) {
			return this.themeDropdown.handleOverlayClick(mouseX, mouseY, this.height);
		}
		if (super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}
		return this.screenMode == ScreenMode.HUD_BUILDER && tryStartHudDrag(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
		if (this.draggingHud && button == InputConstants.MOUSE_BUTTON_LEFT) {
			updateHudDrag(mouseX, mouseY);
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, dx, dy);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (this.draggingHud && button == InputConstants.MOUSE_BUTTON_LEFT) {
			finishHudDrag();
			return true;
		}
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (isDropdownOpen() && keyCode == InputConstants.KEY_ESCAPE) {
			this.themeDropdown.close();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}*/
	//? }

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (isDropdownOpen()) {
			return this.themeDropdown.handleOverlayScroll(mouseX, mouseY, scrollY, this.height);
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	private boolean tryStartHudDrag(double mouseX, double mouseY, int button) {
		if (button != InputConstants.MOUSE_BUTTON_LEFT || isInsidePanel(mouseX, mouseY)) {
			return false;
		}
		ModConfig cfg = WeatherIncludedClientMod.config();
		WeatherSnapshot snapshot = WeatherIncludedClientMod.tracker().snapshot();
		Position pos = WeatherHudRenderer.computePosition(this.font, snapshot, cfg, this.width, this.height);
		if (!pos.contains(mouseX, mouseY)) {
			return false;
		}
		this.draggingHud = true;
		this.dragGrabOffsetX = mouseX - pos.x();
		this.dragGrabOffsetY = mouseY - pos.y();
		return true;
	}

	private void updateHudDrag(double mouseX, double mouseY) {
		ModConfig cfg = WeatherIncludedClientMod.config();
		WeatherSnapshot snapshot = WeatherIncludedClientMod.tracker().snapshot();
		WeatherHudRenderer.HudSize size = WeatherHudRenderer.measure(this.font, snapshot, cfg);
		int scaledW = Math.max(8, Math.round(size.baseWidth() * cfg.hudScale));
		int scaledH = Math.max(8, Math.round(size.baseHeight() * cfg.hudScale));
		cfg.anchor = HudAnchor.CUSTOM;
		cfg.offsetX = Math.max(0, Math.min(Math.max(0, this.width - scaledW), (int) Math.round(mouseX - this.dragGrabOffsetX)));
		cfg.offsetY = Math.max(0, Math.min(Math.max(0, this.height - scaledH), (int) Math.round(mouseY - this.dragGrabOffsetY)));
	}

	private void finishHudDrag() {
		this.draggingHud = false;
		saveConfig();
		buildConfigWidgets();
	}

	@Override
	public void onClose() {
		saveConfig();
		if (this.minecraft != null) {
			com.weatherincluded.client.compat.McCompat.setScreen(this.minecraft, this.parent);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
