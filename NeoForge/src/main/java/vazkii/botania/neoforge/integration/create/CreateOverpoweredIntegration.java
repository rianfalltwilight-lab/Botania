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
package vazkii.botania.neoforge.integration.create;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity.FuelType;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.BotaniaAPI;
import vazkii.botania.api.block.ExoflameHeatable;
import vazkii.botania.api.neoforge.BotaniaNeoForgeCapabilities;
import vazkii.botania.common.block.block_entity.flower.functional.ExoflameBlockEntity;
import vazkii.botania.xplat.OverpoweredConfig;

import java.lang.reflect.Field;

/**
 * Overpowered: the Exoflame heats Create's Blaze Burners that have a working block above them, and super-heats them
 * when it stands on {@link ExoflameBlockEntity#SUPERHEAT_SOIL}. Only loaded when Create is present.
 */
public final class CreateOverpoweredIntegration {
	private static final ResourceLocation BLAZE_HEATER = ResourceLocation.fromNamespaceAndPath("create", "blaze_heater");
	/** Burn ticks added per boost. */
	private static final int BOOST_TICKS = 200;
	/** Burn ticks a super-heated burner counts as having when the Exoflame doesn't super-heat. */
	private static final int SPECIAL_FUEL_BONUS = 5000;

	@Nullable
	private static Field activeFuel;
	@Nullable
	private static Field remainingBurnTime;
	private static boolean reflectionFailed = false;

	private CreateOverpoweredIntegration() {}

	@SuppressWarnings("unchecked")
	public static void registerCapabilities(RegisterCapabilitiesEvent e) {
		BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(BLAZE_HEATER);
		if (type == null) {
			BotaniaAPI.LOGGER.warn("Create is loaded but {} is not registered, the Exoflame won't heat Blaze Burners", BLAZE_HEATER);
			return;
		}
		BlockCapability<ExoflameHeatable, Void> cap = BotaniaNeoForgeCapabilities.getBlockApiLookupById(ExoflameHeatable.LOOKUP);
		e.registerBlockEntity(cap, (BlockEntityType<BlazeBurnerBlockEntity>) type,
				(burner, context) -> OverpoweredConfig.get().heatsBlazeBurner() && hasFieldAccess()
						? new BlazeBurnerHeatable(burner)
						: null);
	}

	/** Create has no setters for these fields; its packages are open, so set them by reflection. */
	private static boolean hasFieldAccess() {
		if (activeFuel != null && remainingBurnTime != null) {
			return true;
		}
		if (reflectionFailed) {
			return false;
		}
		try {
			Field fuel = BlazeBurnerBlockEntity.class.getDeclaredField("activeFuel");
			Field time = BlazeBurnerBlockEntity.class.getDeclaredField("remainingBurnTime");
			fuel.setAccessible(true);
			time.setAccessible(true);
			activeFuel = fuel;
			remainingBurnTime = time;
			return true;
		} catch (ReflectiveOperationException | RuntimeException ex) {
			reflectionFailed = true;
			BotaniaAPI.LOGGER.error("Can't access Create's Blaze Burner, the Exoflame won't heat Blaze Burners", ex);
			return false;
		}
	}

	private record BlazeBurnerHeatable(BlazeBurnerBlockEntity burner) implements ExoflameHeatable {
		@Override
		public boolean canSmelt() {
			return burner.isValidBlockAbove()
					|| burner.getLevel().getBlockState(burner.getBlockPos().above()).is(ExoflameBlockEntity.BLAZE_BURNER_TARGET);
		}

		@Override
		public int getBurnTime() {
			FuelType fuel = burner.getActiveFuel();
			int time = burner.getRemainingBurnTime();
			boolean superHeat = ExoflameBlockEntity.isTickingFlowerSuperHeating();
			if (superHeat && fuel.ordinal() < FuelType.SPECIAL.ordinal()) {
				return 0;
			}
			if (!superHeat && fuel == FuelType.SPECIAL) {
				time += SPECIAL_FUEL_BONUS;
			}
			return time;
		}

		@Override
		public void boostBurnTime() {
			FuelType target = ExoflameBlockEntity.isTickingFlowerSuperHeating() ? FuelType.SPECIAL : FuelType.NORMAL;
			try {
				if (burner.getActiveFuel().ordinal() < target.ordinal()) {
					activeFuel.set(burner, target);
					burner.updateBlockState();
				}
				remainingBurnTime.setInt(burner, burner.getRemainingBurnTime() + BOOST_TICKS);
			} catch (IllegalAccessException ex) {
				throw new IllegalStateException(ex);
			}
		}

		@Override
		public void boostCookTime() {}
	}
}
