package org.unitego.egocurios;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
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

import java.util.Arrays;
import java.util.Set;

final class GiftItems {
	static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("lobecorp");
	static final String LEFT_BACK = "ego_curios_left_back";
	static final String RIGHT_BACK = "ego_curios_right_back";

	static final DeferredItem<Gift> SYRINX = gift("syrinx", Slot.HEADWEAR, -2, -2, 0, 6, Line.FIRST);
	static final DeferredItem<Gift> LAMP = gift("lamp", Slot.HEADWEAR, 3, 0, 3, 6, Line.FIRST);
	static final DeferredItem<Gift> HORNET = gift("hornet", Slot.HEADWEAR, 2, 3, 0, 0);
	static final DeferredItem<Gift> LAETITIA = gift("laetitia", Slot.HEADWEAR, 0, 4, 0, 0);
	static final DeferredItem<Gift> HEAVEN = gift("heaven", Slot.HEADWEAR, 4, 0, 2, 0, Line.FIRST);
	static final DeferredItem<Gift> DIFFRACTION = gift("diffraction", Slot.HEADWEAR, 0, 6, 0, 0);
	static final DeferredItem<Gift> DISCORD = gift("discord", Slot.HEADWEAR, -10, -10, 0, 20, Line.FIRST);
	static final DeferredItem<Gift> PINK =
			register("pink", Slot.HEADWEAR, new Stats(0, 5, 0, 0, 0, 5, false), Line.FIRST, Line.SECOND);
	static final DeferredItem<Gift> HYPOCRISY = gift("hypocrisy", Slot.HEADWEAR, 3, 3, 0, 0);
	static final DeferredItem<Gift> ADORATION = gift("adoration", Slot.HEADWEAR, 5, 10, -5, 6, Line.FIRST);

	static final DeferredItem<Gift> STANDARD_TRAINING_EGO =
			gift("standard_training_ego", Slot.HEAD, 2, 2, 0, 0);
	static final DeferredItem<Gift> PENITENCE = gift("penitence", Slot.HEAD, 0, 2, 0, 0, Line.FIRST);
	static final DeferredItem<Gift> LOVE = gift("in_the_name_of_love_and_hate", Slot.HEAD, 0, 0, 2, 4, Line.FIRST);
	static final DeferredItem<Gift> BEAR = gift("bear_paws", Slot.HEAD, 0, 4, 0, 0, Line.FIRST);
	static final DeferredItem<Gift> HORN = gift("horn", Slot.HEAD, 2, 2, 0, 0);
	static final DeferredItem<Gift> CHRISTMAS = gift("christmas", Slot.HEAD, -4, 8, 0, 6);
	static final DeferredItem<Gift> FAINT_AROMA =
			register("faint_aroma", Slot.HEAD, new Stats(0, 0, 0, 2, 0, 0, false), Line.FIRST);
	static final DeferredItem<Gift> SHEEP_IS_CLOTHING =
			gift("sheep_is_clothing", Slot.HEAD, 9, -3, 0, 0, Line.RED_FIRST);
	static final DeferredItem<Gift> INSPIRED_BRAVERY_BLUE =
			gift("inspired_bravery_blue", Slot.HEAD, 0, 0, 0, 10, Line.FIRST);
	static final DeferredItem<Gift> RECKLESS_FOOLISHNESS_BLUE =
			gift("reckless_foolishness_blue", Slot.HEAD, 0, -5, 0, 10, Line.FIRST);
	static final DeferredItem<Gift> RECKLESS_FOOLISHNESS_ORANGE =
			gift("reckless_foolishness_orange", Slot.HEAD, 0, -10, 0, 15, Line.FIRST);
	static final DeferredItem<Gift> RECKLESS_FOOLISHNESS_RED =
			gift("reckless_foolishness_red", Slot.HEAD, 0, -20, 0, 20, Line.FIRST);
	static final DeferredItem<Gift> BLACK_SWAN = gift("black_swan", Slot.HEAD, -4, -4, 10, 0, Line.FIRST);
	static final DeferredItem<Gift> ENGULFING_DREAM = gift("engulfing_dream", Slot.HEAD, 0, 4, 0, 0);
	static final DeferredItem<Gift> CHERRY_BLOSSOMS = gift("cherry_blossoms", Slot.HEAD, 0, 2, 0, 2);
	static final DeferredItem<Gift> FEATHER_OF_HONOR = gift("feather_of_honor", Slot.HEAD, 0, 2, 0, 4);
	static final DeferredItem<Gift> SO_CUTE = gift("so_cute", Slot.HEAD, 4, 0, -2, 0, Line.FIRST);

