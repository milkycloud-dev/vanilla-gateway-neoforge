/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.configuration.CheckExtensibleEnums;
import net.neoforged.neoforge.network.configuration.CheckFeatureFlags;
import net.neoforged.neoforge.network.negotiation.NegotiationResult;
import net.neoforged.neoforge.network.registration.NetworkPayloadSetup;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.milkycloud.lobbybridge.LobbyPass;

@Mixin(value = NetworkRegistry.class, remap = false)
public abstract class NetworkRegistryMixin {
    @Unique
    private static final ThreadLocal<Boolean> lobbypass$allowed = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @Inject(
        method = "initializeOtherConnection(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;)V",
        at = @At("HEAD"),
        remap = false
    )
    private static void lobbypass$head(ClientConfigurationPacketListener listener, CallbackInfo ci) {
        boolean ok = LobbyPass.allowed(listener.getConnection());
        lobbypass$allowed.set(ok);
        if (!ok) {
            LobbyPass.markOther(listener.getConnection());
        }
        if (ok) {
            LobbyPass.markPassed(listener.getConnection());
            LobbyPass.LOG.info("LobbyPass: vanilla server {} is allowlisted, skipping NeoForge vanilla-server checks",
                listener.getConnection().getRemoteAddress());
        }
    }

    @Inject(
        method = "onNetworkQuery(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;)V",
        at = @At("HEAD"),
        remap = false
    )
    private static void lobbypass$query(ClientConfigurationPacketListener listener, CallbackInfo ci) {
        if (LobbyPass.passed(listener.getConnection())) {
            LobbyPass.LOG.info("LobbyPass: NeoForge network query on {}, switching connection to modded mode",
                listener.getConnection().getRemoteAddress());
        }
        LobbyPass.markOther(listener.getConnection());
    }

    @Inject(
        method = "initializeNeoForgeConnection(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;Lnet/neoforged/neoforge/network/registration/NetworkPayloadSetup;)V",
        at = @At("HEAD"),
        remap = false
    )
    private static void lobbypass$neoforge(ClientConfigurationPacketListener listener, NetworkPayloadSetup setup, CallbackInfo ci) {
        LobbyPass.markOther(listener.getConnection());
    }

    @Inject(
        method = "onConfigurationFinished(Lnet/neoforged/neoforge/common/extensions/ICommonPacketListener;)V",
        at = @At("HEAD"), remap = false
    )
    private static void lobbypass$finish(ICommonPacketListener listener, CallbackInfo ci) {
        if (listener instanceof ClientConfigurationPacketListener && listener.getConnectionType().isNeoForge()
            && LobbyPass.passed(listener.getConnection())) {
            LobbyPass.markOther(listener.getConnection());
        }
    }

    @Redirect(
        method = "initializeOtherConnection(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;)V",
        at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/network/negotiation/NegotiationResult;success()Z"),
        remap = false
    )
    private static boolean lobbypass$negotiation(NegotiationResult result) {
        if (result.success()) {
            return true;
        }
        if (lobbypass$allowed.get()) {
            LobbyPass.LOG.info("LobbyPass: ignoring required channels {}", result.failureReasons().keySet());
            return true;
        }
        return false;
    }

    @Redirect(
        method = "initializeOtherConnection(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;)V",
        at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/network/configuration/CheckExtensibleEnums;handleVanillaServerConnection(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;)Z"),
        remap = false
    )
    private static boolean lobbypass$enums(ClientConfigurationPacketListener listener) {
        if (lobbypass$allowed.get()) {
            LobbyPass.LOG.info("LobbyPass: skipping extensible enum check");
            return true;
        }
        return CheckExtensibleEnums.handleVanillaServerConnection(listener);
    }

    @Redirect(
        method = "initializeOtherConnection(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;)V",
        at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/network/configuration/CheckFeatureFlags;handleVanillaServerConnection(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;)Z"),
        remap = false
    )
    private static boolean lobbypass$flags(ClientConfigurationPacketListener listener) {
        if (lobbypass$allowed.get()) {
            LobbyPass.LOG.info("LobbyPass: skipping feature flag check");
            return true;
        }
        return CheckFeatureFlags.handleVanillaServerConnection(listener);
    }

    @Redirect(
        method = "initializeOtherConnection(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;send(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"),
        remap = false
    )
    private static void lobbypass$configRegister(ClientConfigurationPacketListener listener, CustomPacketPayload payload) {
        listener.send(LobbyPass.trim(listener.getConnection(), payload));
    }

    @Redirect(
        method = "onConfigurationFinished(Lnet/neoforged/neoforge/common/extensions/ICommonPacketListener;)V",
        at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/extensions/ICommonPacketListener;send(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"),
        remap = false
    )
    private static void lobbypass$playRegister(ICommonPacketListener listener, CustomPacketPayload payload) {
        listener.send(LobbyPass.trim(listener.getConnection(), payload));
    }
}
