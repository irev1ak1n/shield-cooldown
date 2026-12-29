package dev.shieldstatus;

import dev.shieldstatus.core.ShieldConfig;
import dev.shieldstatus.core.ShieldSnapshot;
import dev.shieldstatus.core.SessionState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ShieldStatusMod implements ClientModInitializer {
    public static final String ID = "shieldstatus";
    public static final Logger LOGGER = LoggerFactory.getLogger(ID);

    public static final SessionState STATE = new SessionState();
    public static final HudModel MODEL = new HudModel();
    public static ShieldConfig config = new ShieldConfig();

    private static KeyMapping configKey;
    private static long tick;
    private static Player lastPlayer;

    @Override
    public void onInitializeClient() {
        config = ConfigStore.load();
        configKey = Compat.registerConfigKey();
        ClientTickEvents.END_CLIENT_TICK.register(ShieldStatusMod::onTick);
        Compat.registerHud((gfx, w, h) -> HudRenderer.render(gfx, w, h, config, MODEL));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && entity instanceof Player && player == Minecraft.getInstance().player) {
                STATE.opponents.recordHit(entity.getId(), tick);
            }
            return InteractionResult.PASS;
        });
        LOGGER.info("ShieldStatus ready");
    }

    private static void onTick(Minecraft mc) {
        if (configKey != null) {
            while (configKey.consumeClick()) {
                Compat.setScreen(mc, Compat.createConfigScreen(Compat.currentScreen(mc)));
            }
        }
        tick++;
        Player player = mc.player;
        if (player == null || mc.level == null) {
            STATE.observeWorld(null);
            lastPlayer = null;
            MODEL.status = dev.shieldstatus.core.ShieldStatus.HIDDEN;
            MODEL.opponentCount = 0;
            return;
        }
        if (STATE.observeWorld(mc.level) || player != lastPlayer) {
            if (player != lastPlayer) {
                STATE.local.reset();
                STATE.opponents.clear();
            }
            lastPlayer = player;
        }

        STATE.local.update(sample(player));
        if (STATE.local.consumeBecameReady() && config.enabled && config.soundNotification) {
            Compat.playReadySound(config.soundVolumePercent / 100f);
        }
        if ((tick & 19) == 0) {
            STATE.opponents.prune(tick);
            STATE.opponents.retainAlive(id -> mc.level.getEntity(id) != null);
        }
        MODEL.update(STATE.local, STATE.opponents, config, tick);
        MODEL.hotbarSlot = Compat.selectedSlot(player);
        MODEL.offhandOnRight = Compat.offhandOnRight(mc);
    }

    private static ShieldSnapshot sample(Player p) {
        ItemStack main = p.getMainHandItem();
        ItemStack off = p.getOffhandItem();
        boolean blocking = p.isBlocking();
        ItemStack shield = null;
        boolean offhand = false;
        if (blocking && p.getUsedItemHand() == InteractionHand.OFF_HAND && off.is(Items.SHIELD)) {
            shield = off;
            offhand = true;
        } else if (main.is(Items.SHIELD)) {
            shield = main;
        } else if (off.is(Items.SHIELD)) {
            shield = off;
            offhand = true;
        }
        if (shield == null) {
            return ShieldSnapshot.NONE;
        }
        float cd = Compat.cooldownProgress(p, shield);
        return new ShieldSnapshot(true, offhand, blocking, cd, shield.getDamageValue(), shield.getMaxDamage());
    }

    /** Called when the game announces that a player's shield was disabled. */
    public static void onShieldDisabled(Player target) {
        Minecraft mc = Minecraft.getInstance();
        if (target == mc.player || !config.enabled || !config.opponentTracking) {
            return;
        }
        STATE.opponents.onShieldDisabled(target.getId(), target.getName().getString(), tick, config.opponentCooldownTicks());
    }
}
