package com.monstersrush.entity;

import com.monstersrush.game.logic.HealthBarLogic;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

/**
 * Keeps a mob's name tag in sync with a colored health bar, e.g.
 * {@code ███████░░░ 14/20}. Synced automatically by vanilla because the name is
 * stored in entity data; no custom renderer or packet is needed.
 */
public final class MonsterHealthBar {
	private MonsterHealthBar() {
	}

	/** Updates the entity's custom name only when the displayed value changes. */
	public static void update(LivingEntity entity) {
		Component desired = Component.literal(format(entity.getHealth(), entity.getMaxHealth()));
		if (!desired.equals(entity.getCustomName())) {
			entity.setCustomName(desired);
		}
		if (!entity.isCustomNameVisible()) {
			entity.setCustomNameVisible(true);
		}
	}

	/** Builds the colored bar plus numeric HP text. */
	public static String format(float health, float maxHealth) {
		int filled = HealthBarLogic.filledSegments(health, maxHealth);
		int empty = HealthBarLogic.SEGMENTS - filled;
		int shownHealth = Math.max(0, Math.round(health));
		int shownMax = Math.max(1, Math.round(maxHealth));
		return HealthBarLogic.colorCode(health, maxHealth)
			+ "█".repeat(filled)
			+ "§7"
			+ "░".repeat(empty)
			+ " §f"
			+ shownHealth + "/" + shownMax;
	}
}
