package dev.shieldstatus.itest;

import dev.shieldstatus.HudModel;
import dev.shieldstatus.ShieldStatusMod;
import java.lang.reflect.Field;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.function.Consumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Development-only driver that plays a scripted PvP scenario on a real client and logs what the HUD model says.
 * Roles: defender (holds a shield) and attacker (hits the defender with a sword, then an axe).
 */
public final class ItestMod implements ClientModInitializer {
    private static final String ROLE = System.getProperty("shieldstatus.itest.role", "");
    private static final boolean NEW_ITEM_SYNTAX = Boolean.getBoolean("shieldstatus.itest.components");
    private static final String OTHER = ROLE.equals("defender") ? "Attacker" : "Defender";

    private int t = -1;
    private String lastLine = "";
    private int attackCooldown;
    private int attackerPhase;
    private int hits;
    private int missing;
    private boolean sawOpponent;

    @Override
    public void onInitializeClient() {
        if (ROLE.isEmpty()) {
            return;
        }
        if (ROLE.equals("smoke")) {
            ClientTickEvents.END_CLIENT_TICK.register(this::smoke);
            return;
        }
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private int smokeTicks;

    private void smoke(Minecraft mc) {
        smokeTicks++;
        try {
            if (smokeTicks == 100) {
                Class.forName("net.minecraft.client.multiplayer.ClientPacketListener");
                log("SMOKE mixin target loaded, injection applied without error");
            } else if (smokeTicks == 110) {
                dev.shieldstatus.ItestBridge.openConfig(mc);
                log("SMOKE config screen opened");
            } else if (smokeTicks == 170) {
                dev.shieldstatus.ItestBridge.closeScreen(mc);
                log("SMOKE config screen closed, DONE");
                mc.stop();
            }
        } catch (Throwable e) {
            ShieldStatusMod.LOGGER.error("ITEST SMOKE FAILED", e);
            mc.stop();
        }
    }

    private boolean sawDisabledShot;
    private boolean sawOppShot;

    private void shot(Minecraft mc, String name) {
        try {
            Class<?> c = Class.forName("net.minecraft.client.Screenshot");
            for (Method m : c.getMethods()) {
                if (!m.getName().equals("grab") || !Modifier.isStatic(m.getModifiers())) {
                    continue;
                }
                Class<?>[] pt = m.getParameterTypes();
                Object[] args = new Object[pt.length];
                boolean ok = true;
                boolean named = false;
                for (int i = 0; i < pt.length; i++) {
                    if (pt[i] == File.class) {
                        args[i] = mc.gameDirectory;
                    } else if (pt[i] == String.class) {
                        args[i] = name + ".png";
                        named = true;
                    } else if (pt[i] == Consumer.class) {
                        args[i] = (Consumer<Object>) o -> { };
                    } else if (pt[i] == int.class) {
                        args[i] = 1;
                    } else if (pt[i].getSimpleName().equals("RenderTarget")) {
                        args[i] = mc.getMainRenderTarget();
                    } else {
                        ok = false;
                    }
                }
                if (ok && named) {
                    m.invoke(null, args);
                    log("SHOT " + name);
                    return;
                }
            }
            log("SHOT-FAIL no usable Screenshot.grab overload for " + name);
        } catch (Throwable e) {
            log("SHOT-FAIL " + name + " " + e);
        }
    }

    private void guiScale(Minecraft mc, int n) {
        try {
            mc.options.guiScale().set(n);
            Method m = Minecraft.class.getMethod("resizeDisplay");
            m.invoke(mc);
            log("GUISCALE " + n + " window=" + mc.getWindow().getWidth() + "x" + mc.getWindow().getHeight() + " scaled=" + mc.getWindow().getGuiScaledWidth() + "x" + mc.getWindow().getGuiScaledHeight());
        } catch (Throwable e) {
            log("GUISCALE-FAIL " + e);
        }
    }

    private void log(String s) {
        ShieldStatusMod.LOGGER.info("ITEST[{}] t={} {}", ROLE, t, s);
    }

    private void cmd(Minecraft mc, String c) {
        log("cmd " + c);
        mc.player.connection.sendCommand(c);
    }

    private void snapshotLog() {
        HudModel m = ShieldStatusMod.MODEL;
        StringBuilder sb = new StringBuilder();
        sb.append("status=").append(m.status).append(" cd=").append(m.countdown).append(" off=").append(m.offhand)
                .append(" dur=").append(m.durabilityText).append(" low=").append(m.durabilityLow).append(" opp=").append(m.opponentCount);
        for (int i = 0; i < m.opponentCount; i++) {
            sb.append(" [").append(m.opponentText[i]).append("]");
        }
        String line = sb.toString();
        if (!line.equals(lastLine)) {
            lastLine = line;
            log("STATE " + line);
        }
    }

    private void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            return;
        }
        t++;
        snapshotLog();
        try {
            if (ROLE.equals("defender")) {
                defender(mc, p);
            } else {
                attacker(mc, p);
            }
        } catch (Throwable e) {
            ShieldStatusMod.LOGGER.error("ITEST failure", e);
            mc.stop();
        }
    }

    private void defender(Minecraft mc, LocalPlayer p) {
        if (p.isDeadOrDying() && t != 861 && t != 862 && (t < 861 || t > 905)) {
            log("UNEXPECTED DEATH, respawning");
            p.respawn();
        }
        switch (t) {
            case 20 -> log("PHASE start (expect HIDDEN, no shield)");
            case 30 -> cmd(mc, "gamemode survival");
            case 40 -> cmd(mc, "clear");
            case 45 -> cmd(mc, "effect give @s minecraft:resistance 1000000 3 true");
            case 50 -> cmd(mc, "tp @s 0 -60 0");
            case 70 -> log("PHASE give shield mainhand (expect READY)");
            case 71 -> cmd(mc, "give @s minecraft:shield");
            case 85 -> shot(mc, "d-ready");
            case 100 -> log("PHASE raise shield (expect BLOCKING)");
            case 101 -> mc.options.keyUse.setDown(true);
            case 130 -> shot(mc, "d-blocking");
            case 400 -> {
                log("PHASE release; move shield to offhand");
                mc.options.keyUse.setDown(false);
                cmd(mc, "clear");
            }
            case 410 -> cmd(mc, "item replace entity @s weapon.offhand with minecraft:shield");
            case 430 -> shot(mc, "d-offhand-ready");
            case 440 -> log("PHASE raise offhand shield");
            case 441 -> mc.options.keyUse.setDown(true);
            case 800 -> {
                mc.options.keyUse.setDown(false);
                log("PHASE damaged shield (expect low durability)");
                cmd(mc, "clear");
            }
            case 810 -> cmd(mc, NEW_ITEM_SYNTAX
                    ? "item replace entity @s weapon.offhand with minecraft:shield[minecraft:damage=300]"
                    : "item replace entity @s weapon.offhand with minecraft:shield{Damage:300}");
            case 815 -> shot(mc, "d-lowdur");
            case 860 -> log("PHASE kill and respawn");
            case 861 -> cmd(mc, "kill @s");
            case 900 -> {
                if (p.isDeadOrDying()) {
                    p.respawn();
                }
            }
            case 905 -> cmd(mc, "effect give @s minecraft:resistance 1000000 3 true");
            case 960 -> log("PHASE after respawn (expect HIDDEN)");
            case 970 -> cmd(mc, "execute in minecraft:the_nether run tp @s 0 100 0");
            case 1030 -> log("PHASE dimension changed (state must have been reset)");
            case 1040 -> cmd(mc, "execute in minecraft:overworld run tp @s 0 -60 0");
            case 1100 -> {
                ShieldStatusMod.config.style = 1;
                log("PHASE config style=bar during play");
                cmd(mc, "give @s minecraft:shield");
            }
            case 1130 -> shot(mc, "d-style-bar");
            case 1140 -> {
                ShieldStatusMod.config.style = 0;
                log("PHASE config style=minimal");
            }
            case 1170 -> shot(mc, "d-style-minimal");
            case 1180 -> ShieldStatusMod.config.style = 2;
            case 1190 -> guiScale(mc, 4);
            case 1220 -> shot(mc, "d-scale4");
            case 1230 -> dev.shieldstatus.ItestBridge.openConfig(mc);
            case 1260 -> shot(mc, "d-config-scale4");
            case 1270 -> guiScale(mc, 2);
            case 1300 -> shot(mc, "d-config-scale2");
            case 1310 -> {
                dev.shieldstatus.ItestBridge.closeScreen(mc);
                guiScale(mc, 0);
            }
            case 1340 -> {
                log("DONE");
                mc.stop();
            }
            default -> {
            }
        }
    }

    private Player find(Minecraft mc, String name) {
        for (Player o : mc.level.players()) {
            if (o.getName().getString().equals(name)) {
                return o;
            }
        }
        return null;
    }

    private void select(LocalPlayer p, int slot) throws Exception {
        Object inv = p.getInventory();
        try {
            Method m = inv.getClass().getMethod("setSelectedSlot", int.class);
            m.invoke(inv, slot);
        } catch (NoSuchMethodException e) {
            Field f = inv.getClass().getField("selected");
            f.setInt(inv, slot);
        }
    }

    private void attacker(Minecraft mc, LocalPlayer p) throws Exception {
        switch (t) {
            case 30 -> cmd(mc, "gamemode survival");
            case 40 -> cmd(mc, "clear");
            case 50 -> cmd(mc, "give @s minecraft:iron_sword");
            case 55 -> cmd(mc, "give @s minecraft:diamond_axe");
            case 60 -> cmd(mc, "tp @s 0 -60 0");
            default -> {
            }
        }
        if (t < 90) {
            return;
        }
        Player d = find(mc, OTHER);
        if (d == null) {
            if (hits > 0 && ++missing > 60) {
                log("DONE defender gone sawOpponent=" + sawOpponent + " hits=" + hits);
                mc.stop();
            }
            return;
        }
        missing = 0;
        double dx = d.getX() - p.getX();
        double dy = d.getEyeY() - p.getEyeY();
        double dz = d.getZ() - p.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        p.setYRot((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
        p.setXRot((float) -Math.toDegrees(Math.atan2(dy, dist)));
        if (dist > 2.5 && t % 20 == 0) {
            cmd(mc, "tp @s " + OTHER);
        }
        if (ShieldStatusMod.MODEL.opponentCount > 0) {
            sawOpponent = true;
            if (!sawOppShot) {
                sawOppShot = true;
                shot(mc, "a-opponent-timer");
            }
        }
        if (attackCooldown > 0) {
            attackCooldown--;
            return;
        }
        if (dist > 3.5 || !d.isBlocking()) {
            return;
        }
        // phase 0: sword hits must not start a timer; phase 1: axe hits should
        int slot = attackerPhase == 0 ? 0 : 1;
        select(p, slot);
        mc.gameMode.attack(p, d);
        hits++;
        log("ATTACK #" + hits + " with " + (slot == 0 ? "sword" : "axe") + " opp=" + ShieldStatusMod.MODEL.opponentCount);
        attackCooldown = 25;
        if (attackerPhase == 0 && hits >= 2) {
            attackerPhase = 1;
            log("PHASE axe");
        }
        if (hits >= 10 && attackerPhase == 1) {
            log("DONE sawOpponent=" + sawOpponent);
            mc.stop();
        }
    }
}
