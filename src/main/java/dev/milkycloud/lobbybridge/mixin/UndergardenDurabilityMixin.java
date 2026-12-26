/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import dev.milkycloud.lobbybridge.LobbyPass;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "quek.undergarden.item.tool.slingshot.SlingshotItem", remap = false)
public abstract class UndergardenDurabilityMixin {
    // JEI queries durability during recipe registration, even for client-only items.
    @Inject(method = "getMaxDamage(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void lobbypass$baseDurability(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!LobbyPass.vanillaActive()) {
            return;
        }
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        var enchantments = level.registryAccess().registry(Registries.ENCHANTMENT);
        if (enchantments.isEmpty() || !enchantments.get().containsKey(ResourceLocation.parse("undergarden:longevity"))) {
            cir.setReturnValue(stack.getOrDefault(DataComponents.MAX_DAMAGE, 0));
        }
    }
}
