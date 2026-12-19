package org.unitego.egocurios;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import org.unitego.seedoflight.api.combat.CombatAttachments;
import org.unitego.seedoflight.api.combat.CombatAttributes;
import org.unitego.seedoflight.api.combat.CombatResources;
import org.unitego.seedoflight.api.combat.EquipmentDamageEvent;
import org.unitego.seedoflight.api.combat.ResourceDamageEvent;
import org.unitego.seedoflight.api.containment.WorkModifiersEvent;
import org.unitego.seedoflight.api.virtue.VirtueRequirements;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import static org.unitego.egocurios.GiftItems.*;

final class GiftEffects {
	private static final boolean GEAR = ModList.get().isLoaded("ego_equipment");
	private static final ResourceKey<DamageType> SOUL_COMPENSATION = ResourceKey.create(
			Registries.DAMAGE_TYPE, id("soul_compensation"));
	private static final Identifier ONE_SIN = id("one_sin_and_hundreds_of_good_deeds");
	private static final Identifier TEDDY = id("happy_teddy_bear");
	private static final Identifier INSTINCT = id("instinct");
	private static final Identifier INSIGHT = id("insight");
	private static final Identifier REPRESSION = id("repression");
	private static final Identifier SANGUINE_WEAPON = id("sanguine_desire_weapon");
	private static final Identifier PINK_WEAPON = id("pink_weapon");
	private static final Identifier COMPREHENSION_HE = id("comprehension_he_weapon");
	private static final Identifier COMPREHENSION_TETH = id("comprehension_teth_weapon");
	private static final Identifier STEM_WEAPON = id("green_stem_weapon");
	private static final Identifier DA_CAPO_SUIT = id("da_capo_suit");
	private static final Identifier NOISE_SUIT = id("noise_suit");
	private static final Identifier PINK_SUIT = id("pink_suit");
	private static final Identifier LEGACY_DA_CAPO = id("equipment/da_capo_absorption");
	private static final AttributeModifier HARMONY_SPEED = attribute("harmony_speed", 0.10);
	private static final AttributeModifier SANGUINE_SPEED = attribute("equipment/sanguine_speed", 0.10);
	private static final AttributeModifier NOISE_SPEED = attribute("equipment/noise_speed", 0.10);
	private static final AttributeModifier NOISE_SPIRIT = attribute("equipment/noise_spirit", -10);
	private static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "ego_curios");
	static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> HARMONY_UNTIL = TYPES.register(
			"harmony_speed_until", () -> AttachmentType.builder(() -> 0L).build());
	static final DeferredHolder<AttachmentType<?>, AttachmentType<HealingTimers>> HEALING = TYPES.register(
			"curio_healing", () -> AttachmentType.builder(HealingTimers::new).build());

	private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("lobecorp", path); }
	private static AttributeModifier attribute(String path, double amount) {
		return new AttributeModifier(id(path), amount, AttributeModifier.Operation.ADD_VALUE);
	}

	static void init(IEventBus bus) {
		TYPES.register(bus);
		NeoForge.EVENT_BUS.addListener(GiftEffects::work);
		NeoForge.EVENT_BUS.addListener(GiftEffects::resource);
		NeoForge.EVENT_BUS.addListener(GiftEffects::refund);
		NeoForge.EVENT_BUS.addListener(GiftEffects::damage);
		NeoForge.EVENT_BUS.addListener(GiftEffects::heal);
		if (GEAR) NeoForge.EVENT_BUS.addListener(GiftEffects::weapon);
	}

	private static boolean equipped(ICuriosItemHandler slots, DeferredItem<Gift> gift) {
		// Curios 15 按物品缓存整刻的结果，谓词重载直接读取当前启用的功能槽。
		var item = gift.get();
		return slots.isEquipped(stack -> stack.is(item));
	}

	private static boolean worn(ICuriosItemHandler slots, Identifier id) {
		if (!GEAR) return false;
		var handler = slots.getStacksHandler("ego_curios_suit").orElse(null);
		if (handler == null || handler.getStacks().getSlots() == 0) return false;
		var active = handler.getActiveStates();
		if (!active.isEmpty() && !active.getFirst()) return false;
		var suit = handler.getStacks().getStackInSlot(0);
		return BuiltInRegistries.ITEM.getOptional(id).filter(suit::is).isPresent()
				&& VirtueRequirements.NONE.forStack(suit).canUse(slots.getWearer());
	}

	private static boolean holding(LivingEntity wearer, Identifier id) {
		return GEAR && BuiltInRegistries.ITEM.getOptional(id).filter(item -> wearer.getMainHandItem().is(item)).isPresent();
	}

	private static void work(WorkModifiersEvent event) {
		var slots = CuriosApi.getCuriosInventory(event.worker()).orElse(null);
		if (slots == null) return;
		var job = event.assignment();
		if (ONE_SIN.equals(job.species()) && equipped(slots, PENITENCE)) event.add(0, 10);
		if (TEDDY.equals(job.species()) && equipped(slots, BEAR)) event.add(0, 10);
		if (INSIGHT.equals(job.workType()) && equipped(slots, GRINDER)) event.add(0, 3);
		if (REPRESSION.equals(job.workType()) && equipped(slots, JUSTITIA)) event.add(0, 6);
		if (INSTINCT.equals(job.workType()) && equipped(slots, GOLD)) event.add(0, 6);
		if (equipped(slots, SANGUINE) && holding(event.worker(), SANGUINE_WEAPON)) event.add(-10, -10);
	}

	private static void weapon(EquipmentDamageEvent event) {
		var type = event.family();
		boolean eye = COMPREHENSION_HE.equals(type) || COMPREHENSION_TETH.equals(type);
		if (!eye && !STEM_WEAPON.equals(type) && !PINK_WEAPON.equals(type)) return;
		var slots = CuriosApi.getCuriosInventory(event.wearer()).orElse(null);
		if (slots == null) return;
		if (eye && equipped(slots, EYE)) {
			var hand = event.wearer().getMainHandItem();
			if (event.weapon() == hand || event.weapon() != event.wearer().getOffhandItem()
					&& ItemStack.isSameItemSameComponents(event.weapon(), hand)) event.setAmount(event.amount() * 1.05F);
		} else if (STEM_WEAPON.equals(type) && equipped(slots, STEM)) event.setAmount(event.amount() + 5);
		else if (PINK_WEAPON.equals(type) && equipped(slots, PINK) && worn(slots, PINK_SUIT)) event.setAmount(event.amount() * 1.15F);
	}

	private static void damage(LivingDamageEvent.Pre event) {
		// 灵魂耗尽后的代偿不再参与不和的生命免伤判定。
		if (event.getSource().is(SOUL_COMPENSATION)) return;
		var wearer = event.getEntity();
		float amount = event.getNewDamage();
		if (amount > 0 && amount < wearer.getHealth() && CuriosApi.getCuriosInventory(wearer)
				.filter(slots -> equipped(slots, DISCORD)).isPresent() && wearer.getRandom().nextFloat() < 0.08F) {
			event.setNewDamage(0);
		}
	}

	private static void heal(LivingHealEvent event) {
		if (!event.getEntity().level().isClientSide() && CuriosApi.getCuriosInventory(event.getEntity())
				.filter(slots -> equipped(slots, MIMICRY)).isPresent()) event.setAmount(event.getAmount() * 1.05F);
	}

	private static void resource(ResourceDamageEvent event) {
		var wearer = event.target();
		var slots = CuriosApi.getCuriosInventory(wearer).orElse(null);
		if (slots == null || event.damage() <= 0) return;
		boolean spirit = event.resource() == ResourceDamageEvent.Resource.SPIRIT;
		if (spirit && equipped(slots, DA_CAPO) && worn(slots, DA_CAPO_SUIT)) {
			event.setDamage(-event.damage());
			return;
		}
		if (spirit && equipped(slots, SYRINX)) event.setDamage(event.damage() * 0.95F);
		if (equipped(slots, DISCORD) && canAvoid(event) && wearer.getRandom().nextFloat() < 0.08F) {
			event.setDamage(0);
		}
	}

	private static boolean canAvoid(ResourceDamageEvent event) {
		if (event.resource() == ResourceDamageEvent.Resource.SOUL) return event.damage() < event.current();
		var wearer = event.target();
		var state = wearer.getExistingDataOrNull(CombatAttachments.BREAK);
		if (state != null && state.getBooleanOr("panic_broken", false)) return false;
		// CombatResources 按 float 上限截断余额，免伤也必须使用同一恐慌边界。
		float maximum = (float) wearer.getAttributeValue(CombatAttributes.MAX_RATIONALITY);
		return maximum > 0 && event.current() - event.damage() > -maximum;
	}

	private static void refund(ResourceDamageEvent.Loss event) {
		if (event.resource() != ResourceDamageEvent.Resource.SPIRIT) return;
		var wearer = event.target();
		if (wearer.level().isClientSide() || !wearer.isAlive()) return;
		if (CuriosApi.getCuriosInventory(wearer).filter(slots -> equipped(slots, HARMONY)).isEmpty()) return;
		CombatResources.restore(wearer, event.resource(), event.amount() * 0.2F);
		wearer.setData(HARMONY_UNTIL, wearer.level().getGameTime() + 60);
		apply(wearer, Attributes.ATTACK_SPEED, HARMONY_SPEED, true);
	}

	static void tick(SlotContext context, ItemStack stack, boolean removed) {
		if (stack.is(BACK.get())) {
			BackCompanion.update(context, stack, removed);
			return;
		}
		var wearer = context.entity();
		if (stack.is(DA_CAPO.get())) {
			// 旧档曾用负承伤系数模拟吸收，保留它会绕过整甲条件。
			var spirit = wearer.getAttribute(CombatAttributes.SPIRIT);
			if (spirit != null && spirit.hasModifier(LEGACY_DA_CAPO)) spirit.removeModifier(LEGACY_DA_CAPO);
		} else if (stack.is(GALAXY.get())) {
			HealingTimers.tick(context, stack, removed);
		} else if (stack.is(HARMONY.get())) {
			var until = wearer.getExistingDataOrNull(HARMONY_UNTIL);
			if (removed || until == null || until <= wearer.level().getGameTime()) {
				apply(wearer, Attributes.ATTACK_SPEED, HARMONY_SPEED, false);
				if (until != null) wearer.removeData(HARMONY_UNTIL);
			}
		} else if (stack.is(SANGUINE.get())) {
			apply(wearer, Attributes.ATTACK_SPEED, SANGUINE_SPEED, !removed && holding(wearer, SANGUINE_WEAPON));
		} else if (stack.is(NOISE.get())) {
			boolean paired = !removed && CuriosApi.getCuriosInventory(wearer).filter(slots -> worn(slots, NOISE_SUIT)).isPresent();
			apply(wearer, Attributes.ATTACK_SPEED, NOISE_SPEED, paired);
			apply(wearer, CombatAttributes.MAX_RATIONALITY, NOISE_SPIRIT, paired);
		}
	}

	private static void apply(LivingEntity wearer, Holder<Attribute> type, AttributeModifier modifier, boolean active) {
		var value = wearer.getAttribute(type);
		if (value == null) return;
		var previous = value.getModifier(modifier.id());
		if (active && modifier.equals(previous)) return;
		// 属性按运算类型分组，先移除同名旧修饰，避免旧乘算与新加算并存。
		if (previous != null) value.removeModifier(previous);
		if (active) value.addTransientModifier(modifier);
	}
}
