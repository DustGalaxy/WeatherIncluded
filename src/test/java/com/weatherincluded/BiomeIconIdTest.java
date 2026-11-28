package com.weatherincluded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.weatherincluded.core.BiomeIconId;
import com.weatherincluded.core.DimensionKind;
import com.weatherincluded.core.PrecipitationKind;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BiomeIconIdTest {
	@Test
	void coversAll65VanillaBiomesWithUniqueAtlasSlots() {
		BiomeIconId[] all = BiomeIconId.values();
		assertEquals(65, all.length);

		Set<String> coords = new HashSet<>();
		for (BiomeIconId id : all) {
			assertTrue(id.col() >= 0 && id.col() < BiomeIconId.ATLAS_COLS);
			assertTrue(id.row() >= 0 && id.row() < BiomeIconId.ATLAS_ROWS);
			assertTrue(coords.add(id.col() + "," + id.row()), "Duplicate slot for " + id);

			assertEquals(id, BiomeIconId.resolve(id.vanillaPath(), DimensionKind.OVERWORLD, PrecipitationKind.RAIN));
			assertEquals(id, BiomeIconId.resolve("minecraft:" + id.vanillaPath(), DimensionKind.OVERWORLD, PrecipitationKind.RAIN));
		}
	}

	@Test
	void resolvesModdedBiomesByKeywordsDimensionAndClimate() {
		assertEquals(BiomeIconId.CHERRY_GROVE, BiomeIconId.resolve("terralith:sakura_valley", DimensionKind.OVERWORLD, PrecipitationKind.RAIN));
		assertEquals(BiomeIconId.TAIGA, BiomeIconId.resolve("biomesoplenty:redwood_forest", DimensionKind.OVERWORLD, PrecipitationKind.RAIN));
		assertEquals(BiomeIconId.DEEP_DARK, BiomeIconId.resolve("mod:deep_sculk_hollow", DimensionKind.OVERWORLD, PrecipitationKind.NONE));
		assertEquals(BiomeIconId.NETHER_WASTES, BiomeIconId.resolve("incendium:toxic_heap", DimensionKind.NETHER, PrecipitationKind.NONE));
		assertEquals(BiomeIconId.THE_END, BiomeIconId.resolve("nullscape:shadowlands", DimensionKind.END, PrecipitationKind.NONE));

		assertEquals(BiomeIconId.SNOWY_PLAINS, BiomeIconId.resolve("mod:unknown_zone", DimensionKind.OVERWORLD, PrecipitationKind.SNOW));
		assertEquals(BiomeIconId.DESERT, BiomeIconId.resolve("mod:unknown_zone", DimensionKind.OVERWORLD, PrecipitationKind.NONE));
		assertEquals(BiomeIconId.PLAINS, BiomeIconId.resolve("", DimensionKind.OVERWORLD, PrecipitationKind.RAIN));
	}
}
