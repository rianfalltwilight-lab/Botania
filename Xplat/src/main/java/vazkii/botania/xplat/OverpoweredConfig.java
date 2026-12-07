/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 *
 * The "overpowered" options are ported from Botania Overpowered by YukkuriC
 * (https://github.com/YukkuriC/BotaniaOverpowered), MIT License, see ALTERNATE_LICENSES.txt.
 */
package vazkii.botania.xplat;

import org.jetbrains.annotations.Nullable;

/**
 * Options for the enhancements ported from Botania Overpowered. Every option can be turned off; the defaults are those
 * of the original mod. They live in their own config file, {@code botania-overpowered.toml}. Until a platform has
 * loaded that file (and on platforms that don't provide it), the defaults apply.
 */
public final class OverpoweredConfig {
	private OverpoweredConfig() {}

	public interface Access {
		// Display
		/** Show exact mana numbers in tooltips, and in the wand HUD while crouching. */
		default boolean showManaAmount() {
			return true;
		}

		/** Show red strings even without a wand in hand. Might cost frame rate. */
		default boolean keepRedString() {
			return false;
		}

		// Dandelifeon
		/** Consuming cells in the center no longer wipes all other cells. */
		default boolean skipDandelifeonClearBoard() {
			return true;
		}

		/** Bitset of neighbor counts that create a new cell (bit n set: n neighbors). Default 8: 3 neighbors. */
		default int ruleLifeGameNew() {
			return 8;
		}

		/** Bitset of neighbor counts that keep a cell alive. Default 12: 2 or 3 neighbors. */
		default int ruleLifeGameKeep() {
			return 12;
		}

		// Entropinnyum
		/** Accept TNT from TNT duplicators. */
		default boolean skipEntropinnyumDuperCheck() {
			return true;
		}

		/** Accept TNT exploding inside liquids. */
		default boolean enableEntropinnyumUnderwater() {
			return true;
		}

		// Narslimmus
		/** Accept all slimes, not only ones spawned naturally in slime chunks. */
		default boolean skipNarslimmusNaturalCheck() {
			return true;
		}

		// Endoflame
		/** Turn fuel into mana at once instead of burning it over time. */
		default boolean instantBurnFuel() {
			return true;
		}

		/** Raise the mana capacity to hold the output of a large fuel item. */
		default boolean extraCapacityForFuel() {
			return true;
		}

		/** Remove the 32000 tick burn time limit per fuel item. */
		default boolean breaksMaxBurningTimeLimit() {
			return true;
		}

		// Exoflame
		/** Heat Blaze Burners from Create that have a working block above. */
		default boolean heatsBlazeBurner() {
			return true;
		}

		/** Super-heat those Blaze Burners when the Exoflame stands on Enchanted Soil. */
		default boolean enchantedSoilEnablesSuperHeat() {
			return true;
		}

		// Mana Pylon Pump
		/** A Mana Pylon on a mana receiver, bound with the wand to another receiver, pumps mana to it. */
		default boolean enablesManaPylonPump() {
			return true;
		}

		/** Maximum distance between the pylon and the receiver it is bound to. */
		default int pylonPumpMaxRange() {
			return 64;
		}

		/** Mana moved per tick (for reference, a spark pair moves 1000). */
		default int pylonPumpSpeed() {
			return 10000;
		}

		/** Share of the moved mana that is lost on the way. */
		default double pylonPumpLossRatio() {
			return 0.1;
		}

		/** Show particles along the pump's path. */
		default boolean enablesPylonPumpFx() {
			return true;
		}

		/** How thick the pump's particle line is. */
		default int pylonPumpFxStrength() {
			return 3;
		}

		// Thermalily
		/** Don't consume lava (or water) while on cooldown. */
		default boolean enablesPassiveThermalily() {
			return true;
		}

		// Mana Enchanter
		/** Enchant books like an enchanting table does. */
		default boolean enchantBooks() {
			return true;
		}

		/** Accept enchanted items as enchantment sources, not only enchanted books. */
		default boolean treatEnchantedItemAsBook() {
			return true;
		}

		/** Take all enchantments of a source, not only the first. */
		default boolean acceptsAllInsideBook() {
			return true;
		}

		/** Allow conflicting enchantments (e.g. Infinity and Mending). */
		default boolean ignoresCompatibleCheck() {
			return true;
		}

		/** After an enchantment finished, breaking the multiblock splits its enchantments into separate books. */
		default boolean doFinalEnchantmentSplit() {
			return true;
		}

		// Gaia Guardian
		/** Accept single hits of more than 32 damage. */
		default boolean removesDamageCap() {
			return true;
		}

		/** Ticks of the summoning stage skipped per hit taken during it; 0 turns this off. */
		default int decreasesInvulTimeByAttacking() {
			return 10;
		}

		/** Allow fake players (e.g. Create's Deployer) to attack it and get its loot. */
		default boolean allowsFakePlayer() {
			return true;
		}

		// Weapons
		/** Terra Blade beams deal the sword's damage and fire aspect. */
		default boolean terraBladeBeamInheritsItemDamage() {
			return true;
		}

		/** Thundercaller's chain lightning deals the sword's damage and fire aspect. */
		default boolean chainLightningInheritsItemDamage() {
			return true;
		}

		/** Starcaller's stars deal the sword's damage and fire aspect. */
		default boolean fallingStarInheritsItemDamage() {
			return true;
		}

		/** Starcaller's stars don't hurt non-living entities such as item frames. */
		default boolean fallingStarSkipsNonLiving() {
			return true;
		}

		// Power generator
		/** Multiplier for the energy output of the Mana Fluxfield. */
		default int multiplyFEGeneratorOutput() {
			return 100;
		}

		// Mekanism
		/** Mana points per unit of MekaSuit energy when the MekaSuit is used as a mana provider; 0 turns it off. */
		default double mekasuitConversionRatio() {
			return 1;
		}

		/** The MekaSuit helmet accepts Ancient Wills. */
		default boolean mekasuitHelmetAcceptsAncientWill() {
			return true;
		}
	}

	private static final Access DEFAULTS = new Access() {};
	@Nullable
	private static Access access = null;

	public static Access get() {
		Access a = access;
		return a != null ? a : DEFAULTS;
	}

	public static void set(Access newAccess) {
		access = newAccess;
	}
}
