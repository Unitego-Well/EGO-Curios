# EGO-Curios

Mod ID `ego_curios`。Minecraft 26.1.2、NeoForge 26.1.2.130、JDK 25。依赖 SeedOfLight 0.1.0（同级源码或 Maven Local）与第三方 Curios 15.0.0。`./gradlew classes test` 校验独立注册，开发入口为 `runClient` 和 `runServer`。

独立注册 72 个饰品，保留原 ID、槽位、基础属性和末影面具标记。通过 `GatherWorkRewardsEvent` 提供礼物规则，未安装档案提供者时不生成内置奖励。魔弹联动只在装备模块存在、当前物品为魔弹武器且已佩戴魔弹饰品时生效一次，不导入装备模块实现。

与旧整合项目同装时复用原物品注册。其余专属效果、穿戴渲染和动画仍在迁移中。
