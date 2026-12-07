/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 *
 * The options are ported from Botania Overpowered by YukkuriC
 * (https://github.com/YukkuriC/BotaniaOverpowered), MIT License, see ALTERNATE_LICENSES.txt.
 */
package vazkii.botania.neoforge;

import net.neoforged.neoforge.common.ModConfigSpec;

import org.apache.commons.lang3.tuple.Pair;

import vazkii.botania.xplat.OverpoweredConfig;

/**
 * NeoForge backing of {@link OverpoweredConfig}, in its own common config file.
 */
public final class NeoForgeOverpoweredConfig {
	public static final String FILE_NAME = "botania-overpowered.toml";

	static final Values INSTANCE;
	static final ModConfigSpec SPEC;

	static {
		Pair<Values, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(Values::new);
		INSTANCE = pair.getLeft();
		SPEC = pair.getRight();
	}

	private NeoForgeOverpoweredConfig() {}

	static final class Values implements OverpoweredConfig.Access {
		private final ModConfigSpec.BooleanValue showManaAmount;
		private final ModConfigSpec.BooleanValue keepRedString;
		private final ModConfigSpec.BooleanValue skipDandelifeonClearBoard;
		private final ModConfigSpec.IntValue ruleLifeGameNew;
		private final ModConfigSpec.IntValue ruleLifeGameKeep;
		private final ModConfigSpec.BooleanValue skipEntropinnyumDuperCheck;
		private final ModConfigSpec.BooleanValue enableEntropinnyumUnderwater;
		private final ModConfigSpec.BooleanValue skipNarslimmusNaturalCheck;
		private final ModConfigSpec.BooleanValue instantBurnFuel;
		private final ModConfigSpec.BooleanValue extraCapacityForFuel;
		private final ModConfigSpec.BooleanValue breaksMaxBurningTimeLimit;
		private final ModConfigSpec.BooleanValue heatsBlazeBurner;
		private final ModConfigSpec.BooleanValue enchantedSoilEnablesSuperHeat;
		private final ModConfigSpec.BooleanValue enablesManaPylonPump;
		private final ModConfigSpec.IntValue pylonPumpMaxRange;
		private final ModConfigSpec.IntValue pylonPumpSpeed;
		private final ModConfigSpec.DoubleValue pylonPumpLossRatio;
		private final ModConfigSpec.BooleanValue enablesPylonPumpFx;
		private final ModConfigSpec.IntValue pylonPumpFxStrength;
		private final ModConfigSpec.BooleanValue enablesPassiveThermalily;
		private final ModConfigSpec.BooleanValue enchantBooks;
		private final ModConfigSpec.BooleanValue treatEnchantedItemAsBook;
		private final ModConfigSpec.BooleanValue acceptsAllInsideBook;
		private final ModConfigSpec.BooleanValue ignoresCompatibleCheck;
		private final ModConfigSpec.BooleanValue doFinalEnchantmentSplit;
		private final ModConfigSpec.BooleanValue removesDamageCap;
		private final ModConfigSpec.IntValue decreasesInvulTimeByAttacking;
		private final ModConfigSpec.BooleanValue allowsFakePlayer;
		private final ModConfigSpec.BooleanValue terraBladeBeamInheritsItemDamage;
		private final ModConfigSpec.BooleanValue chainLightningInheritsItemDamage;
		private final ModConfigSpec.BooleanValue fallingStarInheritsItemDamage;
		private final ModConfigSpec.BooleanValue fallingStarSkipsNonLiving;
		private final ModConfigSpec.IntValue multiplyFEGeneratorOutput;
		private final ModConfigSpec.DoubleValue mekasuitConversionRatio;
		private final ModConfigSpec.BooleanValue mekasuitHelmetAcceptsAncientWill;

		private Values(ModConfigSpec.Builder builder) {
			builder.push("display");
			showManaAmount = builder.comment("Show exact mana numbers in tooltips, and in the wand HUD while crouching.").define("showManaAmount", true);
			keepRedString = builder.comment("Show red strings even without a wand in hand. Might cost frame rate.").define("keepRedString", false);
			builder.pop();
			builder.push("dandelifeon");
			skipDandelifeonClearBoard = builder.comment("Consuming cells in the center no longer wipes all other cells.").define("skipDandelifeonClearBoard", true);
			ruleLifeGameNew = builder.comment("Bitset of neighbor counts that create a new cell (bit n set: n neighbors). Default 8: 3 neighbors.").defineInRange("ruleLifeGameNew", 8, 0, 255);
			ruleLifeGameKeep = builder.comment("Bitset of neighbor counts that keep a cell alive. Default 12: 2 or 3 neighbors.").defineInRange("ruleLifeGameKeep", 12, 0, 255);
			builder.pop();
			builder.push("entropinnyum");
			skipEntropinnyumDuperCheck = builder.comment("Accept TNT from TNT duplicators.").define("skipEntropinnyumDuperCheck", true);
			enableEntropinnyumUnderwater = builder.comment("Accept TNT exploding inside liquids.").define("enableEntropinnyumUnderwater", true);
			builder.pop();
			builder.push("narslimmus");
			skipNarslimmusNaturalCheck = builder.comment("Accept all slimes, not only ones spawned naturally in slime chunks.").define("skipNarslimmusNaturalCheck", true);
			builder.pop();
			builder.push("endoflame");
			instantBurnFuel = builder.comment("Turn fuel into mana at once instead of burning it over time.").define("instantBurnFuel", true);
			extraCapacityForFuel = builder.comment("Raise the mana capacity to hold the output of a large fuel item.").define("extraCapacityForFuel", true);
			breaksMaxBurningTimeLimit = builder.comment("Remove the 32000 tick burn time limit per fuel item.").define("breaksMaxBurningTimeLimit", true);
			builder.pop();
			builder.push("exoflame");
			heatsBlazeBurner = builder.comment("Heat Blaze Burners from Create that have a working block above.").define("heatsBlazeBurner", true);
			enchantedSoilEnablesSuperHeat = builder.comment("Super-heat those Blaze Burners when the Exoflame stands on Enchanted Soil.").define("enchantedSoilEnablesSuperHeat", true);
			builder.pop();
			builder.push("mana_pylon_pump");
			enablesManaPylonPump = builder.comment("A Mana Pylon on a mana receiver, bound with the wand to another receiver, pumps mana to it.").define("enablesManaPylonPump", true);
			pylonPumpMaxRange = builder.comment("Maximum distance between the pylon and the receiver it is bound to.").defineInRange("pylonPumpMaxRange", 64, 1, 256);
			pylonPumpSpeed = builder.comment("Mana moved per tick (for reference, a spark pair moves 1000).").defineInRange("pylonPumpSpeed", 10000, 1, Integer.MAX_VALUE);
			pylonPumpLossRatio = builder.comment("Share of the moved mana that is lost on the way.").defineInRange("pylonPumpLossRatio", 0.1, 0.0, 1.0);
			enablesPylonPumpFx = builder.comment("Show particles along the pump's path.").define("enablesPylonPumpFx", true);
			pylonPumpFxStrength = builder.comment("How thick the pump's particle line is.").defineInRange("pylonPumpFxStrength", 3, 1, 10);
			builder.pop();
			builder.push("thermalily");
			enablesPassiveThermalily = builder.comment("Don't consume lava (or water) while on cooldown.").define("enablesPassiveThermalily", true);
			builder.pop();
			builder.push("mana_enchanter");
			enchantBooks = builder.comment("Enchant books like an enchanting table does.").define("enchantBooks", true);
			treatEnchantedItemAsBook = builder.comment("Accept enchanted items as enchantment sources, not only enchanted books.").define("treatEnchantedItemAsBook", true);
			acceptsAllInsideBook = builder.comment("Take all enchantments of a source, not only the first.").define("acceptsAllInsideBook", true);
			ignoresCompatibleCheck = builder.comment("Allow conflicting enchantments (e.g. Infinity and Mending).").define("ignoresCompatibleCheck", true);
			doFinalEnchantmentSplit = builder.comment("After an enchantment finished, breaking the multiblock splits its enchantments into separate books.").define("doFinalEnchantmentSplit", true);
			builder.pop();
			builder.push("gaia_guardian");
			removesDamageCap = builder.comment("Accept single hits of more than 32 damage.").define("removesDamageCap", true);
			decreasesInvulTimeByAttacking = builder.comment("Ticks of the summoning stage skipped per hit taken during it; 0 turns this off.").defineInRange("decreasesInvulTimeByAttacking", 10, 0, Integer.MAX_VALUE);
			allowsFakePlayer = builder.comment("Allow fake players (e.g. Create's Deployer) to attack it and get its loot.").define("allowsFakePlayer", true);
			builder.pop();
			builder.push("weapons");
			terraBladeBeamInheritsItemDamage = builder.comment("Terra Blade beams deal the sword's damage and fire aspect.").define("terraBladeBeamInheritsItemDamage", true);
			chainLightningInheritsItemDamage = builder.comment("Thundercaller's chain lightning deals the sword's damage and fire aspect.").define("chainLightningInheritsItemDamage", true);
			fallingStarInheritsItemDamage = builder.comment("Starcaller's stars deal the sword's damage and fire aspect.").define("fallingStarInheritsItemDamage", true);
			fallingStarSkipsNonLiving = builder.comment("Starcaller's stars don't hurt non-living entities such as item frames.").define("fallingStarSkipsNonLiving", true);
			builder.pop();
			builder.push("power_generator");
			multiplyFEGeneratorOutput = builder.comment("Multiplier for the energy output of the Mana Fluxfield.").defineInRange("multiplyFEGeneratorOutput", 100, 1, 1000000);
			builder.pop();
			builder.push("mekanism");
			mekasuitConversionRatio = builder.comment("Mana points per unit of MekaSuit energy when the MekaSuit is used as a mana provider; 0 turns it off.").defineInRange("mekasuitConversionRatio", 1.0, 0.0, 1e10);
			mekasuitHelmetAcceptsAncientWill = builder.comment("The MekaSuit helmet accepts Ancient Wills.").define("mekasuitHelmetAcceptsAncientWill", true);
			builder.pop();
		}

		@Override
		public boolean showManaAmount() {
			return showManaAmount.get();
		}

		@Override
		public boolean keepRedString() {
			return keepRedString.get();
		}

		@Override
		public boolean skipDandelifeonClearBoard() {
			return skipDandelifeonClearBoard.get();
		}

		@Override
		public int ruleLifeGameNew() {
			return ruleLifeGameNew.get();
		}

		@Override
		public int ruleLifeGameKeep() {
			return ruleLifeGameKeep.get();
		}

		@Override
		public boolean skipEntropinnyumDuperCheck() {
			return skipEntropinnyumDuperCheck.get();
		}

		@Override
		public boolean enableEntropinnyumUnderwater() {
			return enableEntropinnyumUnderwater.get();
		}

		@Override
		public boolean skipNarslimmusNaturalCheck() {
			return skipNarslimmusNaturalCheck.get();
		}

		@Override
		public boolean instantBurnFuel() {
			return instantBurnFuel.get();
		}

		@Override
		public boolean extraCapacityForFuel() {
			return extraCapacityForFuel.get();
		}

		@Override
		public boolean breaksMaxBurningTimeLimit() {
			return breaksMaxBurningTimeLimit.get();
		}

		@Override
		public boolean heatsBlazeBurner() {
			return heatsBlazeBurner.get();
		}

		@Override
		public boolean enchantedSoilEnablesSuperHeat() {
			return enchantedSoilEnablesSuperHeat.get();
		}

		@Override
		public boolean enablesManaPylonPump() {
			return enablesManaPylonPump.get();
		}

		@Override
		public int pylonPumpMaxRange() {
			return pylonPumpMaxRange.get();
		}

		@Override
		public int pylonPumpSpeed() {
			return pylonPumpSpeed.get();
		}

		@Override
		public double pylonPumpLossRatio() {
			return pylonPumpLossRatio.get();
		}

		@Override
		public boolean enablesPylonPumpFx() {
			return enablesPylonPumpFx.get();
		}

		@Override
		public int pylonPumpFxStrength() {
			return pylonPumpFxStrength.get();
		}

		@Override
		public boolean enablesPassiveThermalily() {
			return enablesPassiveThermalily.get();
		}

		@Override
		public boolean enchantBooks() {
			return enchantBooks.get();
		}

		@Override
		public boolean treatEnchantedItemAsBook() {
			return treatEnchantedItemAsBook.get();
		}

		@Override
		public boolean acceptsAllInsideBook() {
			return acceptsAllInsideBook.get();
		}

		@Override
		public boolean ignoresCompatibleCheck() {
			return ignoresCompatibleCheck.get();
		}

		@Override
		public boolean doFinalEnchantmentSplit() {
			return doFinalEnchantmentSplit.get();
		}

		@Override
		public boolean removesDamageCap() {
			return removesDamageCap.get();
		}

		@Override
		public int decreasesInvulTimeByAttacking() {
			return decreasesInvulTimeByAttacking.get();
		}

		@Override
		public boolean allowsFakePlayer() {
			return allowsFakePlayer.get();
		}

		@Override
		public boolean terraBladeBeamInheritsItemDamage() {
			return terraBladeBeamInheritsItemDamage.get();
		}

		@Override
		public boolean chainLightningInheritsItemDamage() {
			return chainLightningInheritsItemDamage.get();
		}

		@Override
		public boolean fallingStarInheritsItemDamage() {
			return fallingStarInheritsItemDamage.get();
		}

		@Override
		public boolean fallingStarSkipsNonLiving() {
			return fallingStarSkipsNonLiving.get();
		}

		@Override
		public int multiplyFEGeneratorOutput() {
			return multiplyFEGeneratorOutput.get();
		}

		@Override
		public double mekasuitConversionRatio() {
			return mekasuitConversionRatio.get();
		}

		@Override
		public boolean mekasuitHelmetAcceptsAncientWill() {
			return mekasuitHelmetAcceptsAncientWill.get();
		}
	}
}
