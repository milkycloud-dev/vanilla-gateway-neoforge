/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.milkycloud.lobbybridge.LobbyPass;
import dev.milkycloud.lobbybridge.ModCompat;

@Mixin(value = LocalPlayer.class, remap = false)
public abstract class LocalPlayerMixin {
    @Inject(method = "aiStep()V", at = @At("HEAD"), remap = false)
    private void lobbypass$compat(CallbackInfo ci) {
        if (LobbyPass.vanillaActive()) {
            ModCompat.clientTick();
        }
    }
}
