package com.astralis.client.hud;

import com.astralis.registry.AstralisAttachments;
import com.astralis.registry.AstralisItems;
import com.astralis.registry.AstralisWorldgen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class AstralResonanceHud {
	private AstralResonanceHud() {}

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null) {
			return;
		}

		int resonance = player.getAttachedOrCreate(AstralisAttachments.ASTRAL_RESONANCE);
		boolean inRift = player.level().dimension().equals(AstralisWorldgen.ASTRAL_RIFT_LEVEL);
		boolean relevant = inRift
			|| isAstralisGear(player.getMainHandItem())
			|| isAstralisGear(player.getOffhandItem())
			|| isAstralisGear(player.getItemBySlot(EquipmentSlot.HEAD))
			|| isAstralisGear(player.getItemBySlot(EquipmentSlot.CHEST))
			|| resonance != 100;

		if (!relevant) {
			return;
		}

		int barWidth = 108;
		int barHeight = 9;
		int x = 12;
		int y = 12;

		float ratio = Math.max(0.0F, Math.min(1.0F, resonance / (float) AstralisAttachments.MAX_RESONANCE));
		int fillWidth = Math.round((barWidth - 2) * ratio);

		// Outer cosmic frame
		graphics.fill(x - 1, y - 1, x + barWidth + 1, y + barHeight + 1, 0xCC190B2E);
		graphics.outline(x - 1, y - 1, barWidth + 2, barHeight + 2, 0xFF7B4DFF);
		// Inner dark track
		graphics.fill(x, y, x + barWidth, y + barHeight, 0xDD0B0616);

		// Glowing gradient fill (violet -> cyan starlight)
		if (fillWidth > 0) {
			graphics.fillGradient(x + 1, y + 1, x + 1 + fillWidth, y + barHeight - 1, 0xFF47E6FF, 0xFFA44BFF);
		}

		String label = "\u2726 " + resonance + " / " + AstralisAttachments.MAX_RESONANCE;
		graphics.text(mc.font, label, x + 2, y + barHeight + 3, 0xFFD2F4FF, true);
	}

	private static boolean isAstralisGear(ItemStack stack) {
		if (stack.isEmpty()) return false;
		return stack.is(AstralisItems.STARLIGHT_STAFF)
			|| stack.is(AstralisItems.RIFT_BLINK_BLADE)
			|| stack.is(AstralisItems.CHRONO_HOURGLASS)
			|| stack.is(AstralisItems.ASTRAL_KEY)
			|| stack.is(AstralisItems.CELESTIAL_ASTROLABE)
			|| stack.is(AstralisItems.GRAVITY_TALISMAN)
			|| stack.is(AstralisItems.ASTRALITE_SWORD)
			|| stack.is(AstralisItems.ASTRALITE_PICKAXE)
			|| stack.is(AstralisItems.ASTRALITE_HELMET)
			|| stack.is(AstralisItems.ASTRALITE_CHESTPLATE)
			|| stack.is(AstralisItems.ASTRALITE_LEGGINGS)
			|| stack.is(AstralisItems.ASTRALITE_BOOTS);
	}
}
