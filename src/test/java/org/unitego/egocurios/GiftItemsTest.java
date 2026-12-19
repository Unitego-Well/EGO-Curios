package org.unitego.egocurios;

import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.component.CustomData;
import org.unitego.seedoflight.api.combat.EquipmentComponents;
import org.unitego.seedoflight.api.virtue.VirtueRequirements;
import org.unitego.seedoflight.api.virtue.VirtueType;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import top.theillusivec4.curios.api.SlotContext;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.unitego.seedoflight.api.combat.CombatAttachments;
import org.unitego.seedoflight.api.combat.CombatAttributes;
import org.unitego.seedoflight.api.combat.CombatResources;
import org.unitego.seedoflight.api.combat.EquipmentDamageEvent;
import org.unitego.seedoflight.api.containment.WorkRisk.Channel;
import org.unitego.seedoflight.api.combat.ResourceDamageEvent;
import org.unitego.seedoflight.api.containment.FacilityService.Assignment;
import org.unitego.seedoflight.api.containment.GatherWorkRewardsEvent;
import org.unitego.seedoflight.api.containment.WorkModifiersEvent;
import org.unitego.seedoflight.api.transform.LcTransform;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GiftItemsTest {
	@Test void daCapoNeedsAnActiveSuitAndCurrentVirtueRating() {
		var wearer = mock(LivingEntity.class);
		var inventory = mock(ICuriosItemHandler.class);
		when(inventory.getWearer()).thenReturn(wearer);
		when(inventory.isEquipped(GiftItems.DA_CAPO.get())).thenReturn(true);
		var spirit = ResourceDamageEvent.Resource.SPIRIT;
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			assertEquals(3, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 10, 3)).damage());
			if (!ModList.get().isLoaded("ego_equipment")) return;
			var item = BuiltInRegistries.ITEM.getOptional(Identifier.parse("lobecorp:da_capo_suit")).orElseThrow();
			var suit = new ItemStack(Holder.direct(item, DataComponentMap.EMPTY));
			var requirement = VirtueRequirements.fromLegacy(2, 0, 0, 0, 0);
			var encoded = VirtueRequirements.CODEC.encodeStart(NbtOps.INSTANCE, requirement).getOrThrow();
			suit.set(EquipmentComponents.REQUIREMENTS.get(), CustomData.of(encoded.asCompound().orElseThrow()));
			var points = new AttributeInstance(VirtueType.FORTITUDE.attribute(), ignored -> {});
			when(wearer.getAttribute(VirtueType.FORTITUDE.attribute())).thenReturn(points);
			var slot = mock(ICurioStacksHandler.class);
			var stacks = mock(IDynamicStackHandler.class);
			var active = NonNullList.withSize(1, true);
			when(inventory.getStacksHandler("ego_curios_suit")).thenReturn(Optional.of(slot));
			when(slot.getActiveStates()).thenReturn(active);
			when(slot.getStacks()).thenReturn(stacks);
			when(stacks.getSlots()).thenReturn(1);
			when(stacks.getStackInSlot(0)).thenReturn(suit);
			points.setBaseValue(30);
			assertEquals(-3, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 10, 3)).damage());
			points.setBaseValue(29);
			assertEquals(3, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 10, 3)).damage());
			points.setBaseValue(30);
			active.set(0, false);
			assertEquals(3, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, 10, 3)).damage());
		}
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
		var slot = new SlotContext("necklace", wearer, 0, false, true);
		var cosmetic = new SlotContext("necklace", wearer, 0, true, true);
		var item = GiftItems.GALAXY.get();
		var original = new ItemStack(Holder.direct(item, DataComponentMap.EMPTY));
		var replacement = new ItemStack(Holder.direct(item, DataComponentMap.EMPTY));
		for (int tick = 0; tick < 99; tick++) item.curioTick(slot, original);
		for (int tick = 0; tick < 99; tick++) item.curioTick(slot, replacement);
		item.curioTick(cosmetic, replacement);
		verify(wearer, never()).heal(anyFloat());
		item.curioTick(slot, replacement);
		for (int tick = 0; tick < 99; tick++) item.curioTick(slot, replacement);
		item.onUnequip(slot, ItemStack.EMPTY, replacement);
		for (int tick = 0; tick < 99; tick++) item.curioTick(slot, replacement);
		when(wearer.getHealth()).thenReturn(20F, 10F);
		item.curioTick(slot, replacement);
		item.curioTick(slot, replacement);
		verify(wearer).heal(1F);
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
		var inventory = mock(ICuriosItemHandler.class);
		when(inventory.isEquipped(GiftItems.DISCORD.get())).thenReturn(true);
		var spirit = ResourceDamageEvent.Resource.SPIRIT;
		var soul = ResourceDamageEvent.Resource.SOUL;
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			assertEquals(0, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, -10, 9)).damage());
			assertEquals(10, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, -10, 10)).damage());
			state.putBoolean("panic_broken", true);
			assertEquals(1, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, spirit, -10, 1)).damage());
			assertEquals(5, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, soul, 5, 5)).damage());
			assertEquals(0, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, soul, 5, 4)).damage());
			verify(random, times(2)).nextFloat();
		}
	}

	@Test void harmonyRefundIsBasedOnClampedLossEvenBelowZero() {
		var wearer = mock(LivingEntity.class);
		var inventory = mock(ICuriosItemHandler.class);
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
		when(inventory.isEquipped(GiftItems.HARMONY.get())).thenReturn(true);
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			data.putFloat("containment:rationality", -15);
			CombatResources.resolve(wearer, Map.of(Channel.SPIRIT, 100F));
			assertEquals(-19, CombatResources.balance(wearer, ResourceDamageEvent.Resource.SPIRIT));
			verify(wearer).setData(GiftEffects.HARMONY_UNTIL, 60L);
			when(wearer.getExistingDataOrNull(GiftEffects.HARMONY_UNTIL)).thenReturn(60L);
			var slot = new SlotContext("necklace", wearer, 0, false, true);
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

	@Test
	void workAndSpiritEffectsRequireTheMatchingContextWithoutContainment() {
		var wearer = mock(LivingEntity.class);
		when(wearer.getMainHandItem()).thenReturn(ItemStack.EMPTY);
		var inventory = mock(ICuriosItemHandler.class);
		var job = new Assignment(UUID.randomUUID(), UUID.randomUUID(), 1, Identifier.parse("lobecorp:happy_teddy_bear"), Identifier.parse("lobecorp:instinct"));
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			var bear = GiftItems.BEAR.get();
			var gold = GiftItems.GOLD.get();
			var grinder = GiftItems.GRINDER.get();
			var syrinx = GiftItems.SYRINX.get();
			when(inventory.isEquipped(bear)).thenReturn(true);
			when(inventory.isEquipped(gold)).thenReturn(true);
			when(inventory.isEquipped(grinder)).thenReturn(true);
			when(inventory.isEquipped(syrinx)).thenReturn(true);
			var stats = NeoForge.EVENT_BUS.post(new WorkModifiersEvent(wearer, job));
			assertEquals(16, stats.success());
			assertEquals(0, stats.speed());
			assertEquals(9.5F, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, ResourceDamageEvent.Resource.SPIRIT, 20, 10)).damage());
			assertEquals(10F, NeoForge.EVENT_BUS.post(new ResourceDamageEvent(wearer, ResourceDamageEvent.Resource.SOUL, 20, 10)).damage());
			assertThrows(IllegalArgumentException.class, () -> stats.add(Double.NaN, 0));
		}
	}

	@Test
	void bonusRequiresBothProvidersAndTheEquippedGiftWithoutLegacyHost() {
		var wearer = mock(LivingEntity.class);
		var inventory = mock(ICuriosItemHandler.class);
		var items = BuiltInRegistries.ITEM;
		var charm = items.getOptional(Identifier.parse("lobecorp:magic_bullet_curios")).orElseThrow();
		var weapon = items.getOptional(Identifier.parse("lobecorp:magic_bullet_weapon"));
		var held = new ItemStack(Holder.direct(weapon.orElse(Items.STICK), DataComponentMap.EMPTY));
		try (var api = mockStatic(CuriosApi.class)) {
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.empty());
			assertEquals(10, EquipmentDamageEvent.apply(wearer, held, 10));
			api.when(() -> CuriosApi.getCuriosInventory(wearer)).thenReturn(Optional.of(inventory));
			assertEquals(10, EquipmentDamageEvent.apply(wearer, held, 10));
			var gift = new ItemStack(Holder.direct(charm, DataComponentMap.EMPTY));
			when(inventory.isEquipped(ArgumentMatchers.<Predicate<ItemStack>>any())).thenAnswer(call -> {
				Predicate<ItemStack> predicate = call.getArgument(0);
				return predicate.test(gift);
			});
			assertEquals(weapon.isPresent() ? 13 : 10, EquipmentDamageEvent.apply(wearer, held, 10));
			var other = new ItemStack(Holder.direct(Items.IRON_SWORD, DataComponentMap.EMPTY));
			assertEquals(10, EquipmentDamageEvent.apply(wearer, other, 10));
			assertEquals(10, EquipmentDamageEvent.apply(wearer, ItemStack.EMPTY, 10));
		}
	}
}
