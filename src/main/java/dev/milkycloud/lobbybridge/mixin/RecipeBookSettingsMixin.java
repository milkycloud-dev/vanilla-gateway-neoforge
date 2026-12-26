/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import java.util.Arrays;
import java.util.Map;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.stats.RecipeBookSettings;
import net.minecraft.world.inventory.RecipeBookType;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.milkycloud.lobbybridge.LobbyPass;

@Mixin(value = RecipeBookSettings.class, remap = false)
public abstract class RecipeBookSettingsMixin {
    @Redirect(
        method = "read(Lnet/minecraft/network/FriendlyByteBuf;)Lnet/minecraft/stats/RecipeBookSettings;",
        at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/CommonHooks;getFilteredRecipeBookTypeValues()[Lnet/minecraft/world/inventory/RecipeBookType;"),
        remap = false
    )
    private static RecipeBookType[] lobbypass$vanillaTypes() {
        RecipeBookType[] all = CommonHooks.getFilteredRecipeBookTypeValues();
        if (!LobbyPass.vanillaActive()) {
            return all;
        }
        return Arrays.stream(all)
            .filter(t -> t == RecipeBookType.CRAFTING || t == RecipeBookType.FURNACE
                || t == RecipeBookType.BLAST_FURNACE || t == RecipeBookType.SMOKER)
            .toArray(RecipeBookType[]::new);
    }

    @Inject(method = "read(Lnet/minecraft/network/FriendlyByteBuf;)Lnet/minecraft/stats/RecipeBookSettings;", at = @At("RETURN"), remap = false)
    private static void lobbypass$fillModdedTypes(FriendlyByteBuf buf, CallbackInfoReturnable<RecipeBookSettings> cir) {
        if (!LobbyPass.vanillaActive()) {
            return;
        }
        Map<RecipeBookType, Object> read = ((RecipeBookSettingsAccessor) (Object) cir.getReturnValue()).lobbypass$states();
        Map<RecipeBookType, Object> defaults = ((RecipeBookSettingsAccessor) (Object) new RecipeBookSettings()).lobbypass$states();
        for (Map.Entry<RecipeBookType, Object> e : defaults.entrySet()) {
            read.putIfAbsent(e.getKey(), e.getValue());
        }
    }
}
