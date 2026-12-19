package org.unitego.egocurios;

import com.geckolib.animatable.GeoItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.unitego.seedoflight.api.animation.BoneChain;
import org.unitego.seedoflight.api.animation.pose.LcAnimationClip;
import org.unitego.seedoflight.api.animation.pose.LcSkeletalPose;
import org.unitego.seedoflight.api.animation.pose.LcSkeleton;
import org.unitego.seedoflight.api.transform.LcTransform;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

record BackMotion(long identity, int clip, long start, int targetId, UUID target) {
	private static final List<String> SLOTS = List.of(GiftItems.LEFT_BACK, GiftItems.RIGHT_BACK);
	static final int FIRST = 12;
	static final int LAST = 15;
	static final int DURATION = 25;
	static final StreamCodec<ByteBuf, List<BackMotion>> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_LONG, BackMotion::identity, ByteBufCodecs.VAR_INT, BackMotion::clip,
			ByteBufCodecs.VAR_LONG, BackMotion::start, ByteBufCodecs.VAR_INT, BackMotion::targetId,
			UUIDUtil.STREAM_CODEC, BackMotion::target, BackMotion::new).apply(ByteBufCodecs.list(64));

	private static final class Rig {
		static final LcSkeleton MODEL = LcSkeleton.parse(read("models", ".geo.json"));
		static final LcAnimationClip.Batch CLIPS = LcAnimationClip.parseAll(read("animations", ".animation.json"));
		static final List<BoneChain> CHAINS = BackCompanion.CLIPS.stream().map(Rig::chain).toList();
		static final LcSkeletalPose LEFT = mask(true);
		static final LcSkeletalPose RIGHT = mask(false);

		private static String read(String folder, String suffix) {
			var path = "/assets/lobecorp/geckolib/" + folder + "/curio/comprehension_back_curios" + suffix;
			try (var stream = Objects.requireNonNull(BackMotion.class.getResourceAsStream(path), path)) {
				return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
			} catch (IOException exception) {
				throw new UncheckedIOException(exception);
			}
		}

		private static BoneChain chain(String clip) {
			var base = base(clip);
			var names = new ArrayList<String>();
			names.add(base + "_root");
			names.add(base);
			for (int index = 2; index <= 7; index++) names.add(base + index);
			return new BoneChain(MODEL, names);
		}
	}

	private static String base(String clip) {
		return (clip.startsWith("left_") ? "right_" : "left_")
				+ clip.substring(clip.indexOf('_') + 1, clip.lastIndexOf('_')) + "_tentacle";
	}

	static LcTransform root(LivingEntity owner, Vec3 position) {
		double scale = owner.getScale();
		return new LcTransform(position, new Quaternionf().rotationY((float) Math.toRadians(-owner.yBodyRot)),
				new Vec3(scale, scale, scale));
	}

	private LcSkeletalPose sample(double ticks, LcTransform root, Vec3 goal) {
		var motion = Rig.CLIPS.clips().get(BackCompanion.CLIPS.get(clip));
		var pose = motion.sample(ticks / 20, query -> 0);
		if (goal == null || ticks <= FIRST - 4 || ticks >= LAST + 4) return pose;
		var chain = Rig.CHAINS.get(clip);
		double weight = Math.clamp(Math.min(ticks - FIRST + 4, LAST + 4 - ticks) / 4, 0, 1);
		return chain.reach(pose, root, chain.tip(pose, root).lerp(goal, weight));
	}

	Vec3 tip(double age, LcTransform root, Vec3 center) {
		return Rig.CHAINS.get(clip).tip(sample(age, root, center), root);
	}

	boolean touches(int tick, LcTransform root, AABB bounds) {
		if (tick < FIRST || tick > LAST) return false;
		var center = bounds.getCenter();
		Vec3 previous = null;
		for (int step = tick == FIRST ? 4 : 0; step <= 4; step++) {
			var tip = tip(tick - 1 + step / 4.0, root, center);
			if (BoneChain.touches(previous == null ? tip : previous, tip, bounds, 0.15)) return true;
			previous = tip;
		}
		return false;
	}

	private static LcSkeletalPose mask(boolean left) {
		var pose = LcSkeletalPose.empty();
		for (int index = left ? 3 : 0; index < (left ? 6 : 3); index++) {
			pose = pose.withBone(base(BackCompanion.CLIPS.get(index)) + "_root",
					new LcTransform(Vec3.ZERO, new Quaternionf(), Vec3.ZERO));
		}
		return pose;
	}

	// 只用当前槽内容跳过无背饰玩家的模型提取，最终外观由 Curios 的渲染快照决定。
	static boolean hasBack(ICuriosItemHandler inventory) {
		var slots = inventory.getCurios();
		var back = GiftItems.BACK.get();
		for (var name : SLOTS) {
			var slot = slots.get(name);
			if (slot == null) continue;
			var equipped = slot.getStacks();
			var cosmetic = slot.getCosmeticStacks();
			for (int index = 0; index < equipped.getSlots(); index++) {
				if (equipped.getStackInSlot(index).is(back) || cosmetic.getStackInSlot(index).is(back)) return true;
			}
		}
		return false;
	}

	static boolean visible(SlotResult slot) {
		var context = slot.slotContext();
		return SLOTS.contains(context.identifier()) && (context.cosmetic() || context.visible())
				&& slot.stack().is(GiftItems.BACK.get());
	}

	static LcSkeletalPose render(ItemStack stack, SlotContext slot, float partial) {
		var owner = slot.entity();
		boolean left = slot.identifier().equals(GiftItems.LEFT_BACK);
		var pose = left ? Rig.LEFT : Rig.RIGHT;
		var active = owner.getExistingDataOrNull(BackCompanion.MOTIONS);
		if (active == null) return pose;
		var level = owner.level();
		var root = root(owner, owner.getPosition(partial));
		for (var motion : active) {
			double age = level.getGameTime() - motion.start + partial;
			if (age < 0 || age >= DURATION || motion.identity != GeoItem.getId(stack) || left != (motion.clip < 3)) continue;
			var entity = level.getEntity(motion.targetId);
			var goal = entity != null && entity.getUUID().equals(motion.target)
					? entity.getBoundingBox().getCenter().add(entity.getPosition(partial).subtract(entity.position())) : null;
			pose = pose.overlay(motion.sample(age, root, goal));
		}
		return pose;
	}
}
