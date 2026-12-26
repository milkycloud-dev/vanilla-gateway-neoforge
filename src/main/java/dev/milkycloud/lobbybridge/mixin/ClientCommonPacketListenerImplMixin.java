/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.milkycloud.lobbybridge.CombatCompat;
import dev.milkycloud.lobbybridge.LobbyPass;

@Mixin(value = ClientCommonPacketListenerImpl.class, remap = false)
public abstract class ClientCommonPacketListenerImplMixin {
    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void lobbypass$send(Packet<?> packet, CallbackInfo ci) {
        if (packet instanceof ServerboundCustomPayloadPacket custom) {
            var id = custom.payload().type().id();
            boolean dropped = LobbyPass.dropServerbound(((ICommonPacketListener) (Object) this).getConnection(), id);
            if (CombatCompat.TRACE && id.toString().equals("bettercombat:c2s_request_attack")) {
                LobbyPass.LOG.info("LobbyPass combat: Better Combat request dropped={}", dropped);
            }
            if (dropped) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("RETURN"), remap = false)
    private void lobbypass$traceAttack(Packet<?> packet, CallbackInfo ci) {
        if (CombatCompat.TRACE && packet instanceof ServerboundInteractPacket interact) {
            interact.dispatch(CombatCompat.INTERACTIONS);
        }
    }

    @Inject(method = "onPacketError(Lnet/minecraft/network/protocol/Packet;Ljava/lang/Exception;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void lobbypass$packetError(Packet<?> packet, Exception error, CallbackInfo ci) {
        if (LobbyPass.passed(((ICommonPacketListener) (Object) this).getConnection())) {
            LobbyPass.handlerFailed(packet, error);
            ci.cancel();
        }
    }
}
