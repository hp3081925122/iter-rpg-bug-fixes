# Iter RPG Bug Fixes

面向 **Iter RPG**（`0.7.9a` / `mods.toml 0.7.9`，Minecraft `1.20.1` Forge）的专项漏洞修复、兼容性加固与性能优化补丁模组。

## 目录结构
- `1201-forge-iterrpgbugfix/` — Minecraft 1.20.1 Forge 补丁工程（435 个 Mixin、88 份数据包覆写、17 份 TOP 客户端覆盖资源包文件、8 项服务端 GameTest）
- `curseforge/` — CurseForge 发布说明、400×400 图标与发布记录
- `扫描与修复记录.md` — 全库 1,465 类分批深度审计、四平台社区反馈真伪核查、`MCR-01` ~ `MCR-59` 终审对照表及双端实机验收记录

## 构建与校验
```powershell
cd 1201-forge-iterrpgbugfix
.\gradlew.bat compileJava runGameTestServer --console=plain
```
