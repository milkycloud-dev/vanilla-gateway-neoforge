package dev.milkycloud.lobbybridge.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.milkycloud.lobbybridge.CombatCompat;

@Mixin(value = Minecraft.class, priority = 1100, remap = false)
public abstract class MinecraftMixin {
    @Inject(method = "startAttack()Z", at = @At("HEAD"))
    private void lobbypass$click(CallbackInfoReturnable<Boolean> cir) {
        if (CombatCompat.TRACE) {
            CombatCompat.click((Minecraft) (Object) this);
        }
    }
}
