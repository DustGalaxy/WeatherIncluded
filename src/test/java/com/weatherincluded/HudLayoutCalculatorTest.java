package com.weatherincluded;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.weatherincluded.core.HudAnchor;
import com.weatherincluded.core.HudLayoutCalculator;
import com.weatherincluded.core.HudLayoutCalculator.DragResult;
import com.weatherincluded.core.HudLayoutCalculator.Position;
import org.junit.jupiter.api.Test;

class HudLayoutCalculatorTest {
	@Test
	void clampsWidgetInsideViewportAcrossAllScalesAndAnchors() {
		Position topLeft = HudLayoutCalculator.calculate(HudAnchor.TOP_LEFT, 0, 0, 120, 22, 1.5f, 427, 240);
		assertEquals(HudLayoutCalculator.EDGE_MARGIN, topLeft.x());
		assertEquals(HudLayoutCalculator.EDGE_MARGIN, topLeft.y());
		assertEquals(180, topLeft.scaledWidth());
		assertEquals(33, topLeft.scaledHeight());

		Position bottomRight = HudLayoutCalculator.calculate(HudAnchor.BOTTOM_RIGHT, 500, 500, 120, 40, 1.0f, 320, 200);
		assertEquals(200, bottomRight.x());
		assertEquals(160, bottomRight.y());
		assertTrue(bottomRight.contains(210, 170));
		assertFalse(bottomRight.contains(10, 10));
	}

	@Test
	void snapsDraggedWidgetToNearbyPresetCornersOrCustomOtherwise() {
		DragResult nearTopRight = HudLayoutCalculator.resolveDraggedPosition(302, 8, 120, 22, 427, 240);
		assertEquals(HudAnchor.TOP_RIGHT, nearTopRight.anchor());
		assertEquals(0, nearTopRight.offsetX());
		assertEquals(0, nearTopRight.offsetY());

		DragResult middleCustom = HudLayoutCalculator.resolveDraggedPosition(140, 95, 120, 22, 427, 240);
		assertEquals(HudAnchor.CUSTOM, middleCustom.anchor());
		assertEquals(140, middleCustom.offsetX());
		assertEquals(95, middleCustom.offsetY());
	}
}
