package org.unitego.egocurios;

import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.unitego.seedoflight.api.client.WearableRenderer;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import java.util.List;

@EventBusSubscriber(modid = "ego_curios", value = Dist.CLIENT)
public final class GiftRenderers {
	@SubscribeEvent public static void setup(FMLClientSetupEvent event) {
		if (ModList.get().isLoaded("lobecorp")) return;
		event.enqueueWork(() -> {
			for (var holder : List.of(GiftItems.LOVE, GiftItems.MAGIC, GiftItems.BACK, GiftItems.PARADISE)) {
				var item = holder.get();
				var model = holder.getId().withPrefix("curio/");
				var slots = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST);
				ICurioRenderer.register(item, () -> new WearableRenderer<>(item, model, slots));
			}
		});
	}
}
