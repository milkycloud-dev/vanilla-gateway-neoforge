/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.milkycloud.lobbybridge.VanillaIds;

@Mixin(value = MappedRegistry.class, remap = false)
public abstract class MappedRegistryMixin {
    @Inject(method = "byId(I)Ljava/lang/Object;", at = @At("HEAD"), cancellable = true, remap = false)
    private void lobbypass$byId(int id, CallbackInfoReturnable<Object> cir) {
        VanillaIds.Table t = VanillaIds.table((MappedRegistry<?>) (Object) this);
        if (t != null) {
            cir.setReturnValue(VanillaIds.value(t, id));
        }
    }

    @Inject(method = "getHolder(I)Ljava/util/Optional;", at = @At("HEAD"), cancellable = true, remap = false)
    private void lobbypass$getHolder(int id, CallbackInfoReturnable<Optional<Holder.Reference<?>>> cir) {
        VanillaIds.Table t = VanillaIds.table((MappedRegistry<?>) (Object) this);
        if (t != null) {
            cir.setReturnValue(VanillaIds.holder(t, id));
        }
    }

    @Inject(method = "getId(Ljava/lang/Object;)I", at = @At("HEAD"), cancellable = true, remap = false)
    private void lobbypass$getId(Object value, CallbackInfoReturnable<Integer> cir) {
        VanillaIds.Table t = VanillaIds.table((MappedRegistry<?>) (Object) this);
        if (t != null) {
            cir.setReturnValue(VanillaIds.id(t, value));
        }
    }
}
