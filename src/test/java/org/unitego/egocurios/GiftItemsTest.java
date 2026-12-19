package org.unitego.egocurios;

import com.geckolib.animatable.GeoItem;
import com.google.gson.JsonParser;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.junit.jupiter.api.Test;
import org.unitego.seedoflight.api.combat.CombatAttachments;
import org.unitego.seedoflight.api.combat.CombatAttributes;
import org.unitego.seedoflight.api.combat.CombatResources;
import org.unitego.seedoflight.api.combat.EquipmentComponents;
import org.unitego.seedoflight.api.combat.EquipmentDamageEvent;
import org.unitego.seedoflight.api.combat.ResourceDamageEvent;
import org.unitego.seedoflight.api.containment.FacilityService.Assignment;
import org.unitego.seedoflight.api.containment.GatherWorkRewardsEvent;
import org.unitego.seedoflight.api.containment.WorkModifiersEvent;
import org.unitego.seedoflight.api.containment.WorkRisk.Channel;
import org.unitego.seedoflight.api.transform.LcTransform;
import org.unitego.seedoflight.api.virtue.VirtueRequirements;
import org.unitego.seedoflight.api.virtue.VirtueType;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.common.capability.CurioInventory;
import top.theillusivec4.curios.common.capability.CurioInventoryCapability;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;
import top.theillusivec4.curios.impl.CuriosRegistry;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GiftItemsTest {
	private static ItemStack stack(Item item) {
		return new ItemStack(Holder.direct(item, DataComponentMap.EMPTY));
	}

	private static ItemStack equipment(String path) {
		return stack(BuiltInRegistries.ITEM.getOptional(Identifier.parse("lobecorp:" + path)).orElseThrow());
	}

	// 保留 Curios 的实际缓存、功能槽和外观槽，测试期间游戏时间固定。
	private static ICuriosItemHandler inventory(LivingEntity wearer, String... identifiers) {
		var data = new CurioInventory(wearer);
		when(wearer.getData(CuriosRegistry.INVENTORY.get())).thenReturn(data);
		for (var identifier : identifiers) {
			data.asMap().put(identifier, new CurioStacksHandler(data, identifier, 1, true, true, true, DropRule.DEFAULT));
		}
		return new CurioInventoryCapability(wearer);
	}

	private static WorkModifiersEvent work(LivingEntity wearer, String species, String workType) {
		var job = new Assignment(UUID.randomUUID(), UUID.randomUUID(), 1,
				Identifier.parse("lobecorp:" + species), Identifier.parse("lobecorp:" + workType));
		return NeoForge.EVENT_BUS.post(new WorkModifiersEvent(wearer, job));
	}

	@Test void daCapoNeedsAnActiveSuitAndCurrentVirtueRating() {
		var wearer = mock(LivingEntity.class);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		var inventory = inventory(wearer, "ego_curios_eye", "ego_curios_suit");
		inventory.setEquippedCurio("ego_curios_eye", 0, stack(GiftItems.DA_CAPO.get()));
		var spirit = ResourceDamageEvent.Resource.SPIRIT;
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			assertEquals(3, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 10, 3)).damage());
			if (!ModList.get().isLoaded("ego_equipment")) return;
			var suit = equipment("da_capo_suit");
			var requirement = VirtueRequirements.fromLegacy(2, 0, 0, 0, 0);
			var encoded = VirtueRequirements.CODEC.encodeStart(NbtOps.INSTANCE, requirement).getOrThrow();
			suit.set(EquipmentComponents.REQUIREMENTS.get(), CustomData.of(encoded.asCompound().orElseThrow()));
			var points = new AttributeInstance(VirtueType.FORTITUDE.attribute(), ignored -> {});
			when(wearer.getAttribute(VirtueType.FORTITUDE.attribute())).thenReturn(points);
			var slot = inventory.getStacksHandler("ego_curios_suit").orElseThrow();
			points.setBaseValue(30);
			slot.getCosmeticStacks().setStackInSlot(0, suit);
			assertEquals(3, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 10, 3)).damage());
			inventory.setEquippedCurio("ego_curios_suit", 0, suit);
			assertEquals(-3, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 10, 3)).damage());
			points.setBaseValue(29);
			assertEquals(3, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 10, 3)).damage());
			points.setBaseValue(30);
			inventory.setSlotActive("ego_curios_suit", 0, false);
			assertEquals(3, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 10, 3)).damage());
		}
	}

	@Test void daCapoCleansOnlyItsLegacyMultiplierOnWearAndRemoval() {
		var wearer = mock(LivingEntity.class);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		var spirit = new AttributeInstance(CombatAttributes.SPIRIT, ignored -> {});
		when(wearer.getAttribute(CombatAttributes.SPIRIT)).thenReturn(spirit);
		var legacy = new AttributeModifier(Identifier.parse("lobecorp:equipment/da_capo_absorption"), -2,
				AttributeModifier.Operation.ADD_VALUE);
		var other = new AttributeModifier(Identifier.parse("other:spirit"), 0.25, AttributeModifier.Operation.ADD_VALUE);
		spirit.addOrUpdateTransientModifier(other);
		spirit.addOrUpdateTransientModifier(legacy);
		var eye = new SlotContext("ego_curios_eye", wearer, 0, false, true);
		var cosmetic = new SlotContext("ego_curios_eye", wearer, 0, true, true);
		var gift = GiftItems.DA_CAPO.get();
		var stack = stack(gift);
		gift.curioTick(cosmetic, stack);
		assertTrue(spirit.hasModifier(legacy.id()));
		gift.curioTick(eye, stack);
		assertFalse(spirit.hasModifier(legacy.id()));
		spirit.addOrUpdateTransientModifier(legacy);
		gift.onUnequip(eye, ItemStack.EMPTY, stack);
		assertFalse(spirit.hasModifier(legacy.id()));
		assertTrue(spirit.hasModifier(other.id()));
	}

	@Test void galaxyRequiresOneHundredInjuredTicksOnTheSameStackAndSlot() {
		var wearer = mock(LivingEntity.class);
		var healing = new HealingTimers();
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		when(wearer.isAlive()).thenReturn(true);
		when(wearer.getMaxHealth()).thenReturn(20F);
		when(wearer.getHealth()).thenReturn(10F);
		when(wearer.getData(GiftEffects.HEALING)).thenReturn(healing);
		when(wearer.getExistingDataOrNull(GiftEffects.HEALING)).thenReturn(healing);
		var slot = new SlotContext("ego_curios_neck", wearer, 0, false, true);
		var secondSlot = new SlotContext("ego_curios_neck", wearer, 1, false, true);
		var cosmetic = new SlotContext("ego_curios_neck", wearer, 0, true, true);
		var item = GiftItems.GALAXY.get();
		var original = new ItemStack(Holder.direct(item, DataComponentMap.EMPTY));
		var replacement = new ItemStack(Holder.direct(item, DataComponentMap.EMPTY));
		var second = stack(item);
		for (int tick = 0; tick < 99; tick++) item.curioTick(slot, original);
		for (int tick = 0; tick < 99; tick++) {
			item.curioTick(slot, replacement);
			item.curioTick(secondSlot, second);
		}
		item.curioTick(cosmetic, replacement);
		verify(wearer, never()).heal(anyFloat());
		item.curioTick(slot, replacement);
		for (int tick = 0; tick < 99; tick++) item.curioTick(slot, replacement);
		item.onUnequip(slot, ItemStack.EMPTY, replacement.copy());
		verify(wearer, never()).removeData(GiftEffects.HEALING);
		item.curioTick(secondSlot, second);
		item.onUnequip(secondSlot, ItemStack.EMPTY, second.copy());
		for (int tick = 0; tick < 99; tick++) item.curioTick(slot, replacement);
		when(wearer.getHealth()).thenReturn(20F, 10F);
		item.curioTick(slot, replacement);
		item.curioTick(slot, replacement);
		verify(wearer, times(2)).heal(1F);
		verify(wearer, times(2)).removeData(GiftEffects.HEALING);
	}

	@Test void changingDimensionsDropsBothBackMotionAndContactState() {
		var player = mock(ServerPlayer.class);
		when(player.level()).thenReturn(mock(ServerLevel.class));
		NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerChangedDimensionEvent(player, Level.OVERWORLD, Level.NETHER));
		verify(player).removeData(BackCompanion.STATE);
		verify(player).removeData(BackCompanion.MOTIONS);
	}

	@Test void discordRollsOnlyAboveThePanicFloorAndBeforeSoulDepletion() {
		var wearer = mock(LivingEntity.class);
		var state = new CompoundTag();
		var random = mock(RandomSource.class);
		when(wearer.getRandom()).thenReturn(random);
		when(wearer.getAttributeValue(CombatAttributes.MAX_RATIONALITY)).thenReturn(20D);
		when(wearer.getExistingDataOrNull(CombatAttachments.BREAK)).thenReturn(state);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		var inventory = inventory(wearer, "ego_curios_headwear");
		inventory.setEquippedCurio("ego_curios_headwear", 0, stack(GiftItems.DISCORD.get()));
		var spirit = ResourceDamageEvent.Resource.SPIRIT;
		var soul = ResourceDamageEvent.Resource.SOUL;
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			assertEquals(0, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, -10, 9)).damage());
			assertEquals(10, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, -10, 10)).damage());
			when(wearer.getAttributeValue(CombatAttributes.MAX_RATIONALITY)).thenReturn(20.3D);
			assertEquals(20.3F, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 0, 20.3F)).damage());
			state.putBoolean("panic_broken", true);
			assertEquals(1, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, -10, 1)).damage());
			assertEquals(5, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, soul, 5, 5)).damage());
			assertEquals(0, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, soul, 5, 4)).damage());
			verify(random, times(2)).nextFloat();
		}
	}

	@Test void harmonyRefundIsBasedOnClampedLossEvenBelowZero() {
		var wearer = mock(LivingEntity.class);
		var inventory = inventory(wearer, "ego_curios_cheek");
		var level = mock(ServerLevel.class);
		var data = new CompoundTag();
		var speed = new AttributeInstance(Attributes.ATTACK_SPEED, ignored -> {});
		var maximum = new AttributeInstance(CombatAttributes.MAX_RATIONALITY, ignored -> {});
		when(wearer.level()).thenReturn(level);
		doReturn(EntityType.COW).when(wearer).getType();
		when(wearer.getMainHandItem()).thenReturn(ItemStack.EMPTY);
		when(wearer.isAlive()).thenReturn(true);
		when(wearer.getPersistentData()).thenReturn(data);
		when(wearer.getAttribute(Attributes.ATTACK_SPEED)).thenReturn(speed);
		when(wearer.getAttribute(CombatAttributes.MAX_RATIONALITY)).thenReturn(maximum);
		when(wearer.getAttributeValue(CombatAttributes.MAX_RATIONALITY)).thenReturn(20D);
		when(wearer.getAttributeValue(CombatAttributes.SPIRIT)).thenReturn(1D);
		inventory.setEquippedCurio("ego_curios_cheek", 0, stack(GiftItems.HARMONY.get()));
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			data.putFloat("containment:rationality", -15);
			CombatResources.resolve(wearer, Map.of(Channel.SPIRIT, 100F));
			assertEquals(-19, CombatResources.balance(wearer, ResourceDamageEvent.Resource.SPIRIT));
			verify(wearer).setData(GiftEffects.HARMONY_UNTIL, 60L);
			when(wearer.getExistingDataOrNull(GiftEffects.HARMONY_UNTIL)).thenReturn(60L);
			var slot = new SlotContext("ego_curios_cheek", wearer, 0, false, true);
			var harmony = GiftItems.HARMONY.get();
			var stack = new ItemStack(Holder.direct(harmony, DataComponentMap.EMPTY));
			when(level.getGameTime()).thenReturn(59L);
			harmony.curioTick(slot, stack);
			assertEquals(speed.getBaseValue() + 0.1, speed.getValue(), 1e-6);
			when(level.getGameTime()).thenReturn(60L);
			harmony.curioTick(slot, stack);
			assertEquals(speed.getBaseValue(), speed.getValue());
			verify(wearer).removeData(GiftEffects.HARMONY_UNTIL);
			CombatResources.restore(wearer, ResourceDamageEvent.Resource.SPIRIT, 4);
			assertEquals(-15, CombatResources.balance(wearer, ResourceDamageEvent.Resource.SPIRIT));
			var weapon = BuiltInRegistries.ITEM.getOptional(Identifier.parse("lobecorp:censored_weapon"));
			if (weapon.isPresent()) {
				var held = new ItemStack(Holder.direct(weapon.get(), DataComponentMap.EMPTY));
				when(wearer.getMainHandItem()).thenReturn(held);
				CombatResources.resolve(wearer, Map.of(Channel.SPIRIT, 100F));
				assertEquals(-17, CombatResources.balance(wearer, ResourceDamageEvent.Resource.SPIRIT));
			}
		}
	}

	@Test void firstPersonBackUsesTheCurrentFunctionalOrCosmeticSlotAndOnlyItsDisplayedStack() {
		var wearer = mock(LivingEntity.class);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		var inventory = inventory(wearer, GiftItems.LEFT_BACK, GiftItems.RIGHT_BACK);
		var stack = stack(GiftItems.BACK.get());
		var cosmetic = inventory.getStacksHandler(GiftItems.RIGHT_BACK).orElseThrow().getCosmeticStacks();
		assertFalse(BackMotion.hasBack(inventory));
		cosmetic.setStackInSlot(0, stack);
		assertTrue(BackMotion.hasBack(inventory));
		cosmetic.setStackInSlot(0, ItemStack.EMPTY);
		assertFalse(BackMotion.hasBack(inventory));
		inventory.setEquippedCurio(GiftItems.LEFT_BACK, 0, stack);
		assertTrue(BackMotion.hasBack(inventory));
		var left = new SlotContext(GiftItems.LEFT_BACK, wearer, 0, false, true);
		var hidden = new SlotContext(GiftItems.LEFT_BACK, wearer, 0, false, false);
		var appearance = new SlotContext(GiftItems.RIGHT_BACK, wearer, 0, true, false);
		assertTrue(BackMotion.visible(new SlotResult(left, stack)));
		assertTrue(BackMotion.visible(new SlotResult(appearance, stack)));
		assertFalse(BackMotion.visible(new SlotResult(hidden, stack)));
		assertFalse(BackMotion.visible(new SlotResult(appearance, stack(GiftItems.PARADISE.get()))));
		assertFalse(BackMotion.visible(new SlotResult(new SlotContext("ego_curios_head", wearer, 0, true, true), stack)));
		inventory.setEquippedCurio(GiftItems.LEFT_BACK, 0, ItemStack.EMPTY);
		assertFalse(BackMotion.hasBack(inventory));
	}

	@Test void wearableSamplingMasksTheOppositeSideAndReusesTheSameAttackAtTheSamePartialTick() {
		var wearer = mock(LivingEntity.class);
		var level = mock(ServerLevel.class);
		when(wearer.level()).thenReturn(level);
		when(wearer.getScale()).thenReturn(1F);
		when(wearer.getPosition(0.5F)).thenReturn(Vec3.ZERO);
		when(level.getGameTime()).thenReturn(12L);
		var back = stack(GiftItems.BACK.get());
		var left = new SlotContext(GiftItems.LEFT_BACK, wearer, 0, false, true);
		var right = new SlotContext(GiftItems.RIGHT_BACK, wearer, 0, true, true);
		var leftIdle = BackMotion.render(back, left, 0.5F);
		var rightIdle = BackMotion.render(back, right, 0.5F);
		for (var height : List.of("upper", "middle", "lower")) {
			// 模型左右命名反向，左槽隐藏名为 left 的三条触手。
			assertEquals(Vec3.ZERO, leftIdle.get("left_" + height + "_tentacle_root").scale());
			assertEquals(Vec3.ZERO, rightIdle.get("right_" + height + "_tentacle_root").scale());
		}
		assertEquals(3, leftIdle.bones().size());
		assertEquals(3, rightIdle.bones().size());
		var motion = new BackMotion(GeoItem.getId(back), 0, 0, 9, UUID.randomUUID());
		when(wearer.getExistingDataOrNull(BackCompanion.MOTIONS)).thenReturn(List.of(motion));
		var attack = BackMotion.render(back, left, 0.5F);
		assertNotEquals(leftIdle, attack);
		assertEquals(attack, BackMotion.render(back, left, 0.5F));
		assertEquals(rightIdle, BackMotion.render(back, right, 0.5F));
		when(level.getGameTime()).thenReturn((long) BackMotion.DURATION);
		assertEquals(leftIdle, BackMotion.render(back, left, 0.5F));
	}

	@Test void backSlotsDoNotShareCooldownOrRepeatAContact() {
		var left = new BackCompanion.Mount(1, true);
		var right = new BackCompanion.Mount(2, false);
		var random = RandomSource.create(83);
		var target = UUID.randomUUID();
		for (int tick = 0; tick < 3; tick++) {
			int index = left.select(tick, random);
			assertTrue(index >= 0);
			assertTrue(BackCompanion.CLIPS.get(left.first + index).startsWith("left_"));
			left.begin(index, tick, 9, target);
			assertNull(left.contact(index, tick + 11));
			assertEquals(target, left.contact(index, tick + 12).target());
			assertEquals(target, left.contact(index, tick + 15).target());
			assertNull(left.contact(index, tick + 16));
			left.hit[index] = true;
			assertNull(left.contact(index, tick + 13));
		}
		assertEquals(-1, left.select(44, random));
		assertTrue(left.select(45, random) >= 0);
		int second = right.select(3, random);
		assertTrue(BackCompanion.CLIPS.get(right.first + second).startsWith("right_"));
		right.begin(second, 3, 9, target);
		assertNull(right.contact(second, 30));
	}

	@Test void backContactAppliesTheResolvedErosionRemainderAsAPlayerSkill() {
		var owner = mock(ServerPlayer.class);
		var level = mock(ServerLevel.class);
		var victim = mock(LivingEntity.class);
		var sources = mock(DamageSources.class);
		var damage = mock(DamageSource.class);
		var key = ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.parse("lobecorp:player_skill_erosion"));
		when(owner.level()).thenReturn(level);
		when(owner.damageSources()).thenReturn(sources);
		when(sources.source(key, owner, owner)).thenReturn(damage);
		when(owner.getAttributeValue(Attributes.ATTACK_DAMAGE)).thenReturn(8D);
		when(victim.level()).thenReturn(level);
		when(victim.getAttributeValue(CombatAttributes.EROSION)).thenReturn(1D);
		when(victim.getAttributeValue(CombatAttributes.EROSION_DEFENSE)).thenReturn(0.5D);
		BackCompanion.hit(owner, victim);
		verify(victim).hurtServer(level, damage, 1.5F);
	}

	@Test void allSixAnimatedTipsReachOnlyInsideTheContactWindow() {
		var root = LcTransform.identity();
		var bounds = AABB.ofSize(new Vec3(0, 1, 2), 0.6, 1.8, 0.6);
		for (int index = 0; index < BackCompanion.CLIPS.size(); index++) {
			var motion = new BackMotion(1, index, 0, 4, UUID.randomUUID());
			assertFalse(motion.touches(11, root, bounds));
			assertTrue(motion.touches(12, root, bounds), () -> motion + " tip=" + motion.tip(12, root, bounds.getCenter()));
			assertFalse(motion.touches(14, root, bounds.move(0, 0, 4)));
			assertFalse(motion.touches(16, root, bounds));
		}
	}

	@Test
	void giftsAreIndependentFromWeaponsAndAbnormalities() {
		var mods = ModList.get();
		assertTrue(mods.isLoaded("seed_of_light"));
		assertFalse(mods.isLoaded("lobecorp"));
		assertEquals(Boolean.getBoolean("ego.pairEquipment"), mods.isLoaded("ego_equipment"));
		assertFalse(mods.isLoaded("ego_abnormalities"));
		assertFalse(mods.isLoaded("containment"));
		var items = BuiltInRegistries.ITEM;
		assertEquals(mods.isLoaded("ego_equipment"), items.getOptional(Identifier.parse("lobecorp:magic_bullet_weapon")).isPresent());
		assertInstanceOf(ICurioItem.class, items.getOptional(Identifier.parse("lobecorp:magic_bullet_curios")).orElseThrow());
		assertEquals(72, items.keySet().stream().filter(id -> id.getNamespace().equals("lobecorp") && id.getPath().endsWith("_curios")).count());
		assertTrue(NeoForge.EVENT_BUS.post(new GatherWorkRewardsEvent()).defaults().isEmpty());
	}

	@Test void workUsesCurrentActiveSlotsForSpeciesAndEveryWorkType() {
		var wearer = mock(LivingEntity.class);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		when(wearer.getMainHandItem()).thenReturn(ItemStack.EMPTY);
		var inventory = inventory(wearer, "ego_curios_head", "ego_curios_eye", "ego_curios_hand");
		var teddy = "happy_teddy_bear";
		var oneSin = "one_sin_and_hundreds_of_good_deeds";
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			var head = inventory.getStacksHandler("ego_curios_head").orElseThrow();
			head.getRenders().set(0, false);
			head.getCosmeticStacks().setStackInSlot(0, stack(GiftItems.BEAR.get()));
			assertEquals(0, work(wearer, teddy, "instinct").success());
			inventory.setEquippedCurio("ego_curios_head", 0, stack(GiftItems.BEAR.get()));
			inventory.setEquippedCurio("ego_curios_hand", 0, stack(GiftItems.GOLD.get()));
			inventory.setEquippedCurio("ego_curios_eye", 0, stack(GiftItems.GRINDER.get()));
			var stats = work(wearer, teddy, "instinct");
			assertEquals(16, stats.success());
			assertEquals(0, stats.speed());
			assertThrows(IllegalArgumentException.class, () -> stats.add(Double.NaN, 0));
			assertEquals(13, work(wearer, teddy, "insight").success());
			assertEquals(3, work(wearer, oneSin, "insight").success());
			inventory.setEquippedCurio("ego_curios_head", 0, stack(GiftItems.PENITENCE.get()));
			inventory.setEquippedCurio("ego_curios_eye", 0, stack(GiftItems.JUSTITIA.get()));
			assertEquals(0, work(wearer, teddy, "insight").success());
			assertEquals(16, work(wearer, oneSin, "repression").success());
			assertEquals(10, work(wearer, oneSin, "attachment").success());
			inventory.setSlotActive("ego_curios_eye", 0, false);
			inventory.setEquippedCurio("ego_curios_head", 0, ItemStack.EMPTY);
			assertEquals(0, work(wearer, oneSin, "repression").success());
		}
	}

	@Test void healingReductionAndNonlethalImmunityFollowSameTickChanges() {
		var wearer = mock(LivingEntity.class);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		when(wearer.getHealth()).thenReturn(10F);
		var random = mock(RandomSource.class);
		when(wearer.getRandom()).thenReturn(random);
		var source = mock(DamageSource.class);
		var inventory = inventory(wearer, "ego_curios_headwear", "ego_curios_cheek");
		var spirit = ResourceDamageEvent.Resource.SPIRIT;
		var soul = ResourceDamageEvent.Resource.SOUL;
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			assertEquals(10, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 20, 10)).damage());
			assertEquals(20, NeoForge.EVENT_BUS.post(new LivingHealEvent(wearer, 20)).getAmount());
			inventory.setEquippedCurio("ego_curios_headwear", 0, stack(GiftItems.SYRINX.get()));
			inventory.setEquippedCurio("ego_curios_cheek", 0, stack(GiftItems.MIMICRY.get()));
			assertEquals(9.5F, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 20, 10)).damage());
			assertEquals(10, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, soul, 20, 10)).damage());
			assertEquals(-10, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 20, -10)).damage());
			assertEquals(21, NeoForge.EVENT_BUS.post(new LivingHealEvent(wearer, 20)).getAmount());
			inventory.setEquippedCurio("ego_curios_headwear", 0, stack(GiftItems.DISCORD.get()));
			inventory.setEquippedCurio("ego_curios_cheek", 0, ItemStack.EMPTY);
			assertEquals(20, NeoForge.EVENT_BUS.post(new LivingHealEvent(wearer, 20)).getAmount());
			var lethal = new LivingDamageEvent.Pre(wearer, new DamageContainer(source, 10));
			assertEquals(10, NeoForge.EVENT_BUS.post(lethal).getNewDamage());
			var survivable = new LivingDamageEvent.Pre(wearer, new DamageContainer(source, 9));
			assertEquals(0, NeoForge.EVENT_BUS.post(survivable).getNewDamage());
			var compensationType = ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.parse("lobecorp:soul_compensation"));
			when(source.is(compensationType)).thenReturn(true);
			var compensation = new LivingDamageEvent.Pre(wearer, new DamageContainer(source, 9));
			assertEquals(9, NeoForge.EVENT_BUS.post(compensation).getNewDamage());
			inventory.setEquippedCurio("ego_curios_headwear", 0, ItemStack.EMPTY);
			assertEquals(10, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 20, 10)).damage());
			verify(random).nextFloat();
		}
	}

	@Test void onlyComprehensionAllowsTwoMatchingFunctionalBackSlots() {
		var wearer = mock(LivingEntity.class);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		var inventory = inventory(wearer, GiftItems.LEFT_BACK, GiftItems.RIGHT_BACK);
		var left = new SlotContext(GiftItems.LEFT_BACK, wearer, 0, false, true);
		var right = new SlotContext(GiftItems.RIGHT_BACK, wearer, 0, false, true);
		var cosmetic = inventory.getStacksHandler(GiftItems.LEFT_BACK).orElseThrow().getCosmeticStacks();
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			for (var holder : List.of(GiftItems.LAMENT, GiftItems.TWILIGHT, GiftItems.PARADISE, GiftItems.BACK)) {
				var gift = holder.get();
				var candidate = stack(gift);
				cosmetic.setStackInSlot(0, stack(gift));
				assertTrue(gift.canEquip(right, candidate));
				inventory.setEquippedCurio(GiftItems.LEFT_BACK, 0, stack(gift));
				assertTrue(gift.canEquip(left, candidate));
				assertEquals(holder == GiftItems.BACK, gift.canEquip(right, candidate));
				inventory.setEquippedCurio(GiftItems.LEFT_BACK, 0, ItemStack.EMPTY);
				assertTrue(gift.canEquip(right, candidate));
			}
		}
	}

	@Test void bonusRequiresBothProvidersAndTheEquippedGiftWithoutLegacyHost() {
		var wearer = mock(LivingEntity.class);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		var inventory = inventory(wearer, "ego_curios_mouth");
		var weapon = BuiltInRegistries.ITEM.getOptional(Identifier.parse("lobecorp:magic_bullet_weapon"));
		var held = stack(weapon.orElse(Items.STICK));
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.empty());
			assertEquals(10, EquipmentDamageEvent.apply(wearer, held, 10));
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			assertEquals(10, EquipmentDamageEvent.apply(wearer, held, 10));
			inventory.setEquippedCurio("ego_curios_mouth", 0, stack(GiftItems.MAGIC.get()));
			assertEquals(weapon.isPresent() ? 13 : 10, EquipmentDamageEvent.apply(wearer, held, 10));
			assertEquals(10, EquipmentDamageEvent.apply(wearer, stack(Items.IRON_SWORD), 10));
			assertEquals(10, EquipmentDamageEvent.apply(wearer, ItemStack.EMPTY, 10));
			inventory.setEquippedCurio("ego_curios_mouth", 0, ItemStack.EMPTY);
			assertEquals(10, EquipmentDamageEvent.apply(wearer, held, 10));
		}
	}

	@Test void pairedWeaponsUseLiveGiftsMainHandCopiesAndTheActiveSuit() {
		if (!ModList.get().isLoaded("ego_equipment")) return;
		var wearer = mock(LivingEntity.class);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		var inventory = inventory(wearer, "ego_curios_eye", "ego_curios_brooch", "ego_curios_headwear", "ego_curios_suit");
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			for (var name : List.of("comprehension_teth_weapon", "comprehension_he_weapon")) {
				var main = equipment(name);
				var offhand = main.copy();
				when(wearer.getMainHandItem()).thenReturn(main);
				when(wearer.getOffhandItem()).thenReturn(offhand);
				assertEquals(100, EquipmentDamageEvent.apply(wearer, main, 100));
				inventory.setEquippedCurio("ego_curios_eye", 0, stack(GiftItems.EYE.get()));
				assertEquals(105, EquipmentDamageEvent.apply(wearer, main, 100), 1e-4);
				assertEquals(105, EquipmentDamageEvent.apply(wearer, main.copy(), 100), 1e-4);
				assertEquals(100, EquipmentDamageEvent.apply(wearer, offhand, 100));
				inventory.setEquippedCurio("ego_curios_eye", 0, ItemStack.EMPTY);
				assertEquals(100, EquipmentDamageEvent.apply(wearer, main, 100));
			}
			var stem = equipment("green_stem_weapon");
			assertEquals(10, EquipmentDamageEvent.apply(wearer, stem, 10));
			inventory.setEquippedCurio("ego_curios_brooch", 0, stack(GiftItems.STEM.get()));
			assertEquals(15, EquipmentDamageEvent.apply(wearer, stem, 10));
			inventory.setEquippedCurio("ego_curios_brooch", 0, ItemStack.EMPTY);
			assertEquals(10, EquipmentDamageEvent.apply(wearer, stem, 10));
			var pink = equipment("pink_weapon");
			inventory.setEquippedCurio("ego_curios_headwear", 0, stack(GiftItems.PINK.get()));
			assertEquals(100, EquipmentDamageEvent.apply(wearer, pink, 100));
			inventory.setEquippedCurio("ego_curios_suit", 0, equipment("pink_suit"));
			assertEquals(115, EquipmentDamageEvent.apply(wearer, pink, 100), 1e-4);
			inventory.setSlotActive("ego_curios_suit", 0, false);
			assertEquals(100, EquipmentDamageEvent.apply(wearer, pink, 100));
			inventory.setSlotActive("ego_curios_suit", 0, true);
			inventory.setEquippedCurio("ego_curios_headwear", 0, ItemStack.EMPTY);
			assertEquals(100, EquipmentDamageEvent.apply(wearer, pink, 100));
		}
	}

	@Test void sanguineAndNoiseUseSeparateTransientModifiersAndIgnoreCosmetics() {
		if (!ModList.get().isLoaded("ego_equipment")) return;
		var wearer = mock(LivingEntity.class);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		var inventory = inventory(wearer, "ego_curios_mouth", "ego_curios_brooch", "ego_curios_suit");
		var speed = new AttributeInstance(Attributes.ATTACK_SPEED, ignored -> {});
		var spirit = new AttributeInstance(CombatAttributes.MAX_RATIONALITY, ignored -> {});
		spirit.setBaseValue(40);
		when(wearer.getAttribute(Attributes.ATTACK_SPEED)).thenReturn(speed);
		when(wearer.getAttribute(CombatAttributes.MAX_RATIONALITY)).thenReturn(spirit);
		var mouth = new SlotContext("ego_curios_mouth", wearer, 0, false, true);
		var brooch = new SlotContext("ego_curios_brooch", wearer, 0, false, true);
		var cosmetic = new SlotContext("ego_curios_brooch", wearer, 0, true, true);
		var sanguine = GiftItems.SANGUINE.get();
		var noise = GiftItems.NOISE.get();
		var mouthStack = stack(sanguine);
		var broochStack = stack(noise);
		var weapon = equipment("sanguine_desire_weapon");
		when(wearer.getMainHandItem()).thenReturn(weapon);
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			assertEquals(0, work(wearer, "happy_teddy_bear", "instinct").speed());
			inventory.setEquippedCurio(mouth.identifier(), 0, mouthStack);
			var penalized = work(wearer, "happy_teddy_bear", "instinct");
			assertEquals(-10, penalized.success());
			assertEquals(-10, penalized.speed());
			inventory.setEquippedCurio("ego_curios_suit", 0, equipment("noise_suit"));
			noise.curioTick(cosmetic, broochStack);
			assertEquals(40, spirit.getValue());
			inventory.setEquippedCurio(brooch.identifier(), 0, broochStack);
			spirit.addOrUpdateTransientModifier(new AttributeModifier(Identifier.parse("lobecorp:equipment/noise_spirit"),
					-0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			for (int tick = 0; tick < 2; tick++) {
				sanguine.curioTick(mouth, mouthStack);
				noise.curioTick(brooch, broochStack);
			}
			noise.onUnequip(cosmetic, ItemStack.EMPTY, broochStack);
			assertEquals(speed.getBaseValue() + 0.2, speed.getValue(), 1e-6);
			assertEquals(30, spirit.getValue());
			when(wearer.getMainHandItem()).thenReturn(ItemStack.EMPTY);
			when(wearer.getOffhandItem()).thenReturn(weapon);
			sanguine.curioTick(mouth, mouthStack);
			assertEquals(0, work(wearer, "happy_teddy_bear", "instinct").success());
			assertEquals(speed.getBaseValue() + 0.1, speed.getValue(), 1e-6);
			inventory.setSlotActive("ego_curios_suit", 0, false);
			noise.curioTick(brooch, broochStack);
			assertEquals(40, spirit.getValue());
			assertEquals(speed.getBaseValue(), speed.getValue());
			inventory.setSlotActive("ego_curios_suit", 0, true);
			noise.curioTick(brooch, broochStack);
			noise.onUnequip(brooch, ItemStack.EMPTY, broochStack);
			assertEquals(40, spirit.getValue());
			assertEquals(speed.getBaseValue(), speed.getValue());
		}
	}

	@Test void allGiftsEnforceTheirSlotTagsAndOnlyFiveFunctionalEyeGiftsMaskEndermen() throws IOException {
		var wearer = mock(LivingEntity.class);
		when(wearer.level()).thenReturn(mock(ServerLevel.class));
		var enderman = mock(EnderMan.class);
		var slots = List.of("headwear", "head", "hindbrain", "eye", "face", "cheek", "mask", "mouth", "neck",
				"brooch", "hand", "glove", "left_back", "right_back");
		var headSlots = Set.of("headwear", "head", "hindbrain", "eye", "face", "cheek", "mask", "mouth");
		var inventory = inventory(wearer, "ego_curios_eye");
		var masks = Set.of(GiftItems.JUSTITIA.get(), GiftItems.SMILE.get(), GiftItems.CENSORED.get(),
				GiftItems.TODAY_IS_EXPRESSION.get(), GiftItems.SOUND_OF_A_STAR.get());
		var gifts = new HashSet<GiftItems.Gift>();
		int entries = 0;
		int modifiers = 0;
		int workGifts = 0;
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			for (var slot : slots) {
				var identifier = "ego_curios_" + slot;
				var functional = new SlotContext(identifier, wearer, 0, false, true);
				var cosmetic = new SlotContext(identifier, wearer, 0, true, true);
				var wrong = new SlotContext("ego_curios_suit", wearer, 0, false, true);
				for (var gift : taggedGifts(identifier)) {
					var stack = stack(gift);
					var id = BuiltInRegistries.ITEM.getKey(gift).toString();
					assertEquals(headSlots.contains(slot) ? EquipmentSlot.HEAD : EquipmentSlot.CHEST, gift.renderSlot(), id);
					assertTrue(gift.canEquip(functional, stack), id);
					assertTrue(gift.canEquip(cosmetic, stack), id);
					assertFalse(gift.canEquip(wrong, stack), id);
					assertEquals(masks.contains(gift), gift.isEnderMask(functional, enderman, stack), id);
					assertFalse(gift.isEnderMask(cosmetic, enderman, stack), id);
					entries++;
					if (!gifts.add(gift)) continue;
					var values = attributes(gift);
					modifiers += values.size();
					if (values.containsKey(CombatAttributes.WORK_SPEED)) workGifts++;
				}
			}
			inventory.setSlotActive("ego_curios_eye", 0, false);
			var inactive = new SlotContext("ego_curios_eye", wearer, 0, false, true);
			for (var mask : masks) assertFalse(mask.isEnderMask(inactive, enderman, stack(mask)));
		}
		assertEquals(76, entries);
		assertEquals(72, gifts.size());
		assertEquals(262, modifiers);
		assertEquals(25, workGifts);
	}

	private List<GiftItems.Gift> taggedGifts(String identifier) throws IOException {
		try (var stream = getClass().getResourceAsStream("/data/curios/tags/item/" + identifier + ".json")) {
			assertNotNull(stream, identifier);
			var tag = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
			return tag.getAsJsonObject().getAsJsonArray("values").asList().stream()
					.map(entry -> Identifier.parse(entry.getAsString()))
					.map(id -> BuiltInRegistries.ITEM.getOptional(id).orElseThrow())
					.map(item -> assertInstanceOf(GiftItems.Gift.class, item)).toList();
		}
	}

	private static Map<Holder<Attribute>, Double> attributes(GiftItems.Gift gift) {
		var values = new HashMap<Holder<Attribute>, Double>();
		for (var entry : gift.getDefaultCurioAttributeModifiers(stack(gift)).modifiers()) {
			var modifier = entry.modifier();
			assertEquals(AttributeModifier.Operation.ADD_VALUE, modifier.operation());
			assertEquals(Identifier.parse("lobecorp:ego_curio"), modifier.id());
			assertNull(values.put(entry.attributeHolder(), modifier.amount()));
		}
		return values;
	}

	@Test void splitJusticeAndTemperanceValuesKeepTheirIndependentScaling() {
		assertEquals(Map.of(Attributes.ATTACK_KNOCKBACK, 0.03, CombatAttributes.WORK_SPEED, 2D),
				attributes(GiftItems.FAINT_AROMA.get()));
		assertEquals(Map.of(CombatAttributes.MAX_RATIONALITY, 5D, Attributes.ATTACK_SPEED, 0.05),
				attributes(GiftItems.PINK.get()));
		assertEquals(Map.of(Attributes.MOVEMENT_SPEED, 0.01, NeoForgeMod.SWIM_SPEED, 0.1),
				attributes(GiftItems.SOUND_OF_A_STAR.get()));
		var adoration = attributes(GiftItems.ADORATION.get());
		assertEquals(-2.5, adoration.get(CombatAttributes.WORK_SUCCESS));
		assertEquals(-5D, adoration.get(CombatAttributes.WORK_SPEED));
	}
}
