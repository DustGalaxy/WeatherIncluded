package com.weatherincluded.client.compat;

import com.mojang.blaze3d.platform.InputConstants;
import com.weatherincluded.core.DimensionKind;
import com.weatherincluded.core.PrecipitationKind;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.attribute.EnvironmentAttributes;
//? } else if >=1.21.11 {
/*import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.attribute.EnvironmentAttributes;*/
//? } else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;*/
//? }

/**
 * Isolates all cross-version Minecraft & Fabric API differences across 1.21.1, 1.21.11, and 26.3.
 */
public final class McCompat {
	private McCompat() {
	}

	//? if >=1.21.11 {
	public static Identifier id(String namespace, String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}
	//? } else {
	/*public static ResourceLocation id(String namespace, String path) {
		return ResourceLocation.fromNamespaceAndPath(namespace, path);
	}*/
	//? }

	public static boolean isDebugOverlayVisible(Minecraft mc) {
		//? if >=1.21.11 {
		return mc.debugEntries.isOverlayVisible();
		//? } else {
		/*return mc.getDebugOverlay().showDebugScreen();*/
		//? }
	}

	public static boolean isGuiHidden(Minecraft mc) {
		//? if >=26.1 {
		return mc.gui.hud.isHidden();
		//? } else {
		/*return mc.options.hideGui;*/
		//? }
	}

	public static void setScreen(Minecraft mc, Screen screen) {
		//? if >=26.1 {
		mc.setScreenAndShow(screen);
		//? } else {
		/*mc.setScreen(screen);*/
		//? }
	}

	public static Screen currentScreen(Minecraft mc) {
		//? if >=26.1 {
		return mc.gui.screen();
		//? } else {
		/*return mc.screen;*/
		//? }
	}

	public static int dayTimeTicks(ClientLevel level) {
		//? if >=26.1 {
		return (int) Math.floorMod(level.getDefaultClockTime(), 24000L);
		//? } else {
		/*return (int) Math.floorMod(level.getDayTime(), 24000L);*/
		//? }
	}

	public static long totalWorldDayTicks(ClientLevel level) {
		//? if >=26.1 {
		return Math.max(0L, level.getDefaultClockTime());
		//? } else {
		/*return Math.max(0L, level.getDayTime());*/
		//? }
	}

	public static int moonPhaseIndex(ClientLevel level) {
		//? if >=1.21.11 {
		return level.environmentAttributes().getDimensionValue(EnvironmentAttributes.MOON_PHASE).index();
		//? } else {
		/*return level.getMoonPhase();*/
		//? }
	}

	public static DimensionKind dimensionKind(ClientLevel level) {
		ResourceKey<Level> key = level.dimension();
		if (Level.OVERWORLD.equals(key)) {
			return DimensionKind.OVERWORLD;
		}
		if (Level.NETHER.equals(key)) {
			return DimensionKind.NETHER;
		}
		if (Level.END.equals(key)) {
			return DimensionKind.END;
		}
		return DimensionKind.OTHER;
	}

	public static PrecipitationKind localPrecipitation(ClientLevel level, BlockPos pos) {
		Holder<Biome> biomeHolder = level.getBiome(pos);
		Biome biome = biomeHolder.value();
		//? if >=1.21.3 {
		Biome.Precipitation precip = biome.getPrecipitationAt(pos, level.getSeaLevel());
		//? } else {
		/*Biome.Precipitation precip = biome.getPrecipitationAt(pos);*/
		//? }
		return switch (precip) {
			case RAIN -> PrecipitationKind.RAIN;
			case SNOW -> PrecipitationKind.SNOW;
			case NONE -> PrecipitationKind.NONE;
		};
	}

	public static String biomeDisplayName(ClientLevel level, BlockPos pos) {
		Holder<Biome> biomeHolder = level.getBiome(pos);
		return biomeHolder.unwrapKey()
			.map(key -> {
				//? if >=1.21.11 {
				Identifier loc = key.identifier();
				//? } else {
				/*ResourceLocation loc = key.location();*/
				//? }
				return Component.translatable("biome." + loc.getNamespace() + "." + loc.getPath()).getString();
			})
			.orElse("Unknown");
	}

	public static String biomeKeyPath(ClientLevel level, BlockPos pos) {
		Holder<Biome> biomeHolder = level.getBiome(pos);
		return biomeHolder.unwrapKey()
			.map(key -> {
				//? if >=1.21.11 {
				return key.identifier().toString();
				//? } else {
				/*return key.location().toString();*/
				//? }
			})
			.orElse("");
	}

