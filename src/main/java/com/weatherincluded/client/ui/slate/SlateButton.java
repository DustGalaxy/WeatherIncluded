package com.weatherincluded.client.ui.slate;

import com.weatherincluded.client.compat.McCompat.GuiDraw;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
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
 * Cross-version themed Slate button with optional 10x10 {@link SlateIcon}.
 */
public final class SlateButton extends AbstractWidget {
	private final Consumer<SlateButton> onPress;
	private SlateIcon uiIcon;
	private boolean accent;
	private boolean selected;
	private Component customTooltip;

	public SlateButton(int x, int y, int width, int height, Component message, Consumer<SlateButton> onPress) {
		super(x, y, width, height, message);
		this.onPress = Objects.requireNonNull(onPress, "onPress");
	}

	public SlateButton withUiIcon(SlateIcon uiIcon) {
		this.uiIcon = uiIcon;
		return this;
	}

	public SlateButton withAccent(boolean accent) {
		this.accent = accent;
		return this;
	}

	public SlateButton withSelected(boolean selected) {
		this.selected = selected;
		return this;
	}

	public SlateButton withTooltip(Component tooltip) {
		this.customTooltip = tooltip;
		setTooltip(tooltip == null ? null : Tooltip.create(tooltip));
		return this;
	}

	public void setSelected(boolean selected) {
		this.selected = selected;
	}

	//? if >=1.21.9 {
	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		if (this.active && this.visible) {
			this.onPress.accept(this);
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.active && this.visible && event.isSelection()) {
			playButtonClickSound(Minecraft.getInstance().getSoundManager());
			this.onPress.accept(this);
			return true;
		}
		return false;
	}
	//? } else {
	/*@Override
	public void onClick(double mouseX, double mouseY) {
		if (this.active && this.visible) {
			this.onPress.accept(this);
		}
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (this.active && this.visible && (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_SPACE)) {
			playDownSound(Minecraft.getInstance().getSoundManager());
			this.onPress.accept(this);
			return true;
		}
		return false;
	}*/
	//? }

	//? if >=26.1 {
	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		renderButtonBody(new GuiDraw(graphics));
	}
	//? } else {
	/*@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		renderButtonBody(new GuiDraw(graphics));
	}*/
	//? }

	private void renderButtonBody(GuiDraw graphics) {
		int bg;
		int border;
		int textColor;

		if (!this.active) {
			bg = SlateTheme.INPUT_BG;
			border = SlateTheme.BORDER_SUBTLE;
			textColor = SlateTheme.TEXT_DISABLED;
		} else if (this.accent) {
			bg = this.isHoveredOrFocused() ? SlateTheme.ACCENT_FILL_HOVER : SlateTheme.ACCENT_FILL;
			border = this.isHoveredOrFocused() ? SlateTheme.ACCENT_CYAN : SlateTheme.ACCENT_BLUE;
			textColor = SlateTheme.TEXT_PRIMARY;
		} else if (this.selected) {
			bg = this.isHoveredOrFocused() ? SlateTheme.SURFACE_HOVER : SlateTheme.SURFACE_ACTIVE;
			border = SlateTheme.ACCENT_CYAN;
			textColor = SlateTheme.TEXT_PRIMARY;
		} else {
			bg = this.isHoveredOrFocused() ? SlateTheme.SURFACE_HOVER : SlateTheme.SURFACE_BG;
			border = this.isHoveredOrFocused() ? SlateTheme.BORDER_HOVER : SlateTheme.BORDER_SUBTLE;
			textColor = SlateTheme.TEXT_PRIMARY;
		}

		SlateTheme.drawCard(graphics, getX(), getY(), getWidth(), getHeight(), bg, border);
		if (this.selected && !this.accent) {
			graphics.fill(getX() + 1, getY() + 3, getX() + 3, getY() + getHeight() - 3, SlateTheme.ACCENT_CYAN);
		}

		Font font = Minecraft.getInstance().font;
		String fullText = getMessage().getString();
		int iconTint = !this.active
			? SlateTheme.TEXT_DISABLED
			: ((this.selected || this.isHoveredOrFocused()) ? SlateTheme.ACCENT_CYAN : SlateTheme.TEXT_PRIMARY);

		if (fullText.isEmpty() && this.uiIcon != null) {
			this.uiIcon.drawCentered(graphics, getX(), getY(), getWidth(), getHeight(), iconTint);
			return;
		}

		int leftPad = 5;
		int iconSpan = 0;
		if (this.uiIcon != null) {
			int iconY = getY() + (getHeight() - SlateIcon.ICON_SIZE) / 2;
			this.uiIcon.draw(graphics, getX() + leftPad, iconY, iconTint);
			iconSpan = SlateIcon.ICON_SIZE + 4;
		}

		int textX = getX() + leftPad + iconSpan;
		int textW = Math.max(8, getWidth() - leftPad * 2 - iconSpan);
		String label = SlateTheme.ellipsize(font, fullText, textW);
		int textY = getY() + (getHeight() - font.lineHeight) / 2;

		if (iconSpan == 0) {
			SlateTheme.drawCenteredText(graphics, font, label, getX() + getWidth() / 2, textY, textColor);
		} else {
			SlateTheme.drawText(graphics, font, label, textX, textY, textColor);
		}

		if (this.customTooltip == null) {
			setTooltip(!label.equals(fullText) ? Tooltip.create(getMessage()) : null);
		}
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		output.add(NarratedElementType.TITLE, getMessage());
	}
}
