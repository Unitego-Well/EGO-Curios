package org.unitego.egocurios;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.unitego.seedoflight.api.client.WearableRenderer;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import java.util.List;

@EventBusSubscriber(modid = "ego_curios", value = Dist.CLIENT)
public final class GiftRenderers {
	@SubscribeEvent public static void attack(InputEvent.InteractionKeyMappingTriggered event) {
		if (!event.isAttack() || event.isCanceled() || ModList.get().isLoaded("lobecorp")) return;
		var game = Minecraft.getInstance();
		if (game.player == null || game.player.isSpectator() || game.hitResult == null || game.hitResult.getType() == HitResult.Type.BLOCK) return;
		if (CuriosApi.getCuriosInventory(game.player).filter(slots -> slots.isEquipped(stack -> stack.is(GiftItems.BACK.get()))).isPresent()) {
			ClientPacketDistributor.sendToServer(BackCompanion.Attack.REQUEST);
		}
	}

	@SubscribeEvent public static void setup(FMLClientSetupEvent event) {
		if (ModList.get().isLoaded("lobecorp")) return;
		event.enqueueWork(() -> {
			for (var holder : List.of(GiftItems.LOVE, GiftItems.MAGIC, GiftItems.BACK, GiftItems.PARADISE)) {
				var item = holder.get();
				var model = holder.getId().withPrefix("curio/");
				var slots = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST);
				if (holder == GiftItems.BACK) {
					ICurioRenderer.register(item, () -> new WearableRenderer<>(item, model, List.of(EquipmentSlot.CHEST), BackMotion::render));
				} else ICurioRenderer.register(item, () -> new WearableRenderer<>(item, model, slots));
			}
		});
	}
}
