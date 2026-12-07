# Botania Overpowered 整合说明

- 日期：2026-12-07
- 分支：`dev/overpowered`（基于 `scex/456-20260822`）
- 来源：[YukkuriC/BotaniaOverpowered](https://github.com/YukkuriC/BotaniaOverpowered)（MIT 许可证，1.20.1、Botania 1.20.1-454）
- 方式：直接修改 Botania 源码，不使用 mixin。许可声明见仓库根目录的 `ALTERNATE_LICENSES.txt`（也会打进 jar）。

## 配置

- 配置文件是单独的 `config/botania-overpowered.toml`（NeoForge 通用配置，服务端和客户端各一份），共 35 项。
- 每个功能都可以单独关闭，默认值与原模组一致：除"红线常显"外全部开启。
- 配置文件加载之前，或者在 Fabric 上（没有配置文件），一律按默认值处理。

## 已整合的功能

| 分组 | 功能 | 配置项 |
| --- | --- | --- |
| 产能花 | Dandelifeon：消耗中心细胞时不清空其他细胞；生命游戏规则可配置（位集），也可以通过 `vazkii.botania.api.overpowered.DandelifeonRules` 用 KubeJS 覆盖 | `skipDandelifeonClearBoard`、`ruleLifeGameNew`、`ruleLifeGameKeep` |
| 产能花 | Entropinnyum：接受刷 TNT 机的 TNT、接受液体中爆炸的 TNT | `skipEntropinnyumDuperCheck`、`enableEntropinnyumUnderwater` |
| 产能花 | Narslimmus：接受所有史莱姆，不限史莱姆区块自然生成 | `skipNarslimmusNaturalCheck` |
| 产能花 | Endoflame：燃料立即换成魔力、容量扩大到能装下大燃料、取消 32000 tick 上限 | `instantBurnFuel`、`extraCapacityForFuel`、`breaksMaxBurningTimeLimit` |
| 产能花 | Thermalily / Hydroangeas：冷却期间不再寻找并消耗液体 | `enablesPassiveThermalily` |
| 功能花 | Exoflame：加热 Create 的烈焰人燃烧室；站在超热土壤上时超级加热 | `heatsBlazeBurner`、`enchantedSoilEnablesSuperHeat` |
| 魔力设备 | 魔力塔泵：魔力塔放在魔力容器上（中间可以叠多个魔力塔），用森林法杖绑定到另一个容器后，就从下方容器往绑定的容器输送魔力 | `enablesManaPylonPump`、`pylonPumpMaxRange`、`pylonPumpSpeed`、`pylonPumpLossRatio`、`enablesPylonPumpFx`、`pylonPumpFxStrength` |
| 魔力设备 | 魔力附魔台：可以附魔书；附魔物品也能当附魔来源；一次取走来源上的全部附魔；允许冲突附魔；拆掉附魔台时把附魔拆成单独的附魔书 | `enchantBooks`、`treatEnchantedItemAsBook`、`acceptsAllInsideBook`、`ignoresCompatibleCheck`、`doFinalEnchantmentSplit` |
| 魔力设备 | 魔力力场：每 tick 最大输出 × 倍率（默认 100） | `multiplyFEGeneratorOutput` |
| 盖亚 | 取消单次 32 伤害上限、召唤阶段受击缩短等待时间、假玩家可以参战并拿到奖励 | `removesDamageCap`、`decreasesInvulTimeByAttacking`、`allowsFakePlayer` |
| 武器 | 泰拉之刃光束、雷鸣者闪电链、星辰召唤者的星星：继承剑的伤害和火焰附加；星星不再打物品展示框等非生物 | `terraBladeBeamInheritsItemDamage`、`chainLightningInheritsItemDamage`、`fallingStarInheritsItemDamage`、`fallingStarSkipsNonLiving` |
| 显示 | 物品提示显示精确魔力；按住 Shift 时法杖 HUD 显示精确魔力；红线常显 | `showManaAmount`、`keepRedString` |
| Mekanism | MekaSuit 当魔力来源；MekaSuit 头盔可以合成远古意志，全套 MekaSuit 算作泰拉钢套装 | `mekasuitConversionRatio`、`mekasuitHelmetAcceptsAncientWill` |

## 和原模组不同的地方

- **API 位置**：`DandelifeonRules` 改为 `vazkii.botania.api.overpowered.DandelifeonRules`，原来的 KubeJS 脚本只需要改类路径。规则每次从配置读取，改配置后不用重启。
- **Endoflame**：
  - 扩容只扩到"刚好装下这份燃料的全部产出"。原模组按原始燃料时间 ×1.5 计算，而且容量只增不减。
  - 立即燃烧结束后会把"正在产能"的方块状态复原。原模组会一直停在产能状态。
- **Thermalily**：冷却期间只跳过寻找液体，产能结束后的状态切换照常进行。原模组的 mixin 会让花一直显示在产能状态。
- **附魔台**：用法杖启动时，按同样的来源规则检查附近有没有能用的附魔。原模组是直接跳过检查。
- **盖亚**：
  - 假玩家只认"非旁观者的 Player"。原模组对任何实体（包括不在线玩家的 `null`）都返回 true，有出错风险。
  - 召唤阶段受击缩短的时间不会变成负数，补刷的怪物波次遵守原有的刷怪时间窗口。
- **魔力力场**：顺带修了 NeoForge 上"查询的是自己而不是邻居方块"的 bug。这个 bug 导致力场从来输不出能量，不修的话倍率没有意义。
- **Exoflame 超级加热**：Botania 1.21 没有附魔土了，改为判断花下方的方块是否在标签 `botania:exoflame_superheat_soil` 里，默认包含 ExtraBotany 的蕴魔土（`extrabotany:enchanted_soil`，可选，没装 ExtraBotany 时不报错）。
- **燃烧室目标标签**：从 `botania_overpowered:blazeburner_target` 改名为 `botania:blaze_burner_target`，默认可选地包含 Create Diesel Generators 的蒸馏塔。
- **Mekanism**：
  - 不再 mixin 进 Mekanism。改为在 Botania 自己的远古意志配方、泰拉钢套装判定、提示文本和头盔渲染层里留了钩子，由 Mekanism 集成填入。
  - MekaSuit 头盔上的远古意志模型，使用 Botania 原有头盔层的位置，可能和原模组的位置略有不同。
  - 和原模组一样，MekaSuit 要放在背包里才算魔力来源，穿在身上不算（Botania 只扫描背包和副手）。
  - 能量换算按 Mekanism 默认的 1 FE = 2.5 J 固定计算。
- **未覆盖**：MythicBotany 的精灵钢剑有自己的光束逻辑，"光束继承伤害"对它不生效。原模组是单独 mixin 进去的，需要另外改 MythicBotany。

## 编译依赖

- 只在编译时依赖，运行时都是可选的：
  - Create `6.0.10+mc1.21.1` 和 Ponder `1.0.82+mc1.21.1`，与生产环境一致；
  - Mekanism `1.21.1-10.7.16.82`，生产环境的版本还没有确认。
- Create 燃烧室的 `activeFuel`、`remainingBurnTime` 没有 setter，通过反射设置。反射失败会记录一次错误，然后自动关闭这项联动。

## 验证情况

- `spotlessCheck`、PMD 通过，`Xplat`、`NeoForge`、`Fabric` 三个模块编译通过，已经打出 jar。
- **尚未在游戏里测试。**