	static final DeferredItem<Gift> BENEDICTION = gift("benediction", Slot.HINDBRAIN, 6, 6, 6, 6, Line.FIRST);

	static final DeferredItem<Gift> EYE = gift("comprehension_eye", Slot.EYE, 2, 2, 2, 2, Line.FIRST, Line.SECOND);
	static final DeferredItem<Gift> SOLITUDE = gift("solitude", Slot.EYE, 0, 0, 3, 0, Line.FIRST);
	static final DeferredItem<Gift> DA_CAPO =
			gift("da_capo", Slot.EYE, 0, 0, 4, 0, Line.FIRST, Line.SECOND, Line.THIRD);
	static final DeferredItem<Gift> GRINDER = gift("grinder_mk4", Slot.EYE, 0, 0, 4, 0, Line.FIRST, Line.THIRD);
	static final DeferredItem<Gift> RED_EYES = gift("red_eyes", Slot.EYE, 0, 0, 3, 0, Line.FIRST);
	static final DeferredItem<Gift> JUSTITIA =
			register("justitia", Slot.EYE, new Stats(0, 0, 0, 0, 6, 6, true), Line.FIRST);
	static final DeferredItem<Gift> SMILE = register("smile", Slot.EYE, new Stats(5, 5, 0, 0, 0, 0, true));
	static final DeferredItem<Gift> CENSORED =
			register("censored", Slot.EYE, new Stats(0, 10, 0, 0, 0, 0, true));
	static final DeferredItem<Gift> TODAY_IS_EXPRESSION =
			register("today_is_expression", Slot.EYE, new Stats(0, -2, 4, 4, 0, 0, true), Line.FIRST);
	static final DeferredItem<Gift> SOUND_OF_A_STAR =
			register("sound_of_a_star", Slot.EYE, new Stats(0, 0, 0, 0, 10, 0, true));
	static final DeferredItem<Gift> TOUGH = gift("tough", Slot.EYE, 0, 0, 0, 2);

	static final DeferredItem<Gift> COBALT_SCAR = gift("cobalt_scar", Slot.FACE, 4, 0, 0, 2);

	static final DeferredItem<Gift> MIMICRY = gift("mimicry", Slot.CHEEK, 10, 0, 0, 0, Line.FIRST);
	static final DeferredItem<Gift> HARMONY = gift("harmony", Slot.CHEEK, 8, -4, 0, 0, Line.FIRST, Line.SECOND);
	static final DeferredItem<Gift> THOSE_WHO_KNOW_THE_CRUELTY_OF_WINTER_AND_THE_AROMA_OF_ROSES =
			gift("those_who_know_the_cruelty_of_winter_and_the_aroma_of_roses",
					Slot.CHEEK, 6, 6, 0, 0, Line.FIRST, Line.SECOND, Line.THIRD);
	static final DeferredItem<Gift> THE_SWORD_SHARPENED_WITH_TEARS =
			gift("the_sword_sharpened_with_tears", Slot.CHEEK, 0, 2, 0, 4);

	static final DeferredItem<Gift> REGRET = gift("regret", Slot.MASK, 2, 2, 0, 0);
	static final DeferredItem<Gift> CRIMSON_SCAR = gift("crimson_scar", Slot.MASK, 2, 0, 0, 4);

	static final DeferredItem<Gift> FOURTH_MATCH_FLAME = gift("fourth_match_flame", Slot.MOUTH, 4, 0, 0, 0);
	static final DeferredItem<Gift> SANGUINE = gift("sanguine_desire", Slot.MOUTH, 4, 0, 0, 0, Line.FIRST);
	static final DeferredItem<Gift> SODA = gift("soda", Slot.MOUTH, 2, 0, 0, 0);
	static final DeferredItem<Gift> MAGIC = gift("magic_bullet", Slot.MOUTH, -5, -5, 0, 10, Line.FIRST, Line.SECOND);
	static final DeferredItem<Gift> ECSTASY = gift("ecstasy", Slot.MOUTH, 5, 0, 0, 0);
	static final DeferredItem<Gift> LANTERN = gift("lantern", Slot.MOUTH, 0, 6, 0, 0);

