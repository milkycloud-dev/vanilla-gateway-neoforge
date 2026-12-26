/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.RegistryDataLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import dev.milkycloud.lobbybridge.LobbyPass;

@Mixin(value = RegistryDataLoader.class, remap = false)
public abstract class RegistryDataLoaderMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Redirect(
        method = "loadContentsFromNetwork(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceProvider;Lnet/minecraft/resources/RegistryOps$RegistryInfoLookup;Lnet/minecraft/core/WritableRegistry;Lcom/mojang/serialization/Decoder;Ljava/util/Map;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Decoder;parse(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;"),
        remap = false
    )
    private static DataResult lobbypass$parse(Decoder decoder, DynamicOps ops, Object input) {
        DataResult first = decoder.parse(ops, input);
        if (first.result().isPresent() || !LobbyPass.vanillaActive() || !(input instanceof CompoundTag tag)) {
            return first;
        }
        for (String key : tag.getAllKeys()) {
            CompoundTag copy = tag.copy();
            copy.remove(key);
            DataResult retry = decoder.parse(ops, copy);
            if (retry.result().isPresent()) {
                LobbyPass.registryFieldDropped(key, tag);
                return retry;
            }
        }
        return first;
    }
}
