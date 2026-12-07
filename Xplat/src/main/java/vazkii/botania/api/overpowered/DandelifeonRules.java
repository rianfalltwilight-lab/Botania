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
package vazkii.botania.api.overpowered;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.xplat.OverpoweredConfig;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * Game of Life rules of the Dandelifeon. By default they come from the config ({@code ruleLifeGameNew} and
 * {@code ruleLifeGameKeep}, bitsets of neighbor counts); setting {@link #NEW} or {@link #KEEP} overrides them, e.g.
 * from
 * KubeJS:
 *
 * <pre>
 * let API = Java.loadClass('vazkii.botania.api.overpowered.DandelifeonRules')
 * API.NEW = API.GenFromNums(1, 3, 5)
 * API.KEEP = x => x >= 1 &amp;&amp; x <= 5
 * </pre>
 */
public final class DandelifeonRules {
	/** Overrides the config rule for creating a cell; null uses the config. */
	@Nullable
	public static RuleFunc NEW = null;
	/** Overrides the config rule for keeping a cell alive; null uses the config. */
	@Nullable
	public static RuleFunc KEEP = null;

	private DandelifeonRules() {}

	public static boolean checkRuleNew(int neighbors) {
		RuleFunc rule = NEW;
		return rule != null ? rule.apply(neighbors) : bitSet(OverpoweredConfig.get().ruleLifeGameNew(), neighbors);
	}

	public static boolean checkRuleKeep(int neighbors) {
		RuleFunc rule = KEEP;
		return rule != null ? rule.apply(neighbors) : bitSet(OverpoweredConfig.get().ruleLifeGameKeep(), neighbors);
	}

	private static boolean bitSet(int bitset, int n) {
		return n >= 0 && n < 31 && (bitset >> n & 1) == 1;
	}

	public static RuleFunc GenFromNums(Integer... targets) {
		Set<Integer> targetSet = new HashSet<>(List.of(targets));
		return targetSet::contains;
	}

	public static RuleFunc GenFromBitset(int bitset) {
		return n -> bitSet(bitset, n);
	}

	public interface RuleFunc extends Function<Integer, Boolean> {
	}
}
