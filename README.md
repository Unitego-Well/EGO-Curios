# EGO-Curios

Mod ID `ego_curios`。Minecraft 26.1.2、NeoForge 26.1.2.130、JDK 25。依赖 SeedOfLight 0.1.3（同级源码或 Maven Local）与第三方 Curios 15.0.0。`./gradlew classes test` 校验独立注册，开发入口为 `runClient` 和 `runServer`。

独立注册 72 个饰品，保留原 ID、槽位、基础属性和末影面具标记。通过 `GatherWorkRewardsEvent` 提供礼物规则，未安装档案提供者时不生成内置奖励。魔弹联动只在装备模块存在、当前物品为魔弹武器且已佩戴魔弹饰品时生效一次，不导入装备模块实现。

与旧整合项目同装时复用原物品注册。其余专属效果、穿戴渲染和动画仍在迁移中。

独立模式在创造栏的工具与实用物品中提供饰品。60 个缺少原图的条目暂用紫水晶碎片图标。可在联调仓执行 `./gradlew -PindependentMods=true -PpairEquipment=true :EGO-Curios:test`，仅测试运行时加载装备，验证无旧宿主时魔弹加成生效一次。
