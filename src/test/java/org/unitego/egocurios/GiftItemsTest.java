package org.unitego.egocurios;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import org.junit.jupiter.api.Test;
import org.unitego.seedoflight.api.combat.EquipmentDamageEvent;
import org.unitego.seedoflight.api.containment.GatherWorkRewardsEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GiftItemsTest {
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
			when(inventory.isEquipped(charm)).thenReturn(true);
			assertEquals(weapon.isPresent() ? 13 : 10, EquipmentDamageEvent.apply(wearer, held, 10));
			var other = new ItemStack(Holder.direct(Items.IRON_SWORD, DataComponentMap.EMPTY));
			assertEquals(10, EquipmentDamageEvent.apply(wearer, other, 10));
			assertEquals(10, EquipmentDamageEvent.apply(wearer, ItemStack.EMPTY, 10));
		}
	}
}
