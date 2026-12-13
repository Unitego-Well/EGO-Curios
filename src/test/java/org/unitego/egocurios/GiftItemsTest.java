package org.unitego.egocurios;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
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
import org.unitego.seedoflight.api.combat.EquipmentDamageEvent;
import org.unitego.seedoflight.api.combat.ResourceDamageEvent;
import org.unitego.seedoflight.api.containment.FacilityService.Assignment;
import org.unitego.seedoflight.api.containment.GatherWorkRewardsEvent;
import org.unitego.seedoflight.api.containment.WorkModifiersEvent;
import org.unitego.seedoflight.api.transform.LcTransform;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GiftItemsTest {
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
