/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package dev.milkycloud.lobbybridge.mixin;

import dev.milkycloud.lobbybridge.LobbyPass;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "quek.undergarden.registry.UGCreativeModeTabs", remap = false)
public abstract class UndergardenCreativeTabMixin {
    // Undergarden 0.9.6 builds its books separately from the other tab contents.
    @Inject(
        method = "lambda$static$1(Lnet/minecraft/world/item/CreativeModeTab$Output;Lnet/minecraft/core/HolderLookup$RegistryLookup;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void lobbypass$addAvailableBooks(
        CreativeModeTab.Output output, HolderLookup.RegistryLookup<Enchantment> enchantments, CallbackInfo ci
    ) {
        if (!LobbyPass.vanillaActive()) {
            return;
        }

        lobbypass$addBook(output, enchantments, "ricochet", 3);
        lobbypass$addBook(output, enchantments, "longevity", 3);
        lobbypass$addBook(output, enchantments, "self_sling", 1);
        ci.cancel();
    }

    @Unique
    private static void lobbypass$addBook(
        CreativeModeTab.Output output, HolderLookup.RegistryLookup<Enchantment> enchantments, String name, int level
    ) {
        var key = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("undergarden", name));
        enchantments.get(key).ifPresent(holder ->
            output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(holder, level)))
        );
    }
}
