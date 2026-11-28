package com.weatherincluded.client.ui.slate;

import com.weatherincluded.client.compat.McCompat.GuiDraw;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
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
 * Cross-version Slate dropdown selector with theme swatches, chevron icons, and overlay rendering.
 */
public final class SlateDropdown<T> extends AbstractWidget {
	private static final int ROW_HEIGHT = 16;
	private static final int MENU_PAD = 2;

	@FunctionalInterface
	public interface OptionLeadingRenderer<T> {
		void render(GuiDraw graphics, T option, int x, int y, int size);
	}

	private record MenuBounds(int x, int y, int width, int height, int innerW, int innerH, int maxScroll) {
		boolean contains(double mx, double my) {
			return mx >= this.x && mx < this.x + this.width && my >= this.y && my < this.y + this.height;
		}
	}

	private final List<T> options;
	private final Function<T, Component> buttonFormatter;
	private final Function<T, Component> optionFormatter;
	private final Consumer<T> onSelect;
	private final Runnable onToggleOpen;

	private T selected;
	private boolean open;
	private double scrollOffset;
	private SlateIcon leadingIcon;
	private OptionLeadingRenderer<T> optionLeadingRenderer;
	private Component customTooltip;

	public SlateDropdown(
		int x,
		int y,
		int width,
		int height,
		List<T> options,
		T initialSelection,
		Function<T, Component> buttonFormatter,
		Function<T, Component> optionFormatter,
		Consumer<T> onSelect,
		Runnable onToggleOpen
	) {
		super(x, y, width, height, Component.empty());
		this.options = List.copyOf(options);
		this.buttonFormatter = Objects.requireNonNull(buttonFormatter, "buttonFormatter");
		this.optionFormatter = Objects.requireNonNull(optionFormatter, "optionFormatter");
		this.onSelect = Objects.requireNonNull(onSelect, "onSelect");
		this.onToggleOpen = Objects.requireNonNull(onToggleOpen, "onToggleOpen");
		this.selected = initialSelection != null ? initialSelection : this.options.getFirst();
		setMessage(this.buttonFormatter.apply(this.selected));
	}

	public SlateDropdown<T> withLeadingIcon(SlateIcon leadingIcon) {
		this.leadingIcon = leadingIcon;
		return this;
	}

	public SlateDropdown<T> withOptionLeadingRenderer(OptionLeadingRenderer<T> renderer) {
		this.optionLeadingRenderer = renderer;
		return this;
	}

	public SlateDropdown<T> withTooltip(Component tooltip) {
		this.customTooltip = tooltip;
		setTooltip(tooltip == null ? null : Tooltip.create(tooltip));
		return this;
	}

	public T selected() {
		return this.selected;
	}

	public void setSelected(T value) {
		this.selected = Objects.requireNonNull(value, "value");
		setMessage(this.buttonFormatter.apply(this.selected));
	}

	public boolean isOpen() {
		return this.open;
	}

	public void setOpen(boolean open) {
		this.open = open;
		if (open) {
			setTooltip(null);
		}
	}

	public void close() {
		setOpen(false);
	}

