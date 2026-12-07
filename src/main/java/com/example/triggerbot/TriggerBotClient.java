package com.example.triggerbot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class TriggerBotClient implements ClientModInitializer {

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("triggerbot", "main"));

    private static KeyBinding toggleKey;
    private static boolean enabled = false;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.triggerbot.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient mc) {
        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            if (mc.player != null) {
                Text msg = enabled
                        ? Text.literal("TriggerBot: ON").formatted(Formatting.GREEN)
                        : Text.literal("TriggerBot: OFF").formatted(Formatting.RED);
                mc.player.sendMessage(msg, true);
            }
        }

        if (!enabled) return;

        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null || mc.isPaused()) return;
        if (!player.isAlive() || player.isSpectator()) return;
        if (TriggerBotConfig.pauseWhileUsingItem && player.isUsingItem()) return;

        if (!(mc.crosshairTarget instanceof EntityHitResult hit)
                || hit.getType() != HitResult.Type.ENTITY) return;

        Entity target = hit.getEntity();
        if (!isValidTarget(player, target)) return;

        if (player.getAttackCooldownProgress(0.5f) < TriggerBotConfig.minCooldown) return;
        if (!CritLogic.shouldAttackNow(player)) return;

        mc.interactionManager.attackEntity(player, target);
        player.swingHand(Hand.MAIN_HAND);
    }

    private boolean isValidTarget(ClientPlayerEntity self, Entity target) {
        if (target == self) return false;
        if (!(target instanceof LivingEntity living)) return false;
        if (target instanceof ArmorStandEntity) return false;
        if (!living.isAlive() || living.getHealth() <= 0.0f) return false;
        if (living.isInvulnerable() || living.isSpectator()) return false;
        if (TriggerBotConfig.ignoreTeammates && self.isTeammate(target)) return false;

        return switch (TriggerBotConfig.targetMode) {
            case PLAYERS_ONLY -> target instanceof PlayerEntity;
            case ALL_MOBS -> true;
        };
    }
}
