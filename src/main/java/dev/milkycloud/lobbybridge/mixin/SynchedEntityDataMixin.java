/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import java.util.List;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import dev.milkycloud.lobbybridge.EntityDataIds;
import dev.milkycloud.lobbybridge.LobbyPass;

@Mixin(value = SynchedEntityData.class, remap = false)
public abstract class SynchedEntityDataMixin {
    @Shadow(remap = false)
    @Final
    private SyncedDataHolder entity;

    @Shadow(remap = false)
    private <T> void assignValue(SynchedEntityData.DataItem<T> item, SynchedEntityData.DataValue<?> value) {
    }

    @ModifyVariable(method = "assignValues(Ljava/util/List;)V", at = @At("HEAD"), argsOnly = true, remap = false)
    private List<SynchedEntityData.DataValue<?>> lobbypass$remap(List<SynchedEntityData.DataValue<?>> values) {
        if (!LobbyPass.vanillaActive()) {
            return values;
        }
        return EntityDataIds.remap(this.entity, values);
    }

    @Redirect(
        method = "assignValues(Ljava/util/List;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/syncher/SynchedEntityData;assignValue(Lnet/minecraft/network/syncher/SynchedEntityData$DataItem;Lnet/minecraft/network/syncher/SynchedEntityData$DataValue;)V"),
        remap = false
    )
    private void lobbypass$assign(SynchedEntityData self, SynchedEntityData.DataItem<?> item, SynchedEntityData.DataValue<?> value) {
        try {
            this.assignValue(item, value);
        } catch (IllegalStateException e) {
            if (!LobbyPass.vanillaActive()) {
                throw e;
            }
            LobbyPass.entityDataSkipped(this.entity, value.id());
        }
    }
}
