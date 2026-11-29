**Iter RPG Bug Fixes** is a non-invasive bug-fix, anti-dupe, and performance addon for **Iter RPG**, fixing dedicated server crashes, 0-cost trading dupes, dungeon lag, combat/stat bugs, and broken assets while preserving original gameplay.

## What It Fixes
- **Crashes, Network & Recall**: Fixes dedicated server crashes across 44+ procedures and renderers, startup concurrency races, delayed-task leaks, heavy player-variable packet storms, and broken cross-dimension Recall transfers.
- **Anti-Dupe & Bag Security**: Moves Dwarf Trading and Coin Pouch purchases to atomic server-side transactions (blocking 0-coin duping), restricts Mob Placer GUIs to Creative OPs, and fixes Nether Bundle / portable bag NBT wiping, lag spikes, and anvil crashes.
- **Maps, Tools, Blocks & Dungeons**: Adds map colors to 112 invisible blocks, replaces hardcoded tool checks across 85 blocks with standard tags for modular tools, stops idle block chunk-remesh storms, and prevents dungeon overlap, infinite respawning, and login chunk freezes.
- **Combat, Rings, Entities & Loot**: Fixes armor damage-reflection crashes, Curios ring modifier loss/crashes, DEX/Rigour/elemental skill bugs, broken anvil enchantments, Star Worm lag/multi-drops, oversized tracking ranges, and broken Curios tags, recipes, and boss loot tables.
- **Rendering & Resources**: Caches 16 per-frame entity/armor model builds, fixes GeckoLib animation swallowing and HUD OpenGL/empty-stack leaks, caches GUI previews, and bundles a built-in resource pack fixing broken models, blockstates, trades, and translations.

All major fix modules can be toggled in `iterrpgbugfix-common.toml` and `iterrpgbugfix-client.toml`.  
Source Code: https://github.com/hp3081925122/iter-rpg-bug-fixes

---

**Iter RPG Bug Fixes（Iter RPG 漏洞修复）** 是面向 **Iter RPG** 的非侵入式漏洞修复、防刷物与性能优化补丁模组，在保留原版玩法与视觉表现的前提下修复专服崩溃、0 元购刷物、地牢卡顿、战斗/属性缺陷与损坏资源。

## 修复内容
- **崩服、发包风暴与回城传送**：修复 44+ 处过程与渲染器引发的专服崩溃、启动并发竞态、延迟队列泄漏与高频玩家变量发包风暴，并将异常的跨维回城改为安全传送。
- **防刷物与便携背包安全**：将矮人交易与钱币袋扣费改为服务端原子事务（封堵 0 硬币无限刷物），限制生物放置器仅限创造 OP 使用，并修复下界包裹与便携背包丢 NBT、卡服与铁砧崩溃。
- **地图、工具、方块与地牢生成**：为 112 个隐形方块补齐地图色，85 个方块改用标准标签兼容模块化工具，消除闲置方块区块重绘风暴，并修复地牢无限叠刷、越界报错与首次进服冻服。
- **战斗、饰品、实体与战利品**：修复护甲反伤递归崩服、Curios 戒指重登丢属性、四维属性与元素技能失效、附魔无法上铁砧、星虫卡顿/多倍掉落、异常追踪半径及损坏的饰品标签/配方/Boss 掉落。
- **渲染优化与内置资源包**：缓存 16 处每帧重建的实体/盔甲模型，修复 GeckoLib 吞动画与 HUD 状态/空栈污染，缓存界面预览实体，并通过内置资源包修复全部损坏模型、方块状态与翻译缺失。

所有主要修复模块均可在 `iterrpgbugfix-common.toml` 与 `iterrpgbugfix-client.toml` 中独立开关。  
源码仓库：https://github.com/hp3081925122/iter-rpg-bug-fixes
