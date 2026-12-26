/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import net.minecraft.core.IdMapper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.milkycloud.lobbybridge.VanillaIds;

@Mixin(value = IdMapper.class, remap = false)
public abstract class IdMapperMixin {
    @Inject(method = "byId(I)Ljava/lang/Object;", at = @At("HEAD"), cancellable = true, remap = false)
    private void lobbypass$byId(int id, CallbackInfoReturnable<Object> cir) {
        if ((Object) this == Block.BLOCK_STATE_REGISTRY && VanillaIds.blocksActive()) {
            cir.setReturnValue(VanillaIds.state(id));
        }
    }

    @Inject(method = "getId(Ljava/lang/Object;)I", at = @At("HEAD"), cancellable = true, remap = false)
    private void lobbypass$getId(Object value, CallbackInfoReturnable<Integer> cir) {
        if ((Object) this == Block.BLOCK_STATE_REGISTRY && VanillaIds.blocksActive() && value instanceof BlockState state) {
            cir.setReturnValue(VanillaIds.stateId(state));
        }
    }

    @Inject(method = "size()I", at = @At("HEAD"), cancellable = true, remap = false)
    private void lobbypass$size(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this == Block.BLOCK_STATE_REGISTRY && VanillaIds.blocksActive()) {
            cir.setReturnValue(VanillaIds.stateCount());
        }
    }
}