	static final DeferredItem<Gift> GALAXY = gift("our_galaxy", Slot.NECK, 0, 0, 3, 0, Line.FIRST, Line.SECOND);
	static final DeferredItem<Gift> BEAK = gift("beak", Slot.NECK, 0, 0, 0, 2);
	static final DeferredItem<Gift> HARVEST = gift("harvest", Slot.NECK, 0, 4, 0, 0);
	static final DeferredItem<Gift> PLEASURE = gift("pleasure", Slot.NECK, 0, 10, -6, 0, Line.FIRST);

	static final DeferredItem<Gift> NOISE = gift("noise", Slot.BROOCH, 0, 0, 0, 2, Line.FIRST, Line.SECOND);
	static final DeferredItem<Gift> LOGGING = gift("logging", Slot.BROOCH, 2, 0, 2, 0, Line.FIRST);
	static final DeferredItem<Gift> STEM = gift("green_stem", Slot.BROOCH, 0, 6, 0, 0, Line.FIRST, Line.SECOND);
	static final DeferredItem<Gift> FRAGMENTS_FROM_SOMEWHERE =
			gift("fragments_from_somewhere", Slot.BROOCH, 0, 0, 2, 0, Line.FIRST);
	static final DeferredItem<Gift> MOONLIGHT = gift("moonlight", Slot.BROOCH, 1, 1, 1, 1, Line.FIRST);

	static final DeferredItem<Gift> GOLD = gift("gold_rush", Slot.HAND, 6, 0, 0, 0, Line.FIRST);
	static final DeferredItem<Gift> AMITA = gift("amita", Slot.HAND, 10, -4, 0, 0);

	static final DeferredItem<Gift> WRIST_CUTTER = gift("wrist_cutter", Slot.GLOVE, 0, 0, 2, 0, Line.FIRST);
	static final DeferredItem<Gift> SPORE = gift("spore", Slot.GLOVE, 0, 5, 2, 0, Line.FIRST);
	static final DeferredItem<Gift> EXUVIAE = gift("exuviae", Slot.GLOVE, 5, 2, 0, 0);
	static final DeferredItem<Gift> GAZE = gift("gaze", Slot.GLOVE, 4, 0, 0, 0);
	static final DeferredItem<Gift> WINGBEAT = gift("wingbeat", Slot.GLOVE, 0, 0, 2, 0, Line.FIRST);

	static final DeferredItem<Gift> BACK = backGift("comprehension_back");
	static final DeferredItem<Gift> LAMENT = gift("solemn_lament", Slot.BACK, 2, 2, 2, 2, Line.FIRST);
	static final DeferredItem<Gift> TWILIGHT =
			gift("through_the_dark_twilight", Slot.BACK, 7, 7, 7, 7, Line.FIRST, Line.SECOND, Line.THIRD);
	static final DeferredItem<Gift> PARADISE = gift("paradise_lost", Slot.BACK, 10, 10, 0, 10);

