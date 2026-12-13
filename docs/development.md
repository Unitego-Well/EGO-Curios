# 开发与配对测试

[返回模组首页](../README.md)

Mod ID `ego_curios`。Minecraft 26.1.2、NeoForge 26.1.2.130、JDK 25。依赖 SeedOfLight（同级源码或 Maven Local）、Curios 和 GeckoLib 5.5.3。光之种与 Curios 版本见 [gradle.properties](../gradle.properties)。`./gradlew classes test` 校验独立注册，开发入口为 `runClient` 和 `runServer`。

## 魔弹回归

在联调仓执行 `./gradlew -PindependentMods=true -PpairEquipment=true :EGO-Curios:test`，仅测试运行时加载装备，验证无旧宿主时魔弹加成生效一次。

魔弹结算使用 Curios 不带缓存键的谓词查询，避免同一游戏刻更换饰品后仍沿用旧值。完整组合的隔离客户端回归固定检查原值 21、佩戴后 24、卸下后 21。
