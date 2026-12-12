package org.unitego.egocurios;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.unitego.seedoflight.api.combat.CombatAttributes;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

final class GiftItems {
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("lobecorp");
	static final DeferredItem<Gift> SYRINX = gift("syrinx", -2, -2, 0, 6);
	static final DeferredItem<Gift> DISCORD = gift("discord", -10, -10, 0, 20);
	static final DeferredItem<Gift> PINK = register("pink", new Stats(0, 5, 0, 0, 0, 5, false));
	static final DeferredItem<Gift> PENITENCE = gift("penitence", 0, 2, 0, 0);
	static final DeferredItem<Gift> BEAR = gift("bear_paws", 0, 4, 0, 0);
	static final DeferredItem<Gift> EYE = gift("comprehension_eye", 2, 2, 2, 2);
	static final DeferredItem<Gift> DA_CAPO = gift("da_capo", 0, 0, 4, 0);
	static final DeferredItem<Gift> GRINDER = gift("grinder_mk4", 0, 0, 4, 0);
	static final DeferredItem<Gift> JUSTITIA = register("justitia", new Stats(0, 0, 0, 0, 6, 6, true));
	static final DeferredItem<Gift> MIMICRY = gift("mimicry", 10, 0, 0, 0);
	static final DeferredItem<Gift> HARMONY = gift("harmony", 8, -4, 0, 0);
	static final DeferredItem<Gift> SANGUINE = gift("sanguine_desire", 4, 0, 0, 0);
	static final DeferredItem<Gift> GALAXY = gift("our_galaxy", 0, 0, 3, 0);
	static final DeferredItem<Gift> NOISE = gift("noise", 0, 0, 0, 2);
	static final DeferredItem<Gift> STEM = gift("green_stem", 0, 6, 0, 0);
	static final DeferredItem<Gift> GOLD = gift("gold_rush", 6, 0, 0, 0);
	private static final DeferredItem<Gift> LAMENT = gift("solemn_lament", 2, 2, 2, 2);
	private static final DeferredItem<Gift> TWILIGHT = gift("through_the_dark_twilight", 7, 7, 7, 7);
	static final DeferredItem<Gift> PARADISE = gift("paradise_lost", 10, 10, 0, 10);
	static final DeferredItem<Gift> LOVE = gift("in_the_name_of_love_and_hate", 0, 0, 2, 4);
	static final DeferredItem<Gift> MAGIC = gift("magic_bullet", -5, -5, 0, 10);
	static final DeferredItem<Gift> BACK = ITEMS.registerItem("comprehension_back_curios", BackGift::new);