	public static KeyMapping registerOpenConfigKey() {
		//? if >=26.1 {
		KeyMapping.Category category = KeyMapping.Category.register(id("weather_included", "general"));
		return KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.weather_included.open_config",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_H,
			category
		));
		//? } else if >=1.21.9 {
		/*KeyMapping.Category category = KeyMapping.Category.register(id("weather_included", "general"));
		return KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.weather_included.open_config",
			InputConstants.Type.KEYSYM,
			InputConstants.KEY_H,
			category
		));*/
		//? } else {
		/*return KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.weather_included.open_config",
			InputConstants.Type.KEYSYM,
			InputConstants.KEY_H,
			"key.category.weather_included.general"
		));*/
		//? }
	}

	public static void registerWeatherHudCommand(Consumer<Minecraft> onOpen) {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
			//? if >=26.1 {
			dispatcher.register(ClientCommands.literal("weatherhud")
				.executes(context -> {
					Minecraft mc = context.getSource().getClient();
					mc.execute(() -> onOpen.accept(mc));
					return 1;
				}))
			//? } else {
			/*dispatcher.register(ClientCommandManager.literal("weatherhud")
				.executes(context -> {
					Minecraft mc = context.getSource().getClient();
					mc.execute(() -> onOpen.accept(mc));
					return 1;
				}))*/
			//? }
		);
	}

	public static void registerHudRenderer(Consumer<GuiDraw> renderer) {
		//? if >=1.21.6 {
		HudElementRegistry.addLast(id("weather_included", "weather_hud"), (graphics, deltaTracker) -> {
			renderer.accept(new GuiDraw(graphics));
		});
		//? } else {
		/*HudRenderCallback.EVENT.register((graphics, deltaTracker) -> {
			renderer.accept(new GuiDraw(graphics));
		});*/
		//? }
	}

	public static void registerClientTick(Consumer<Minecraft> onTick) {
		ClientTickEvents.END_CLIENT_TICK.register(onTick::accept);
	}

	/**
	 * Lightweight cross-version GUI drawing adapter over {@code GuiGraphicsExtractor} / {@code GuiGraphics}.
	 */
	public static final class GuiDraw {
		//? if >=26.1 {
		private final GuiGraphicsExtractor raw;

		public GuiDraw(GuiGraphicsExtractor raw) {
			this.raw = raw;
		}
		//? } else {
		/*private final GuiGraphics raw;

		public GuiDraw(GuiGraphics raw) {
			this.raw = raw;
		}*/
		//? }

		public void fill(int x0, int y0, int x1, int y1, int argb) {
			this.raw.fill(x0, y0, x1, y1, argb);
		}

		public void fillGradient(int x0, int y0, int x1, int y1, int colorTop, int colorBottom) {
			this.raw.fillGradient(x0, y0, x1, y1, colorTop, colorBottom);
		}

		public void outline(int x, int y, int width, int height, int argb) {
			//? if >=26.1 {
			this.raw.outline(x, y, width, height, argb);
			//? } else {
			/*this.raw.renderOutline(x, y, width, height, argb);*/
			//? }
		}

		public void text(Font font, String text, int x, int y, int argb, boolean shadow) {
			//? if >=26.1 {
			this.raw.text(font, text, x, y, argb, shadow);
			//? } else {
			/*this.raw.drawString(font, text, x, y, argb, shadow);*/
			//? }
		}

		public void text(Font font, Component text, int x, int y, int argb, boolean shadow) {
			//? if >=26.1 {
			this.raw.text(font, text, x, y, argb, shadow);
			//? } else {
			/*this.raw.drawString(font, text, x, y, argb, shadow);*/
			//? }
		}

		public void enableScissor(int x0, int y0, int x1, int y1) {
			this.raw.enableScissor(x0, y0, x1, y1);
		}

		public void disableScissor() {
			this.raw.disableScissor();
		}

		public void pushScale(float translateX, float translateY, float scale) {
			//? if >=1.21.6 {
			this.raw.pose().pushMatrix();
			this.raw.pose().translate(translateX, translateY);
			this.raw.pose().scale(scale, scale);
			//? } else {
			/*this.raw.pose().pushPose();
			this.raw.pose().translate(translateX, translateY, 0.0F);
			this.raw.pose().scale(scale, scale, 1.0F);*/
			//? }
		}

		public void popScale() {
			//? if >=1.21.6 {
			this.raw.pose().popMatrix();
			//? } else {
			/*this.raw.pose().popPose();*/
			//? }
		}

		//? if >=1.21.11 {
		public void blitTinted(Identifier atlas, int x, int y, float u, float v, int w, int h, int texW, int texH, int argb) {
			this.raw.blit(RenderPipelines.GUI_TEXTURED, atlas, x, y, u, v, w, h, w, h, texW, texH, argb);
		}

		public void blitTintedScaled(
			Identifier atlas,
			int x,
			int y,
			int drawW,
			int drawH,
			float u,
			float v,
			int regionW,
			int regionH,
			int texW,
			int texH,
			int argb
		) {
			this.raw.blit(RenderPipelines.GUI_TEXTURED, atlas, x, y, u, v, drawW, drawH, regionW, regionH, texW, texH, argb);
		}
		//? } else {
		/*public void blitTinted(ResourceLocation atlas, int x, int y, float u, float v, int w, int h, int texW, int texH, int argb) {
			blitTintedScaled(atlas, x, y, w, h, u, v, w, h, texW, texH, argb);
		}

		public void blitTintedScaled(
			ResourceLocation atlas,
			int x,
			int y,
			int drawW,
			int drawH,
			float u,
			float v,
			int regionW,
			int regionH,
			int texW,
			int texH,
			int argb
		) {
			float a = ((argb >>> 24) & 0xFF) / 255.0F;
			float r = ((argb >>> 16) & 0xFF) / 255.0F;
			float g = ((argb >>> 8) & 0xFF) / 255.0F;
			float b = (argb & 0xFF) / 255.0F;
			RenderSystem.enableBlend();
			RenderSystem.setShaderColor(r, g, b, a);
			this.raw.blit(atlas, x, y, drawW, drawH, u, v, regionW, regionH, texW, texH);
			RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		}*/
		//? }
	}
}
