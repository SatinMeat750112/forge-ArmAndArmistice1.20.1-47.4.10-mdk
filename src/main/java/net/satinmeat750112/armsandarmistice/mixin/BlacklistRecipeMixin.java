package net.satinmeat750112.armsandarmistice.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import com.mojang.datafixers.util.Pair;
import java.util.*;
import net.satinmeat750112.armsandarmistice.admin.ItemBlacklist;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reject outputs before crafting consumes ingredients, including cached furnace lookups. */
@Mixin(RecipeManager.class)
public abstract class BlacklistRecipeMixin {
    @Inject(method="getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",at=@At("RETURN"),cancellable=true)
    private <C extends Container,T extends Recipe<C>> void aa$recipe(RecipeType<T> type,C inventory,Level level,CallbackInfoReturnable<Optional<T>> cir) {
        cir.setReturnValue(cir.getReturnValue().filter(recipe->!ItemBlacklist.blocked(level,recipe.assemble(inventory,level.registryAccess()))));
    }
    @Inject(method="getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;",at=@At("RETURN"),cancellable=true)
    private <C extends Container,T extends Recipe<C>> void aa$cached(RecipeType<T> type,C inventory,Level level,ResourceLocation last,CallbackInfoReturnable<Optional<Pair<ResourceLocation,T>>> cir) {
        cir.setReturnValue(cir.getReturnValue().filter(pair->!ItemBlacklist.blocked(level,pair.getSecond().assemble(inventory,level.registryAccess()))));
    }
    @Inject(method="getRecipesFor",at=@At("RETURN"),cancellable=true)
    private <C extends Container,T extends Recipe<C>> void aa$list(RecipeType<T> type,C inventory,Level level,CallbackInfoReturnable<List<T>> cir) {
        cir.setReturnValue(cir.getReturnValue().stream().filter(recipe->!ItemBlacklist.blocked(level,recipe.assemble(inventory,level.registryAccess()))).toList());
    }
}
