package dev.milkycloud.lobbybridge.mixin;

import java.util.Map;

import net.minecraft.stats.RecipeBookSettings;
import net.minecraft.world.inventory.RecipeBookType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = RecipeBookSettings.class, remap = false)
public interface RecipeBookSettingsAccessor {
    @Accessor(value = "states", remap = false)
    Map<RecipeBookType, Object> lobbypass$states();
}
