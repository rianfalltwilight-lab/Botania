/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import vazkii.botania.api.item.AncientWillContainer;
import vazkii.botania.api.mana.ManaBarTooltip;
import vazkii.botania.api.mana.ManaItem;
import vazkii.botania.common.item.ResoluteIvyItem;
import vazkii.botania.common.item.equipment.armor.terrasteel.TerrasteelHelmItem;
import vazkii.botania.xplat.OverpoweredConfig;
import vazkii.botania.xplat.XplatAbstractions;

import java.util.List;
import java.util.Locale;

public final class TooltipHandler {

	public static void onTooltipEvent(ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> lines) {
		if (ResoluteIvyItem.hasIvy(stack)) {
			lines.add(Component.translatable("botaniamisc.hasKeepIvy"));
		}
		addManaAmount(stack, lines);
		addExtraHelmetWills(stack, lines);
	}

	/** Overpowered: lists the Ancient Wills of other mods' helmets that took some, while Shift is held. */
	private static void addExtraHelmetWills(ItemStack stack, List<Component> lines) {
		if (stack.getItem() instanceof TerrasteelHelmItem || !TerrasteelHelmItem.isWillHelmet(stack)
				|| !TerrasteelHelmItem.hasAnyWill(stack) || !Screen.hasShiftDown()) {
			return;
		}
		AncientWillContainer container = TerrasteelHelmItem.findWillContainer(stack);
		for (AncientWillContainer.AncientWillType type : AncientWillContainer.AncientWillType.values()) {
			if (container != null && container.hasAncientWill(stack, type)) {
				lines.add(Component.translatable("botania.armorset.will_" + type.name().toLowerCase(Locale.ROOT) + ".desc")
						.withStyle(ChatFormatting.GRAY));
			}
		}
	}

	/** Overpowered: shows the exact mana of mana items, colored like their mana bar. */
	private static void addManaAmount(ItemStack stack, List<Component> lines) {
		if (!OverpoweredConfig.get().showManaAmount()) {
			return;
		}
		ManaItem manaItem = ManaItem.LOOKUP.find(stack);
		if (manaItem == null || manaItem.getMaxMana() <= 0) {
			return;
		}
		int percent = Math.round(ManaBarTooltip.getFractionForDisplay(manaItem) * 100);
		int color = Mth.hsvToRgb(percent / 300F, 1F, 1F);
		int fullColor = Mth.hsvToRgb(1 / 3F, 1F, 1F);
		lines.add(Component.translatable("botaniamisc.overpowered.manaAmount",
				Component.literal(String.valueOf(manaItem.getMana())).withStyle(s -> s.withColor(color)),
				Component.literal(String.valueOf(manaItem.getMaxMana())).withStyle(s -> s.withColor(fullColor)),
				Component.literal(percent + "%").withStyle(s -> s.withColor(color))));
	}

	public static Component getShiftInfoTooltip() {
		Component shift = Component.translatable("key.keyboard.shift").withStyle(ChatFormatting.AQUA);
		return Component.translatable("botaniamisc.shiftinfo", shift).withStyle(ChatFormatting.GRAY);
	}

	public static void addOnShift(List<Component> tooltip, TooltipFlag flags, Runnable lambda) {
		if (XplatAbstractions.instance().shouldShowExtendedItemTooltip(flags)) {
			lambda.run();
		} else {
			tooltip.add(getShiftInfoTooltip());
		}
	}

}
