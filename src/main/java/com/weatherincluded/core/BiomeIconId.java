package com.weatherincluded.core;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pixel-art atlas coordinates for all 65 vanilla Minecraft biomes plus intelligent
 * fallback resolution for custom/modded biomes by ID keywords, dimension, and precipitation.
 * Packed in {@code textures/gui/biome_icons.png} (128x144 atlas, 8x9 grid of 16x16 cells).
 */
public enum BiomeIconId {
	// Plains & Ice (0..4)
	PLAINS,
	SUNFLOWER_PLAINS,
	MEADOW,
	SNOWY_PLAINS,
	ICE_SPIKES,

	// Forests (5..11)
	FOREST,
	FLOWER_FOREST,
	BIRCH_FOREST,
	OLD_GROWTH_BIRCH_FOREST,
	DARK_FOREST,
	CHERRY_GROVE,
	PALE_GARDEN,

	// Taiga (12..15)
	TAIGA,
	SNOWY_TAIGA,
	OLD_GROWTH_PINE_TAIGA,
	OLD_GROWTH_SPRUCE_TAIGA,

	// Jungle & Swamp (16..20)
	JUNGLE,
	SPARSE_JUNGLE,
	BAMBOO_JUNGLE,
	SWAMP,
	MANGROVE_SWAMP,

	// Arid & Savanna (21..27)
	DESERT,
	SAVANNA,
	SAVANNA_PLATEAU,
	WINDSWEPT_SAVANNA,
	BADLANDS,
	WOODED_BADLANDS,
	ERODED_BADLANDS,

	// Mountains & Hills (28..35)
	WINDSWEPT_HILLS,
	WINDSWEPT_GRAVELLY_HILLS,
	WINDSWEPT_FOREST,
	GROVE,
	SNOWY_SLOPES,
	JAGGED_PEAKS,
	FROZEN_PEAKS,
	STONY_PEAKS,

	// Oceans & Shores (36..49)
	BEACH,
	SNOWY_BEACH,
	STONY_SHORE,
	RIVER,
	FROZEN_RIVER,
	OCEAN,
	DEEP_OCEAN,
	WARM_OCEAN,
	LUKEWARM_OCEAN,
	DEEP_LUKEWARM_OCEAN,
	COLD_OCEAN,
	DEEP_COLD_OCEAN,
	FROZEN_OCEAN,
	DEEP_FROZEN_OCEAN,

	// Mushroom & Caves (50..53)
	MUSHROOM_FIELDS,
	LUSH_CAVES,
	DRIPSTONE_CAVES,
	DEEP_DARK,

	// Nether (54..58)
	NETHER_WASTES,
	CRIMSON_FOREST,
	WARPED_FOREST,
	SOUL_SAND_VALLEY,
	BASALT_DELTAS,

	// The End & Void (59..64)
	THE_END,
	END_HIGHLANDS,
	END_MIDLANDS,
	SMALL_END_ISLANDS,
	END_BARRENS,
	THE_VOID;

	public static final int ATLAS_COLS = 8;
	public static final int ATLAS_ROWS = 9;
	public static final int ATLAS_WIDTH = 128;
	public static final int ATLAS_HEIGHT = 144;
	public static final int ICON_SIZE = 16;

	private static final Map<String, BiomeIconId> BY_PATH = buildPathLookup();

