/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.client.impl;

import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

import vazkii.botania.api.BotaniaAPIClient;
import vazkii.botania.client.gui.HUDHandler;
import vazkii.botania.xplat.OverpoweredConfig;

public class BotaniaAPIClientImpl implements BotaniaAPIClient {

	@Override
	public void drawSimpleManaHUD(GuiGraphics gui, Window window, Font font, int color, int mana, int maxMana, String name) {
		HUDHandler.drawSimpleManaHUD(gui, window, font, color, mana, maxMana, withManaAmount(name, mana, maxMana));
	}

	@Override
	public void drawComplexManaHUD(GuiGraphics gui, Window window, Font font, int color, int mana, int maxMana, String name, ItemStack bindDisplay, boolean properlyBound) {
		HUDHandler.drawComplexManaHUD(color, gui, window, font, mana, maxMana, withManaAmount(name, mana, maxMana), bindDisplay, properlyBound
		);
	}

	/** Overpowered: while Shift is held, the wand HUD shows the exact mana after the name. */
	private static String withManaAmount(String name, int mana, int maxMana) {
		if (!OverpoweredConfig.get().showManaAmount() || !Screen.hasShiftDown()) {
			return name;
		}
		return "%s (%d/%d)".formatted(name, mana, maxMana);
	}
}
