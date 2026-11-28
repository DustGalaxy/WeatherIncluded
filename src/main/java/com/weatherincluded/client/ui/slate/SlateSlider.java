package com.weatherincluded.client.ui.slate;

import com.weatherincluded.client.compat.McCompat.GuiDraw;
import java.util.Objects;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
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
/*import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;*/
//? }

/**
 * Cross-version Slate horizontal slider with smooth dragging and formatted readout.
 */
public final class SlateSlider extends AbstractWidget {
	private final double min;
	private final double max;
	private final double step;
	private final DoubleFunction<Component> valueFormatter;
	private final DoubleConsumer onChange;
	private double value;

	public SlateSlider(
		int x,
		int y,
		int width,
		int height,
		Component label,
		double min,
		double max,
		double step,
		double initialValue,
		DoubleFunction<Component> valueFormatter,
		DoubleConsumer onChange
	) {
		super(x, y, width, height, label);
		this.min = min;
		this.max = max;
		this.step = step > 0.0 ? step : 0.0;
		this.valueFormatter = Objects.requireNonNull(valueFormatter, "valueFormatter");
		this.onChange = Objects.requireNonNull(onChange, "onChange");
		this.value = clampAndSnap(initialValue);
	}

	public void setValue(double newValue, boolean notify) {
		double snapped = clampAndSnap(newValue);
		if (Math.abs(snapped - this.value) > 1e-9) {
			this.value = snapped;
			if (notify) {
				this.onChange.accept(this.value);
			}
		}
	}

	//? if >=1.21.9 {
	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		if (this.active) {
			setValueFromMouse(event.x());
		}
	}

	@Override
	protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
		if (this.active) {
			setValueFromMouse(event.x());
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (!this.active) {
			return false;
		}
		double delta = this.step > 0.0 ? this.step : (this.max - this.min) / 20.0;
		if (event.isLeft()) {
			setValue(this.value - delta, true);
			return true;
		}
		if (event.isRight()) {
			setValue(this.value + delta, true);
			return true;
		}
		return false;
	}
	//? } else {
	/*@Override
	public void onClick(double mouseX, double mouseY) {
		if (this.active) {
			setValueFromMouse(mouseX);
		}
	}

	@Override
	protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
		if (this.active) {
			setValueFromMouse(mouseX);
		}
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (!this.active) {
			return false;
		}
		double delta = this.step > 0.0 ? this.step : (this.max - this.min) / 20.0;
		if (keyCode == InputConstants.KEY_LEFT) {
			setValue(this.value - delta, true);
			return true;
		}
		if (keyCode == InputConstants.KEY_RIGHT) {
			setValue(this.value + delta, true);
			return true;
		}
		return false;
	}*/
	//? }

	//? if >=26.1 {
	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		renderSliderBody(new GuiDraw(graphics));
	}
	//? } else {
	/*@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		renderSliderBody(new GuiDraw(graphics));
	}*/
	//? }

	private void renderSliderBody(GuiDraw graphics) {
		int bg = this.isHoveredOrFocused() ? SlateTheme.SURFACE_HOVER : SlateTheme.SURFACE_BG;
		int border = this.isHoveredOrFocused() ? SlateTheme.ACCENT_CYAN : SlateTheme.BORDER_SUBTLE;
		SlateTheme.drawCard(graphics, getX(), getY(), getWidth(), getHeight(), bg, border);

		Font font = Minecraft.getInstance().font;
		Component formatted = this.valueFormatter.apply(this.value);
		String valueStr = formatted.getString();
		int valueW = font.width(valueStr);
		int pad = 6;
		int labelMaxW = Math.max(12, getWidth() - pad * 3 - valueW);
		String labelStr = SlateTheme.ellipsize(font, getMessage(), labelMaxW);

		int textY = getY() + 3;
		SlateTheme.drawText(graphics, font, labelStr, getX() + pad, textY, SlateTheme.TEXT_SECONDARY);
		SlateTheme.drawText(graphics, font, valueStr, getX() + getWidth() - pad - valueW, textY, SlateTheme.ACCENT_CYAN);

		int trackX = getX() + pad;
		int trackW = Math.max(10, getWidth() - pad * 2);
		int trackY = getY() + getHeight() - 7;
		int trackH = 3;
		graphics.fill(trackX, trackY, trackX + trackW, trackY + trackH, SlateTheme.INPUT_BG);

		double fraction = (this.value - this.min) / (this.max - this.min);
		int fillW = (int) Math.round(trackW * fraction);
		if (fillW > 0) {
			graphics.fill(trackX, trackY, trackX + fillW, trackY + trackH, SlateTheme.ACCENT_BLUE);
		}

		int thumbX = Math.max(trackX, Math.min(trackX + trackW - 4, trackX + fillW - 2));
		graphics.fill(thumbX, trackY - 2, thumbX + 4, trackY + trackH + 2, SlateTheme.ACCENT_CYAN);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		output.add(NarratedElementType.TITLE, getMessage());
	}

	private void setValueFromMouse(double mouseX) {
		int pad = 6;
		int trackX = getX() + pad;
		int trackW = Math.max(1, getWidth() - pad * 2);
		double ratio = Math.max(0.0, Math.min(1.0, (mouseX - trackX) / trackW));
		setValue(this.min + ratio * (this.max - this.min), true);
	}

	private double clampAndSnap(double raw) {
		double clamped = Math.max(this.min, Math.min(this.max, raw));
		if (this.step > 0.0) {
			clamped = this.min + Math.round((clamped - this.min) / this.step) * this.step;
			clamped = Math.max(this.min, Math.min(this.max, clamped));
		}
		return clamped;
	}
}
