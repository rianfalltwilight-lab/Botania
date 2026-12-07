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
package vazkii.botania.common.helper;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Overpowered: lets projectiles and chain attacks of swords deal the damage of the sword that caused them.
 */
public final class OverpoweredWeaponHelper {
	private OverpoweredWeaponHelper() {}

	/** The attacker's attack damage against {@code target}, including enchantments of the held weapon. */
	public static float attackDamage(LivingEntity attacker, Entity target, DamageSource source) {
		float base = (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
		if (attacker.level() instanceof ServerLevel level) {
			return EnchantmentHelper.modifyDamage(level, attacker.getMainHandItem(), target, source, base);
		}
		return base;
	}

	/** Hurts {@code target}, setting it on fire first if the attacker's weapon has Fire Aspect. */
	public static boolean hurtWithWeapon(LivingEntity attacker, Entity target, DamageSource source, float damage) {
		boolean ignited = false;
		if (!target.isOnFire() && hasFireAspect(attacker)) {
			target.igniteForSeconds(1);
			ignited = true;
		}
		boolean hurt = target.hurt(source, damage);
		if (!hurt && ignited) {
			target.clearFire();
		}
		return hurt;
	}

	private static boolean hasFireAspect(LivingEntity attacker) {
		return attacker.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
				.getHolder(Enchantments.FIRE_ASPECT)
				.map(fireAspect -> EnchantmentHelper.getEnchantmentLevel(fireAspect, attacker) > 0)
				.orElse(false);
	}
}