	static void init(IEventBus bus) {
		BackCompanion.init(bus);
		ITEMS.register(bus);
		bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
			if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
				for (var item : ITEMS.getEntries()) event.accept(item.get());
			}
		});
	}

	private enum Slot {
		HEADWEAR("ego_curios_headwear"), HEAD("ego_curios_head"), HINDBRAIN("ego_curios_hindbrain"),
		EYE("ego_curios_eye"), FACE("ego_curios_face"), CHEEK("ego_curios_cheek"), MASK("ego_curios_mask"),
		MOUTH("ego_curios_mouth"), NECK("ego_curios_neck"), BROOCH("ego_curios_brooch"), HAND("ego_curios_hand"),
		GLOVE("ego_curios_glove"), BACK(LEFT_BACK, RIGHT_BACK);

		private final Set<String> identifiers;

		Slot(String... identifiers) {
			this.identifiers = Set.of(identifiers);
		}
	}

	private enum Line {
		FIRST(0), SECOND(1), THIRD(2), RED_FIRST(0);

		private final int index;

		Line(int index) {
			this.index = index;
		}

		Component text(String name) {
			var text = Component.translatable("item.lobecorp." + name + "_curios.description." + index);
			return this == RED_FIRST ? text.withColor(0xFF0000) : text;
		}
	}

	private static DeferredItem<Gift> gift(String name, Slot slot, int fortitude, int prudence,
	                                      int temperance, int justice, Line... lines) {
		var stats = new Stats(fortitude, prudence, temperance, temperance, justice, justice, false);
		return register(name, slot, stats, lines);
	}

	private static Item.Properties describe(Item.Properties properties, String name, Line... lines) {
		if (lines.length == 0) return properties;
		var lore = new ItemLore(Arrays.stream(lines).map(line -> line.text(name)).toList());
		return properties.component(DataComponents.LORE, lore);
	}

	private static DeferredItem<Gift> register(String name, Slot slot, Stats stats, Line... lines) {
		return ITEMS.registerItem(name + "_curios",
				properties -> new Gift(describe(properties, name, lines), slot, stats));
	}

	private static DeferredItem<Gift> backGift(String name) {
		return ITEMS.registerItem(name + "_curios",
				properties -> new BackGift(describe(properties, name, Line.FIRST, Line.SECOND)));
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
			super(properties, Slot.BACK, new Stats(2, 2, 2, 2, 2, 2, false));
		}

		@Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
			var idle = RawAnimation.begin().thenLoop("idle");
			controllers.add(new AnimationController<BackGift>("idle", 0, state -> state.setAndContinue(idle)));
		}
	}

	static class Gift extends Item implements ICurioItem, GeoItem {
		private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
		@Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
		@Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
		private final Slot slot;
		private final CurioAttributeModifiers modifiers;
		private final boolean mask;

		Gift(Properties properties, Slot slot, Stats stats) {
			super(properties.stacksTo(1).fireResistant());
			this.slot = slot;
			modifiers = stats.modifiers();
			mask = stats.mask();
		}

		EquipmentSlot renderSlot() {
			return switch (slot) {
				case HEADWEAR, HEAD, HINDBRAIN, EYE, FACE, CHEEK, MASK, MOUTH -> EquipmentSlot.HEAD;
				case NECK, BROOCH, HAND, GLOVE, BACK -> EquipmentSlot.CHEST;
			};
		}

		@Override
		public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) { return modifiers; }

		@Override
		public boolean canEquipFromUse(SlotContext context, ItemStack stack) { return true; }

		@Override
		public boolean canEquip(SlotContext context, ItemStack stack) {
			if (!slot.identifiers.contains(context.identifier())) return false;
			if (slot != Slot.BACK || this == BACK.get()) return true;
			return CuriosApi.getCuriosInventory(context.entity()).map(inventory -> inventory
					.findCurios(candidate -> candidate.is(this)).stream()
					.noneMatch(result -> !result.slotContext().cosmetic()
							&& !result.slotContext().identifier().equals(context.identifier()))).orElse(false);
		}

		@Override
		public void onEquip(SlotContext context, ItemStack previous, ItemStack stack) {
			if (!context.cosmetic() && context.entity().level() instanceof ServerLevel level) {
				GeoItem.getOrAssignId(stack, level);
			}
		}

		@Override public void curioTick(SlotContext context, ItemStack stack) {
			if (!context.cosmetic() && !context.entity().level().isClientSide()) GiftEffects.tick(context, stack, false);
		}

		@Override public void onUnequip(SlotContext context, ItemStack next, ItemStack stack) {
			if (!context.cosmetic() && !context.entity().level().isClientSide()) GiftEffects.tick(context, stack, true);
		}

		@Override
		public boolean isEnderMask(SlotContext context, EnderMan enderman, ItemStack stack) {
			return mask && !context.cosmetic() && CuriosApi.getCuriosInventory(context.entity())
					.map(inventory -> inventory.isSlotActive(context.identifier(), context.index())).orElse(false);
		}
	}
}
