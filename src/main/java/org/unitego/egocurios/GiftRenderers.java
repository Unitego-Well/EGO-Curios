package org.unitego.egocurios;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.unitego.seedoflight.api.client.FirstPersonHands;
import org.unitego.seedoflight.api.client.WearableRenderer;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.client.CuriosClientMod;

import java.util.List;

@EventBusSubscriber(modid = "ego_curios", value = Dist.CLIENT)
public final class GiftRenderers {
	private static FirstPersonHands hands;

	@SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers event) {
		if (ModList.get().isLoaded("lobecorp")) return;
		var context = event.getContext();
		hands = new FirstPersonHands(context);
		hands.addLayer(parent -> new BackLayer(parent, context));
	}

	// 与装备、饮用动作共用这次手部提交，只有背饰时仍由原版绘制手和物品。
	@SubscribeEvent(priority = EventPriority.HIGH) public static void hand(RenderHandEvent event) {
		if (hands == null || event.isCanceled()) return;
		var player = Minecraft.getInstance().player;
		if (player == null || player.isInvisible() || player.isScoping() || player.isSpectator()) return;
		if (CuriosApi.getCuriosInventory(player).filter(BackMotion::hasBack).isPresent()) hands.submit(event, player);
	}

	private static final class BackLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
		private final RenderLayerParent<AvatarRenderState, PlayerModel> parent;
		private final EntityRendererProvider.Context context;

		private BackLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityRendererProvider.Context context) {
			super(parent);
			this.parent = parent;
			this.context = context;
		}

		@Override public void submit(PoseStack poses, SubmitNodeCollector collector, int light, AvatarRenderState state,
		                             float yaw, float pitch) {
			for (var slot : state.getRenderDataOrDefault(CuriosClientMod.CUSTOM_RENDER, List.of())) {
				if (!BackMotion.visible(slot)) continue;
				ICurioRenderer.get(slot.stack()).render(slot.stack(), slot.slotContext(), poses, collector, light,
						state, parent, context, yaw, pitch);
			}
		}
	}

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
