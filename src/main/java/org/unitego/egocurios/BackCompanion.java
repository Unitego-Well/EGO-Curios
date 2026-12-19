package org.unitego.egocurios;

import com.geckolib.animatable.GeoItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.unitego.seedoflight.api.combat.ResourceBreaks;
import org.unitego.seedoflight.api.combat.CombatRelations;
import org.unitego.seedoflight.api.combat.CombatResources;
import org.unitego.seedoflight.api.combat.CombatShields;
import org.unitego.seedoflight.api.containment.WorkRisk.Channel;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class BackCompanion {
	static final List<String> CLIPS = List.of("left_upper_attack", "left_middle_attack", "left_lower_attack",
			"right_upper_attack", "right_middle_attack", "right_lower_attack");
	private static final double RANGE = 2.6;
	private static final ResourceKey<DamageType> PLAYER_SKILL_EROSION = ResourceKey.create(
			Registries.DAMAGE_TYPE, Identifier.parse("lobecorp:player_skill_erosion"));
	private static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "ego_curios");
	static final DeferredHolder<AttachmentType<?>, AttachmentType<BackCompanion>> STATE = TYPES.register(
			"comprehension_back", () -> AttachmentType.builder(BackCompanion::new).build());
	static final DeferredHolder<AttachmentType<?>, AttachmentType<List<BackMotion>>> MOTIONS = TYPES.register(
			"back_motions", () -> AttachmentType.<List<BackMotion>>builder(() -> List.of()).sync(BackMotion.CODEC).build());
	private final Map<Slot, Mount> mounts = new HashMap<>();
	private long lastInput = Long.MIN_VALUE;

	record Attack() implements CustomPacketPayload {
		static final Attack REQUEST = new Attack();
		static final Type<Attack> TYPE = new Type<>(Identifier.parse("ego_curios:comprehension_attack"));
		@Override public Type<Attack> type() { return TYPE; }
	}

	static void init(IEventBus bus) {
		TYPES.register(bus);
		NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> {
			if (event.getEntity() instanceof ServerPlayer player) {
				player.removeData(STATE);
				player.removeData(MOTIONS);
			}
		});
		bus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1").playToServer(
				Attack.TYPE, StreamCodec.unit(Attack.REQUEST), (message, context) -> {
					if (context.player() instanceof ServerPlayer player && player.isAlive() && !player.isSpectator()) {
						var companion = player.getExistingDataOrNull(STATE);
						if (companion != null) companion.attack(player);
					}
				}));
	}

	private record Slot(String name, int index) {}
	static final class Mount {
		final long identity;
		final int first;
		final long[] ready = new long[3];
		final BackMotion[] motions = new BackMotion[3];
		final boolean[] hit = new boolean[3];
		long touched;

		Mount(long identity, boolean left) {
			this.identity = identity;
			first = left ? 0 : 3;
		}

		int select(long now, RandomSource random) {
			int result = -1;
			int available = 0;
			for (int index = 0; index < ready.length; index++) {
				if (ready[index] <= now && random.nextInt(++available) == 0) result = index;
			}
			return result;
		}

		void begin(int index, long now, int targetId, UUID target) {
			ready[index] = now + BackMotion.DURATION + 20;
			motions[index] = new BackMotion(identity, first + index, now, targetId, target);
			hit[index] = false;
		}

		BackMotion contact(int index, long now) {
			var motion = motions[index];
			if (motion == null || hit[index] || motion.targetId() < 0) return null;
			long age = now - motion.start();
			return age >= BackMotion.FIRST && age <= BackMotion.LAST ? motion : null;
		}
	}

	private void publish(ServerPlayer owner) {
		var active = mounts.values().stream().flatMap(mount -> Arrays.stream(mount.motions))
				.filter(motion -> motion != null).toList();
		if (active.isEmpty()) owner.removeData(MOTIONS);
		else owner.setData(MOTIONS, active);
	}

	static void update(SlotContext context, ItemStack stack, boolean removed) {
		if (!(context.entity() instanceof ServerPlayer owner) || context.cosmetic()) return;
		var level = owner.level();
		var key = new Slot(context.identifier(), context.index());
		var state = owner.getData(STATE);
		if (removed || !owner.isAlive() || owner.isSpectator()) {
			if (state.mounts.remove(key) != null) state.publish(owner);
			if (state.mounts.isEmpty()) owner.removeData(STATE);
			return;
		}
		long now = level.getGameTime();
		long identity = GeoItem.getOrAssignId(stack, level);
		var mount = state.mounts.get(key);
		boolean replaced = mount != null && (mount.identity != identity || now - mount.touched > 1);
		if (mount == null || replaced) {
			mount = new Mount(identity, key.name.equals(GiftItems.LEFT_BACK));
			state.mounts.put(key, mount);
			if (replaced) state.publish(owner);
		}
		mount.touched = now;
		for (int index = 0; index < mount.motions.length; index++) {
			if (mount.motions[index] == null) continue;
			if (now >= mount.motions[index].start() + BackMotion.DURATION) {
				mount.motions[index] = null;
				state.publish(owner);
				continue;
			}
			var target = mount.contact(index, now);
			if (target != null && level.getEntity(target.target()) instanceof LivingEntity victim && valid(owner, victim)
					&& target.touches((int) (now - target.start()), BackMotion.root(owner, owner.position()), victim.getBoundingBox())) {
				mount.hit[index] = true;
				hit(owner, victim);
			}
		}
	}

	static void hit(ServerPlayer owner, LivingEntity victim) {
		if (ResourceBreaks.preventsCombat(owner)) return;
		float base = (float) owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.25F;
		if (base <= 0) return;
		float amount = CombatResources.resolve(victim, owner, Map.of(Channel.EROSION, base));
		if (amount > 0) CombatShields.hurtResolved(owner.level(), victim,
				owner.damageSources().source(PLAYER_SKILL_EROSION, owner, owner), amount);
	}

	private void attack(ServerPlayer owner) {
		long now = owner.level().getGameTime();
		if (now == lastInput || ResourceBreaks.preventsCombat(owner)) return;
		lastInput = now;
		var inventory = CuriosApi.getCuriosInventory(owner).orElse(null);
		if (inventory == null) return;
		Mount chosen = null;
		int index = -1;
		int count = 0;
		for (var worn : inventory.findCurios(stack -> stack.is(GiftItems.BACK.get()))) {
			var slot = worn.slotContext();
			if (slot.cosmetic()) continue;
			var mount = mounts.get(new Slot(slot.identifier(), slot.index()));
			if (mount == null || now - mount.touched > 1 || GeoItem.getId(worn.stack()) != mount.identity) continue;
			int candidate = mount.select(now, owner.getRandom());
			if (candidate >= 0 && owner.getRandom().nextInt(++count) == 0) {
				chosen = mount;
				index = candidate;
			}
		}
		if (chosen == null) return;
		var target = selectTarget(owner);
		chosen.begin(index, now, target == null ? -1 : target.getId(), target == null ? owner.getUUID() : target.getUUID());
		publish(owner);
	}

	private static boolean valid(ServerPlayer owner, LivingEntity target) {
		return target != null && target != owner && target.level() == owner.level() && target.isAlive() && !target.isSpectator()
				&& owner.distanceToSqr(target) <= RANGE * RANGE && owner.canAttack(target) && !owner.isAlliedTo(target)
				&& !CombatRelations.get(owner.level().getServer()).allied(owner.getUUID(), target.getUUID()) && owner.hasLineOfSight(target);
	}

	private static LivingEntity selectTarget(ServerPlayer owner) {
		if (valid(owner, owner.getLastHurtByMob())) return owner.getLastHurtByMob();
		if (valid(owner, owner.getLastHurtMob())) return owner.getLastHurtMob();
		ServerLevel level = owner.level();
		var relations = CombatRelations.get(level.getServer());
		return level.getEntitiesOfClass(LivingEntity.class, owner.getBoundingBox().inflate(RANGE), entity ->
				(entity instanceof Enemy || entity instanceof Mob mob && mob.getTarget() == owner
						|| relations.enemies(owner.getUUID(), entity.getUUID())) && valid(owner, entity))
				.stream().min(Comparator.comparingDouble(owner::distanceToSqr)).orElse(null);
	}
}
