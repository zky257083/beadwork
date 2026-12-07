package com.example.beadwork.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class BeadAttachRecipeSerializer implements RecipeSerializer<BeadAttachRecipe> {
    public static final BeadAttachRecipeSerializer INSTANCE = new BeadAttachRecipeSerializer();

    @Override
    public BeadAttachRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
        return new BeadAttachRecipe(recipeId);
    }

    @Override
    public BeadAttachRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
        return new BeadAttachRecipe(recipeId);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, BeadAttachRecipe recipe) {
    }

    private BeadAttachRecipeSerializer() {
    }
}
