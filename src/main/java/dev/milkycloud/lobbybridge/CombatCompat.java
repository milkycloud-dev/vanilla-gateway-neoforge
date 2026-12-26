/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge;

import java.lang.reflect.Field;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.connection.ConnectionType;

public final class CombatCompat {
    public static final boolean TRACE = Boolean.getBoolean("vanillagateway.traceCombat");

    private CombatCompat() {
    }

    public static void onLogin(Connection connection, ConnectionType type) {
        boolean vanilla = LobbyPass.ownsVanilla(connection) && type == ConnectionType.OTHER;
        if (TRACE) {
            LobbyPass.LOG.info("LobbyPass combat: login type={} compatibility={}", type, vanilla);
        }
        if (!vanilla) {
            return;
        }
        // A proxy can reconfigure without Minecraft.disconnect(Screen). Mirror Better Combat
        // 2.4.0's disconnect reset. Its next config sync enables it again on a modded backend.
        try {
            Field enabled = Class.forName("net.bettercombat.client.BetterCombatClientMod").getField("ENABLED");
            if (enabled.getBoolean(null)) {
                enabled.setBoolean(null, false);
                LobbyPass.LOG.info("LobbyPass combat: reset stale Better Combat state on vanilla login");
            }
        } catch (ClassNotFoundException absent) {
            // Optional client mod.
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            LobbyPass.LOG.warn("LobbyPass combat: Better Combat reset unavailable", e);
        }
    }

    public static void click(Minecraft game) {
        if (game.player == null) {
            return;
        }
        String target = game.hitResult instanceof EntityHitResult hit
            ? BuiltInRegistries.ENTITY_TYPE.getKey(hit.getEntity().getType()) + "#" + hit.getEntity().getId()
            : game.hitResult == null ? "none" : game.hitResult.getType().name();
        LobbyPass.LOG.info("LobbyPass combat: click item={} target={} strength={} spectator={} busy={}",
            BuiltInRegistries.ITEM.getKey(game.player.getMainHandItem().getItem()), target,
            game.player.getAttackStrengthScale(0), game.player.isSpectator(), game.player.isHandsBusy());
    }

    public static final ServerboundInteractPacket.Handler INTERACTIONS = new ServerboundInteractPacket.Handler() {
        public void onInteraction(InteractionHand hand) {}
        public void onInteraction(InteractionHand hand, Vec3 point) {}
        public void onAttack() {
            LobbyPass.LOG.info("LobbyPass combat: vanilla ATTACK submitted");
        }
    };

    public static void damage(ClientboundDamageEventPacket event) {
        var player = Minecraft.getInstance().player;
        if (player != null && event.sourceCauseId() == player.getId()) {
            LobbyPass.LOG.info("LobbyPass combat: server damage event target=#{}", event.entityId());
        }
    }
}