	private static final List<KeywordRule> KEYWORD_RULES = List.of(
		new KeywordRule("crimson", CRIMSON_FOREST),
		new KeywordRule("warped", WARPED_FOREST),
		new KeywordRule("soul", SOUL_SAND_VALLEY),
		new KeywordRule("basalt", BASALT_DELTAS),
		new KeywordRule("blackstone", BASALT_DELTAS),
		new KeywordRule("nether", NETHER_WASTES),
		new KeywordRule("sculk", DEEP_DARK),
		new KeywordRule("deep_dark", DEEP_DARK),
		new KeywordRule("dripstone", DRIPSTONE_CAVES),
		new KeywordRule("stalactite", DRIPSTONE_CAVES),
		new KeywordRule("karst", DRIPSTONE_CAVES),
		new KeywordRule("lush", LUSH_CAVES),
		new KeywordRule("azalea", LUSH_CAVES),
		new KeywordRule("glow_berry", LUSH_CAVES),
		new KeywordRule("cherry", CHERRY_GROVE),
		new KeywordRule("sakura", CHERRY_GROVE),
		new KeywordRule("blossom", CHERRY_GROVE),
		new KeywordRule("pale", PALE_GARDEN),
		new KeywordRule("mushroom", MUSHROOM_FIELDS),
		new KeywordRule("mycel", MUSHROOM_FIELDS),
		new KeywordRule("bamboo", BAMBOO_JUNGLE),
		new KeywordRule("mangrove", MANGROVE_SWAMP),
		new KeywordRule("swamp", SWAMP),
		new KeywordRule("marsh", SWAMP),
		new KeywordRule("bog", SWAMP),
		new KeywordRule("bayou", SWAMP),
		new KeywordRule("sunflower", SUNFLOWER_PLAINS),
		new KeywordRule("meadow", MEADOW),
		new KeywordRule("flower", FLOWER_FOREST),
		new KeywordRule("birch", BIRCH_FOREST),
		new KeywordRule("dark_forest", DARK_FOREST),
		new KeywordRule("roofed", DARK_FOREST),
		new KeywordRule("jungle", JUNGLE),
		new KeywordRule("rainforest", JUNGLE),
		new KeywordRule("tropic", JUNGLE),
		new KeywordRule("badlands", BADLANDS),
		new KeywordRule("mesa", BADLANDS),
		new KeywordRule("canyon", BADLANDS),
		new KeywordRule("terracotta", BADLANDS),
		new KeywordRule("desert", DESERT),
		new KeywordRule("dune", DESERT),
		new KeywordRule("oasis", DESERT),
		new KeywordRule("arid", DESERT),
		new KeywordRule("savanna", SAVANNA),
		new KeywordRule("steppe", SAVANNA),
		new KeywordRule("ice_spike", ICE_SPIKES),
		new KeywordRule("glacier", ICE_SPIKES),
		new KeywordRule("frozen_peak", FROZEN_PEAKS),
		new KeywordRule("ice_peak", FROZEN_PEAKS),
		new KeywordRule("jagged", JAGGED_PEAKS),
		new KeywordRule("stony_peak", STONY_PEAKS),
		new KeywordRule("calcite", STONY_PEAKS),
		new KeywordRule("snowy_slope", SNOWY_SLOPES),
		new KeywordRule("grove", GROVE),
		new KeywordRule("peak", WINDSWEPT_HILLS),
		new KeywordRule("mountain", WINDSWEPT_HILLS),
		new KeywordRule("alpine", WINDSWEPT_HILLS),
		new KeywordRule("cliff", WINDSWEPT_HILLS),
		new KeywordRule("hill", WINDSWEPT_HILLS),
		new KeywordRule("taiga", TAIGA),
		new KeywordRule("pine", TAIGA),
		new KeywordRule("spruce", TAIGA),
		new KeywordRule("boreal", TAIGA),
		new KeywordRule("redwood", TAIGA),
		new KeywordRule("conifer", TAIGA),
		new KeywordRule("forest", FOREST),
		new KeywordRule("wood", FOREST),
		new KeywordRule("coral", WARM_OCEAN),
		new KeywordRule("reef", WARM_OCEAN),
		new KeywordRule("frozen_ocean", FROZEN_OCEAN),
		new KeywordRule("iceberg", FROZEN_OCEAN),
		new KeywordRule("ocean", OCEAN),
		new KeywordRule("sea", OCEAN),
		new KeywordRule("frozen_river", FROZEN_RIVER),
		new KeywordRule("river", RIVER),
		new KeywordRule("stream", RIVER),
		new KeywordRule("stony_shore", STONY_SHORE),
		new KeywordRule("snowy_beach", SNOWY_BEACH),
		new KeywordRule("beach", BEACH),
		new KeywordRule("coast", BEACH),
		new KeywordRule("shore", BEACH),
		new KeywordRule("snow", SNOWY_PLAINS),
		new KeywordRule("tundra", SNOWY_PLAINS),
		new KeywordRule("frost", SNOWY_PLAINS),
		new KeywordRule("arctic", SNOWY_PLAINS),
		new KeywordRule("void", THE_VOID),
		new KeywordRule("end", THE_END)
	);

	public String vanillaPath() {
		return name().toLowerCase(Locale.ROOT);
	}

	public int col() {
		return ordinal() % ATLAS_COLS;
	}

	public int row() {
		return ordinal() / ATLAS_COLS;
	}

	public static BiomeIconId resolve(String biomeId, DimensionKind dimension, PrecipitationKind precipitation) {
		String normalized = normalizePath(biomeId);
		if (!normalized.isEmpty()) {
			BiomeIconId exact = BY_PATH.get(normalized);
			if (exact != null) {
				return exact;
			}
			if (dimension == DimensionKind.NETHER) {
				return resolveNetherKeyword(normalized);
			}
			if (dimension == DimensionKind.END) {
				return resolveEndKeyword(normalized);
			}
			for (KeywordRule rule : KEYWORD_RULES) {
				if (normalized.contains(rule.keyword())) {
					return rule.icon();
				}
			}
		}

		if (dimension == DimensionKind.NETHER) {
			return NETHER_WASTES;
		}
		if (dimension == DimensionKind.END) {
			return THE_END;
		}
		if (precipitation == PrecipitationKind.SNOW) {
			return SNOWY_PLAINS;
		}
		if (precipitation == PrecipitationKind.NONE) {
			return DESERT;
		}
		return PLAINS;
	}

	private static BiomeIconId resolveNetherKeyword(String path) {
		if (path.contains("crimson")) {
			return CRIMSON_FOREST;
		}
		if (path.contains("warped")) {
			return WARPED_FOREST;
		}
		if (path.contains("soul")) {
			return SOUL_SAND_VALLEY;
		}
		if (path.contains("basalt") || path.contains("blackstone")) {
			return BASALT_DELTAS;
		}
		return NETHER_WASTES;
	}

	private static BiomeIconId resolveEndKeyword(String path) {
		if (path.contains("highland")) {
			return END_HIGHLANDS;
		}
		if (path.contains("midland")) {
			return END_MIDLANDS;
		}
		if (path.contains("small")) {
			return SMALL_END_ISLANDS;
		}
		if (path.contains("barren")) {
			return END_BARRENS;
		}
		return THE_END;
	}

	private static String normalizePath(String biomeId) {
		if (biomeId == null || biomeId.isBlank()) {
			return "";
		}
		String trimmed = biomeId.trim().toLowerCase(Locale.ROOT);
		int colon = trimmed.indexOf(':');
		return colon >= 0 ? trimmed.substring(colon + 1) : trimmed;
	}

	private static Map<String, BiomeIconId> buildPathLookup() {
		Map<String, BiomeIconId> map = new HashMap<>(values().length * 2);
		for (BiomeIconId id : values()) {
			map.put(id.vanillaPath(), id);
		}
		return Map.copyOf(map);
	}

	private record KeywordRule(String keyword, BiomeIconId icon) {
	}
}
