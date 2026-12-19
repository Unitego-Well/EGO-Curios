package org.unitego.egocurios;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.unitego.seedoflight.api.combat.EquipmentDamageEvent;
import org.unitego.seedoflight.api.containment.GatherAbnormalitiesEvent;
import org.unitego.seedoflight.api.containment.GatherWorkRewardsEvent;
import org.unitego.seedoflight.api.containment.WorkReward;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Optional;

@Mod("ego_curios")
public final class EgoCurios {
	private static final Identifier MAGIC_BULLET = Identifier.fromNamespaceAndPath("lobecorp", "magic_bullet_weapon");
	private static final Identifier CHARM = Identifier.fromNamespaceAndPath("lobecorp", "magic_bullet_curios");

	public EgoCurios(IEventBus bus) {
		if (!ModList.get().isLoaded("lobecorp")) {
			GiftItems.init(bus);
			GiftEffects.init(bus);
		}
		NeoForge.EVENT_BUS.addListener(EgoCurios::gifts);
		if (ModList.get().isLoaded("ego_equipment")) NeoForge.EVENT_BUS.addListener(EgoCurios::modifyDamage);
	}

	private static void gifts(GatherWorkRewardsEvent event) {
		for (var profile : GatherAbnormalitiesEvent.collect()) {
			if (profile.gifts().isEmpty()) continue;
			var choices = profile.gifts().stream().map(id -> new WorkReward.Entry(id, 1, 1)).toList();
			event.register(profile.id(), new WorkReward(profile.id(), Optional.empty(), 0.5, 0.05, choices));
		}
	}

	private static void modifyDamage(EquipmentDamageEvent event) {
		if (!event.family().equals(MAGIC_BULLET)) return;
		var charm = BuiltInRegistries.ITEM.getOptional(CHARM).orElse(null);
		if (charm != null && CuriosApi.getCuriosInventory(event.wearer())
				.filter(inventory -> inventory.isEquipped(stack -> stack.getItem() == charm)).isPresent()) {
			event.setAmount(event.amount() + 3);
		}
	}
}
