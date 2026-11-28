package com.weatherincluded.core;

/**
 * Responsive anchor clamping and drag-to-snap math for the Weather HUD widget.
 */
public final class HudLayoutCalculator {
	public static final int EDGE_MARGIN = 6;
	public static final int SNAP_THRESHOLD = 10;

	public record Position(int x, int y, int scaledWidth, int scaledHeight) {
		public boolean contains(double mouseX, double mouseY) {
			return mouseX >= this.x
				&& mouseX < this.x + this.scaledWidth
				&& mouseY >= this.y
				&& mouseY < this.y + this.scaledHeight;
		}
	}

	public record DragResult(HudAnchor anchor, int offsetX, int offsetY) {
	}

	private HudLayoutCalculator() {
	}

	public static Position calculate(
		HudAnchor anchor,
		int offsetX,
		int offsetY,
		int baseWidth,
		int baseHeight,
		float scale,
		int screenWidth,
		int screenHeight
	) {
		float clampedScale = Math.max(0.5f, Math.min(2.0f, scale));
		int scaledW = Math.max(12, Math.round(baseWidth * clampedScale));
		int scaledH = Math.max(12, Math.round(baseHeight * clampedScale));

		int rawX;
		int rawY;
		switch (anchor == null ? HudAnchor.TOP_LEFT : anchor) {
			case TOP_LEFT -> {
				rawX = EDGE_MARGIN + offsetX;
				rawY = EDGE_MARGIN + offsetY;
			}
			case TOP_CENTER -> {
				rawX = (screenWidth - scaledW) / 2 + offsetX;
				rawY = EDGE_MARGIN + offsetY;
			}
			case TOP_RIGHT -> {
				rawX = screenWidth - scaledW - EDGE_MARGIN + offsetX;
				rawY = EDGE_MARGIN + offsetY;
			}
			case BOTTOM_LEFT -> {
				rawX = EDGE_MARGIN + offsetX;
				rawY = screenHeight - scaledH - EDGE_MARGIN + offsetY;
			}
			case BOTTOM_RIGHT -> {
				rawX = screenWidth - scaledW - EDGE_MARGIN + offsetX;
				rawY = screenHeight - scaledH - EDGE_MARGIN + offsetY;
			}
			case ABOVE_HOTBAR -> {
				rawX = (screenWidth - scaledW) / 2 + offsetX;
				rawY = Math.max(EDGE_MARGIN, screenHeight - 54 - scaledH + offsetY);
			}
			case CUSTOM -> {
				rawX = offsetX;
				rawY = offsetY;
			}
			default -> {
				rawX = EDGE_MARGIN;
				rawY = EDGE_MARGIN;
			}
		}

		int maxX = Math.max(0, screenWidth - scaledW);
		int maxY = Math.max(0, screenHeight - scaledH);
		int clampedX = Math.max(0, Math.min(maxX, rawX));
		int clampedY = Math.max(0, Math.min(maxY, rawY));
		return new Position(clampedX, clampedY, scaledW, scaledH);
	}

	public static DragResult resolveDraggedPosition(
		double rawX,
		double rawY,
		int scaledW,
		int scaledH,
		int screenWidth,
		int screenHeight
	) {
		int maxX = Math.max(0, screenWidth - scaledW);
		int maxY = Math.max(0, screenHeight - scaledH);
		int x = (int) Math.round(Math.max(0.0, Math.min(maxX, rawX)));
		int y = (int) Math.round(Math.max(0.0, Math.min(maxY, rawY)));

		HudAnchor[] presets = {
			HudAnchor.TOP_LEFT,
			HudAnchor.TOP_CENTER,
			HudAnchor.TOP_RIGHT,
			HudAnchor.BOTTOM_LEFT,
			HudAnchor.BOTTOM_RIGHT
		};

		for (HudAnchor preset : presets) {
			Position p = calculate(preset, 0, 0, scaledW, scaledH, 1.0f, screenWidth, screenHeight);
			if (Math.abs(x - p.x()) <= SNAP_THRESHOLD && Math.abs(y - p.y()) <= SNAP_THRESHOLD) {
				return new DragResult(preset, 0, 0);
			}
		}

		return new DragResult(HudAnchor.CUSTOM, x, y);
	}
}
