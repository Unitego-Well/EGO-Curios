# EGO-Curios

Mod ID `ego_curios`。Minecraft 26.1.2、NeoForge 26.1.2.130、JDK 25。依赖 SeedOfLight 0.1.4（同级源码或 Maven Local）、Curios 15.0.0 和 GeckoLib 5.5.3。`./gradlew classes test` 校验独立注册，开发入口为 `runClient` 和 `runServer`。

独立注册 72 个饰品，保留原 ID、槽位、基础属性和末影面具标记。通过 `GatherWorkRewardsEvent` 提供礼物规则，未安装档案提供者时不生成内置奖励。魔弹联动只在装备模块存在、当前物品为魔弹武器且已佩戴魔弹饰品时生效一次，不导入装备模块实现。穿戴渲染另需 GeckoLib 5.5.3，使用魔弹、以爱与恨之名、失乐园和理解背部饰品的原模型。

独立模式实现工作类型和物种加成、精神减伤与返还、非致命伤规避、周期治疗、治疗增幅和背部唯一槽限制。装备条件通过可选注册 ID 解析，不加载装备实现类。与旧整合项目同装时复用原物品及其效果，避免双重结算。背部虚拟实体及部分穿戴表现仍在旧工程。

独立模式在创造栏的工具与实用物品中提供饰品。60 个缺少原图的条目暂用紫水晶碎片图标。可在联调仓执行 `./gradlew -PindependentMods=true -PpairEquipment=true :EGO-Curios:test`，仅测试运行时加载装备，验证无旧宿主时魔弹加成生效一次。
