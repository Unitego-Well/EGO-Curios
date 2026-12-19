package org.unitego.egocurios;

import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

import java.util.HashMap;
import java.util.Map;

final class HealingTimers {
	private static final int INTERVAL_TICKS = 100;

	static void tick(SlotContext context, ItemStack stack, boolean removed) {
		var wearer = context.entity();
		if (removed || !wearer.isAlive() || wearer.getHealth() >= wearer.getMaxHealth()) {
			unequip(context);
			return;
		}

		var state = wearer.getData(GiftEffects.HEALING);
		var timers = state.slots.computeIfAbsent(context.identifier(), slot -> new HashMap<>());
		var timer = timers.get(context.index());
		if (timer == null || timer.stack != stack) {
			timer = new Timer(stack);
			timers.put(context.index(), timer);
		}

		if (++timer.elapsed >= INTERVAL_TICKS) {
			timer.elapsed = 0;
			wearer.heal(1.0F);
		}
	}

	private static void unequip(SlotContext context) {
		var wearer = context.entity();
		var state = wearer.getExistingDataOrNull(GiftEffects.HEALING);
		if (state == null) {
			return;
		}

		var timers = state.slots.get(context.identifier());
		if (timers == null) {
			return;
		}

		timers.remove(context.index());
		if (timers.isEmpty()) {
			state.slots.remove(context.identifier());
		}
		if (state.slots.isEmpty()) {
			wearer.removeData(GiftEffects.HEALING);
		}
	}

	private final Map<String, Map<Integer, Timer>> slots = new HashMap<>();

	private static final class Timer {
		private final ItemStack stack;
		private int elapsed;

		private Timer(ItemStack stack) {
			this.stack = stack;
		}
	}
}
