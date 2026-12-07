/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 *
 * Ported from Botania Overpowered by YukkuriC (https://github.com/YukkuriC/BotaniaOverpowered),
 * MIT License, see ALTERNATE_LICENSES.txt.
 */
package vazkii.botania.neoforge.integration.mekanism;

import mekanism.api.energy.IEnergyContainer;
import mekanism.common.item.gear.ItemMekaSuitArmor;
import mekanism.common.util.StorageUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.mana.ManaItem;
import vazkii.botania.api.neoforge.BotaniaNeoForgeCapabilities;
import vazkii.botania.common.item.equipment.armor.terrasteel.TerrasteelHelmItem;
import vazkii.botania.xplat.OverpoweredConfig;

/**
 * Overpowered: the MekaSuit as a mana provider (in the inventory, like other mana items), and the MekaSuit helmet
 * taking Ancient Wills, with a full MekaSuit counting as a Terrasteel set for them. Only loaded when Mekanism is
 * present.
 */
public final class MekanismOverpoweredIntegration {
	private static final EquipmentSlot[] ARMOR_SLOTS = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
	/** Mekanism's default conversion: 1 FE is 2.5 J. */
	private static final double FE_PER_JOULE = 0.4;

	private MekanismOverpoweredIntegration() {}

	public static void init() {
		TerrasteelHelmItem.extraWillHelmet = stack -> OverpoweredConfig.get().mekasuitHelmetAcceptsAncientWill()
				&& stack.getItem() instanceof ItemMekaSuitArmor armor && armor.getType() == ArmorItem.Type.HELMET;
		TerrasteelHelmItem.extraTerraArmorSet = MekanismOverpoweredIntegration::hasFullMekaSuit;
	}

	private static boolean hasFullMekaSuit(Player player) {
		if (!OverpoweredConfig.get().mekasuitHelmetAcceptsAncientWill()) {
			return false;
		}
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			if (!(player.getItemBySlot(slot).getItem() instanceof ItemMekaSuitArmor)) {
				return false;
			}
		}
		return true;
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent e) {
		ItemCapability<ManaItem, Void> cap = BotaniaNeoForgeCapabilities.getItemApiLookupById(ManaItem.LOOKUP);
		Item[] suits = BuiltInRegistries.ITEM.stream().filter(ItemMekaSuitArmor.class::isInstance).toArray(Item[]::new);
		if (suits.length > 0) {
			e.registerItem(cap, (stack, context) -> isRatioValid() ? new MekaSuitManaItem(stack) : null, suits);
		}
	}

	private static boolean isRatioValid() {
		return OverpoweredConfig.get().mekasuitConversionRatio() > 0;
	}

	private record MekaSuitManaItem(ItemStack stack) implements ManaItem {
		@Nullable
		private IEnergyContainer container() {
			return StorageUtils.getEnergyContainer(stack, 0);
		}

		private static int joulesToMana(long joules) {
			return (int) Math.min(Integer.MAX_VALUE, joules * FE_PER_JOULE * OverpoweredConfig.get().mekasuitConversionRatio());
		}

		@Override
		public int getMana() {
			IEnergyContainer container = container();
			return container == null ? 0 : joulesToMana(container.getEnergy());
		}

		@Override
		public int getMaxMana() {
			IEnergyContainer container = container();
			return container == null ? 0 : joulesToMana(container.getMaxEnergy());
		}

		@Override
		public void addMana(int mana) {
			IEnergyContainer container = container();
			double ratio = OverpoweredConfig.get().mekasuitConversionRatio();
			if (container == null || ratio <= 0) {
				return;
			}
			long newMana = Math.max(0, (long) getMana() + mana);
			long joules = (long) Math.min(Long.MAX_VALUE, newMana / ratio / FE_PER_JOULE);
			container.setEnergy(Math.min(joules, container.getMaxEnergy()));
		}

		@Override
		public boolean canReceiveManaFromPool(BlockEntity pool) {
			return isRatioValid();
		}

		@Override
		public boolean acceptDispatchedManaFromItem(ItemStack otherStack) {
			return false;
		}

		@Override
		public boolean refuseRequestedManaFromItem(ItemStack otherStack) {
			return true;
		}

		@Override
		public boolean canDrainManaToPool(BlockEntity pool) {
			return isRatioValid();
		}

		@Override
		public boolean canSendRequestedManaToItem(ItemStack otherStack) {
			return isRatioValid();
		}

		@Override
		public boolean isNoExport() {
			return false;
		}
	}
}
