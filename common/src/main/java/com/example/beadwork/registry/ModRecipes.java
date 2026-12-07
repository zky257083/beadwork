package com.example.beadwork.registry;

import com.example.beadwork.Beadwork;
import com.example.beadwork.recipe.BeadAttachRecipe;
import com.example.beadwork.recipe.BeadAttachRecipeSerializer;
import com.example.beadwork.recipe.BeadDetachRecipe;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Beadwork.MOD_ID, Registries.RECIPE_SERIALIZER);

    public static final RegistrySupplier<RecipeSerializer<BeadAttachRecipe>> BEAD_ATTACH =
            SERIALIZERS.register("bead_attach", () -> BeadAttachRecipeSerializer.INSTANCE);

    public static final RegistrySupplier<RecipeSerializer<BeadDetachRecipe>> BEAD_DETACH =
            SERIALIZERS.register("bead_detach", () -> new SimpleCraftingRecipeSerializer<>(BeadDetachRecipe::new));

    private ModRecipes() {
    }
}
