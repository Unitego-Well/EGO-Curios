package org.unitego.egocurios;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import org.junit.jupiter.api.Test;
import org.unitego.seedoflight.api.containment.GatherWorkRewardsEvent;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import static org.junit.jupiter.api.Assertions.*;

class GiftItemsTest {
	@Test
	void giftsAreIndependentFromWeaponsAndAbnormalities() {
		var mods = ModList.get();
		assertTrue(mods.isLoaded("seed_of_light"));
		assertFalse(mods.isLoaded("lobecorp"));
		assertFalse(mods.isLoaded("ego_equipment"));
		assertFalse(mods.isLoaded("ego_abnormalities"));
		assertFalse(mods.isLoaded("containment"));
		var items = BuiltInRegistries.ITEM;
		assertTrue(items.getOptional(Identifier.parse("lobecorp:magic_bullet_weapon")).isEmpty());
		assertInstanceOf(ICurioItem.class, items.getOptional(Identifier.parse("lobecorp:magic_bullet_curios")).orElseThrow());
		assertEquals(72, items.keySet().stream().filter(id -> id.getNamespace().equals("lobecorp") && id.getPath().endsWith("_curios")).count());
		assertTrue(NeoForge.EVENT_BUS.post(new GatherWorkRewardsEvent()).defaults().isEmpty());
	}
}