	//? if >=1.21.9 {
	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		if (this.active && this.visible) {
			this.onToggleOpen.run();
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.active && this.visible && event.isSelection()) {
			playButtonClickSound(Minecraft.getInstance().getSoundManager());
			this.onToggleOpen.run();
			return true;
		}
		return false;
	}
	//? } else {
	/*@Override
	public void onClick(double mouseX, double mouseY) {
		if (this.active && this.visible) {
			this.onToggleOpen.run();
		}
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (this.active && this.visible && (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_SPACE)) {
			playDownSound(Minecraft.getInstance().getSoundManager());
			this.onToggleOpen.run();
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
		int bg = this.open
			? SlateTheme.SURFACE_ACTIVE
			: (this.isHoveredOrFocused() ? SlateTheme.SURFACE_HOVER : SlateTheme.SURFACE_BG);
		int border = this.open
			? SlateTheme.ACCENT_CYAN
			: (this.isHoveredOrFocused() ? SlateTheme.BORDER_HOVER : SlateTheme.BORDER_SUBTLE);
		SlateTheme.drawCard(graphics, getX(), getY(), getWidth(), getHeight(), bg, border);

		Font font = Minecraft.getInstance().font;
		int pad = 6;
		int leadingW = 0;
		if (this.leadingIcon != null) {
			int iconY = getY() + (getHeight() - SlateIcon.ICON_SIZE) / 2;
			int tint = (this.open || this.isHoveredOrFocused()) ? SlateTheme.ACCENT_CYAN : SlateTheme.TEXT_SECONDARY;
			this.leadingIcon.draw(graphics, getX() + pad, iconY, tint);
			leadingW = SlateIcon.ICON_SIZE + 4;
		}

		Component formatted = this.buttonFormatter.apply(this.selected);
		setMessage(formatted);
		String fullText = formatted.getString();
		int maxW = Math.max(8, getWidth() - pad * 2 - leadingW - SlateIcon.ICON_SIZE - 4);
		String label = SlateTheme.ellipsize(font, fullText, maxW);
		int textY = getY() + (getHeight() - font.lineHeight) / 2;

		SlateTheme.drawText(graphics, font, label, getX() + pad + leadingW, textY, SlateTheme.TEXT_PRIMARY);
		(this.open ? SlateIcon.CHEVRON_UP : SlateIcon.CHEVRON_DOWN).draw(
			graphics,
			getX() + getWidth() - pad - SlateIcon.ICON_SIZE,
			getY() + (getHeight() - SlateIcon.ICON_SIZE) / 2,
			SlateTheme.ACCENT_CYAN
		);

		if (this.open) {
			setTooltip(null);
		} else if (this.customTooltip != null) {
			setTooltip(Tooltip.create(this.customTooltip));
		}
	}

	public void renderMenuOverlay(GuiDraw graphics, int mouseX, int mouseY, int screenHeight) {
		if (!this.open || !this.visible) {
			return;
		}
		MenuBounds bounds = computeMenuBounds(screenHeight);
		this.scrollOffset = Math.max(0.0, Math.min(bounds.maxScroll(), this.scrollOffset));

		graphics.fill(bounds.x() + 2, bounds.y() + 2, bounds.x() + bounds.width() + 2, bounds.y() + bounds.height() + 2, SlateTheme.DROPDOWN_SHADOW);
		SlateTheme.drawCard(graphics, bounds.x(), bounds.y(), bounds.width(), bounds.height(), SlateTheme.PANEL_BG, SlateTheme.ACCENT_CYAN);

		int innerX = bounds.x() + MENU_PAD;
		int innerY = bounds.y() + MENU_PAD;
		int innerW = bounds.innerW();
		int innerH = bounds.innerH();

		graphics.enableScissor(innerX, innerY, innerX + innerW, innerY + innerH);
		Font font = Minecraft.getInstance().font;
		int scrollInt = (int) Math.round(this.scrollOffset);
		boolean mouseInList = mouseX >= innerX && mouseX < innerX + innerW && mouseY >= innerY && mouseY < innerY + innerH;

		for (int i = 0; i < this.options.size(); i++) {
			int rowY = innerY + i * ROW_HEIGHT - scrollInt;
			if (rowY + ROW_HEIGHT <= innerY || rowY >= innerY + innerH) {
				continue;
			}
			T option = this.options.get(i);
			boolean isSelected = Objects.equals(option, this.selected);
			boolean hovered = mouseInList && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;

			int rowBg = isSelected
				? SlateTheme.SURFACE_ACTIVE
				: (hovered ? SlateTheme.SURFACE_HOVER : SlateTheme.SURFACE_BG);
			graphics.fill(innerX, rowY, innerX + innerW, rowY + ROW_HEIGHT - 1, rowBg);
			if (isSelected) {
				graphics.fill(innerX, rowY + 2, innerX + 2, rowY + ROW_HEIGHT - 3, SlateTheme.ACCENT_CYAN);
			} else if (hovered) {
				graphics.outline(innerX, rowY, innerW, ROW_HEIGHT - 1, SlateTheme.BORDER_HOVER);
			}

			int textOffset = 6;
			if (this.optionLeadingRenderer != null) {
				this.optionLeadingRenderer.render(graphics, option, innerX + 5, rowY + (ROW_HEIGHT - 1 - 10) / 2, 10);
				textOffset = 19;
			}

			String text = SlateTheme.ellipsize(font, this.optionFormatter.apply(option), Math.max(8, innerW - textOffset - 4));
			SlateTheme.drawText(
				graphics,
				font,
				text,
				innerX + textOffset,
				rowY + (ROW_HEIGHT - 1 - font.lineHeight) / 2,
				isSelected ? SlateTheme.ACCENT_CYAN : SlateTheme.TEXT_PRIMARY
			);
		}
		graphics.disableScissor();

		if (bounds.maxScroll() > 0) {
			SlateTheme.drawScrollbar(
				graphics,
				bounds.x() + bounds.width() - 6,
				innerY,
				innerH,
				this.scrollOffset,
				bounds.maxScroll(),
				(double) innerH / (this.options.size() * ROW_HEIGHT)
			);
		}
	}

	public boolean handleOverlayClick(double mouseX, double mouseY, int screenHeight) {
		if (!this.open) {
			return false;
		}
		if (isMouseOver(mouseX, mouseY)) {
			playClickSound();
			close();
			return true;
		}
		MenuBounds bounds = computeMenuBounds(screenHeight);
		if (!bounds.contains(mouseX, mouseY)) {
			close();
			return true;
		}
		int relY = (int) (mouseY - (bounds.y() + MENU_PAD) + this.scrollOffset);
		int index = relY / ROW_HEIGHT;
		if (relY >= 0 && index >= 0 && index < this.options.size()) {
			T chosen = this.options.get(index);
			this.selected = chosen;
			setMessage(this.buttonFormatter.apply(chosen));
			close();
			playClickSound();
			this.onSelect.accept(chosen);
		} else {
			close();
		}
		return true;
	}

	public boolean handleOverlayScroll(double mouseX, double mouseY, double scrollY, int screenHeight) {
		if (!this.open) {
			return false;
		}
		MenuBounds bounds = computeMenuBounds(screenHeight);
		if (bounds.contains(mouseX, mouseY) && bounds.maxScroll() > 0) {
			this.scrollOffset = Math.max(0.0, Math.min(bounds.maxScroll(), this.scrollOffset - scrollY * ROW_HEIGHT));
		}
		return true;
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		output.add(NarratedElementType.TITLE, getMessage());
	}

	private MenuBounds computeMenuBounds(int screenHeight) {
		int totalContentH = this.options.size() * ROW_HEIGHT;
		int desiredH = totalContentH + MENU_PAD * 2;
		int availBelow = Math.max(0, screenHeight - (getY() + getHeight()) - 6);
		int availAbove = Math.max(0, getY() - 6);
		int minComfortH = Math.min(desiredH, ROW_HEIGHT * 4 + MENU_PAD * 2);

		int menuH;
		int menuY;
		if (availBelow >= minComfortH || availBelow >= availAbove) {
			menuH = Math.min(desiredH, Math.max(ROW_HEIGHT + MENU_PAD * 2, availBelow));
			menuY = getY() + getHeight() + 2;
		} else {
			menuH = Math.min(desiredH, Math.max(ROW_HEIGHT + MENU_PAD * 2, availAbove));
			menuY = Math.max(4, getY() - menuH - 2);
		}

		int innerH = Math.max(ROW_HEIGHT, menuH - MENU_PAD * 2);
		int maxScroll = Math.max(0, totalContentH - innerH);
		int innerW = Math.max(12, getWidth() - (maxScroll > 0 ? 10 : MENU_PAD * 2));
		return new MenuBounds(getX(), menuY, getWidth(), menuH, innerW, innerH, maxScroll);
	}

	private void playClickSound() {
		//? if >=1.21.9 {
		playButtonClickSound(Minecraft.getInstance().getSoundManager());
		//? } else {
		/*playDownSound(Minecraft.getInstance().getSoundManager());*/
		//? }
	}
}