	static void init(IEventBus bus) {
		BackCompanion.init(bus);
		gift("lamp", 3, 0, 3, 6);
		gift("hornet", 2, 3, 0, 0);
		gift("laetitia", 0, 4, 0, 0);
		gift("heaven", 4, 0, 2, 0);
		gift("diffraction", 0, 6, 0, 0);
		gift("hypocrisy", 3, 3, 0, 0);
		gift("adoration", 5, 10, -5, 6);
		gift("standard_training_ego", 2, 2, 0, 0);
		gift("horn", 2, 2, 0, 0);
		gift("christmas", -4, 8, 0, 6);
		register("faint_aroma", new Stats(0, 0, 0, 2, 0, 0, false));
		gift("sheep_is_clothing", 9, -3, 0, 0);
		gift("inspired_bravery_blue", 0, 0, 0, 10);
		gift("reckless_foolishness_blue", 0, -5, 0, 10);
		gift("reckless_foolishness_orange", 0, -10, 0, 15);
		gift("reckless_foolishness_red", 0, -20, 0, 20);
		gift("black_swan", -4, -4, 10, 0);
		gift("engulfing_dream", 0, 4, 0, 0);
		gift("cherry_blossoms", 0, 2, 0, 2);
		gift("feather_of_honor", 0, 2, 0, 4);
		gift("so_cute", 4, 0, -2, 0);
		gift("benediction", 6, 6, 6, 6);
		gift("solitude", 0, 0, 3, 0);
		gift("red_eyes", 0, 0, 3, 0);
		register("smile", new Stats(5, 5, 0, 0, 0, 0, true));
		register("censored", new Stats(0, 10, 0, 0, 0, 0, true));
		register("today_is_expression", new Stats(0, -2, 4, 4, 0, 0, true));
		register("sound_of_a_star", new Stats(0, 0, 0, 0, 10, 0, true));
		gift("tough", 0, 0, 0, 2);
		gift("cobalt_scar", 4, 0, 0, 2);
		gift("those_who_know_the_cruelty_of_winter_and_the_aroma_of_roses", 6, 6, 0, 0);
		gift("the_sword_sharpened_with_tears", 0, 2, 0, 4);
		gift("regret", 2, 2, 0, 0);
		gift("crimson_scar", 2, 0, 0, 4);
		gift("fourth_match_flame", 4, 0, 0, 0);
		gift("soda", 2, 0, 0, 0);
		gift("ecstasy", 5, 0, 0, 0);
		gift("lantern", 0, 6, 0, 0);
		gift("beak", 0, 0, 0, 2);
		gift("harvest", 0, 4, 0, 0);
		gift("pleasure", 0, 10, -6, 0);
		gift("logging", 2, 0, 2, 0);
		gift("fragments_from_somewhere", 0, 0, 2, 0);
		gift("moonlight", 1, 1, 1, 1);
		gift("amita", 10, -4, 0, 0);
		gift("wrist_cutter", 0, 0, 2, 0);
		gift("spore", 0, 5, 2, 0);
		gift("exuviae", 5, 2, 0, 0);
		gift("gaze", 4, 0, 0, 0);
		gift("wingbeat", 0, 0, 2, 0);
		ITEMS.register(bus);
		bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
			if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
				for (var item : ITEMS.getEntries()) event.accept(item.get());
			}
		});
	}

	private static DeferredItem<Gift> gift(String name, int fortitude, int prudence, int temperance, int justice) {
		return register(name, new Stats(fortitude, prudence, temperance, temperance, justice, justice, false));
	}

	private static DeferredItem<Gift> register(String name, Stats stats) {
		return ITEMS.registerItem(name + "_curios", properties -> new Gift(properties, stats));
	}

	private record Stats(int health, int rationality, int mining, int knockback, int movement, int attack, boolean mask) {
		CurioAttributeModifiers modifiers() {
			var builder = CurioAttributeModifiers.builder();
			add(builder, Attributes.MAX_HEALTH, health);
			add(builder, CombatAttributes.MAX_RATIONALITY, rationality);
			add(builder, Attributes.BLOCK_BREAK_SPEED, mining * 0.02);
			add(builder, Attributes.ATTACK_KNOCKBACK, knockback * 0.015);
			add(builder, Attributes.MOVEMENT_SPEED, movement * 0.001);
			add(builder, NeoForgeMod.SWIM_SPEED, movement * 0.01);
			add(builder, Attributes.ATTACK_SPEED, attack * 0.01);
			add(builder, CombatAttributes.WORK_SUCCESS, mining * 0.5);
			add(builder, CombatAttributes.WORK_SPEED, knockback);
			return builder.build();
		}

		private static void add(CurioAttributeModifiers.Builder builder, Holder<Attribute> attribute, double amount) {
			if (amount != 0) builder.addModifier(attribute, new AttributeModifier(
					Identifier.fromNamespaceAndPath("lobecorp", "ego_curio"), amount, AttributeModifier.Operation.ADD_VALUE));
		}
	}

	private static final class BackGift extends Gift {
		BackGift(Properties properties) {
			super(properties, new Stats(2, 2, 2, 2, 2, 2, false));
			GeoItem.registerSyncedAnimatable(this);
		}

		@Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
			var idle = RawAnimation.begin().thenLoop("idle");
			controllers.add(new AnimationController<BackGift>("idle", 0, state -> state.setAndContinue(idle)));
			for (var clip : BackCompanion.CLIPS) controllers.add(new AnimationController<BackGift>(clip, 0, state -> PlayState.STOP)
					.triggerableAnim(clip, RawAnimation.begin().thenPlay(clip)));
		}
	}

	static class Gift extends Item implements ICurioItem, GeoItem {
		private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
		@Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
		@Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
		private final CurioAttributeModifiers modifiers;
		private final boolean mask;

		Gift(Properties properties, Stats stats) {
			super(properties.stacksTo(1).fireResistant());
			modifiers = stats.modifiers();
			mask = stats.mask();
		}

		@Override
		public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) { return modifiers; }

		@Override
		public boolean canEquipFromUse(SlotContext context, ItemStack stack) { return true; }

		@Override public boolean canEquip(SlotContext context, ItemStack stack) {
			if (this != LAMENT.get() && this != TWILIGHT.get() && this != PARADISE.get()) return true;
			return CuriosApi.getCuriosInventory(context.entity()).map(inventory -> inventory.findCurios(this).stream()
					.noneMatch(result -> !result.slotContext().cosmetic() && !result.slotContext().identifier().equals(context.identifier()))).orElse(false);
		}

		@Override public void curioTick(SlotContext context, ItemStack stack) {
			if (!context.cosmetic() && !context.entity().level().isClientSide()) GiftEffects.tick(context, stack, false);
		}

		@Override public void onUnequip(SlotContext context, ItemStack next, ItemStack stack) {
			if (!context.cosmetic() && !context.entity().level().isClientSide()) GiftEffects.tick(context, stack, true);
		}

		@Override
		public boolean isEnderMask(SlotContext context, EnderMan enderman, ItemStack stack) { return mask; }
	}
}
