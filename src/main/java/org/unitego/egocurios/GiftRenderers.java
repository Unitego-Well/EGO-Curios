package org.unitego.egocurios;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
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
import org.unitego.seedoflight.api.client.GeoAssets;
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
			for (var holder : GiftItems.ITEMS.getEntries()) {
				if (!(holder.get() instanceof GiftItems.Gift item)) continue;
				var model = holder.getId().withPrefix("curio/");
				ICurioRenderer.register(item, () -> renderer(item, model));
			}
		});
	}

	private static ICurioRenderer renderer(GiftItems.Gift item, Identifier model) {
		// Curios 在每次重载的 AddLayers 阶段重新调用工厂，资源包可补齐任意饰品。
		var resources = Minecraft.getInstance().getResourceManager();
		var geometry = model.withPath("geckolib/models/" + model.getPath() + ".geo.json");
		if (resources.getResource(geometry).isEmpty() || resources.getResource(GeoAssets.texture(model)).isEmpty()) {
			return ICurioRenderer.DEFAULT;
		}
		var slots = List.of(item.renderSlot());
		if (item == GiftItems.BACK.get()) return new WearableRenderer<>(item, model, slots, BackMotion::render);
		return new WearableRenderer<>(item, model, slots);
	}
}
