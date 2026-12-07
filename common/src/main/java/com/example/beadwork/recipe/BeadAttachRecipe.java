package com.example.beadwork.recipe;

import com.example.beadwork.charm.BeadCharm;
import com.example.beadwork.registry.ModItems;
import com.example.beadwork.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;

public class BeadAttachRecipe implements SmithingRecipe {
    private final ResourceLocation id;

    public BeadAttachRecipe(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return isTemplateIngredient(container.getItem(0))
                && isBaseIngredient(container.getItem(1))
                && isAdditionIngredient(container.getItem(2));
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess access) {
        ItemStack art = container.getItem(0);
        ItemStack base = container.getItem(1);
        ItemStack addition = container.getItem(2);
        if (!isTemplateIngredient(art) || !isBaseIngredient(base) || !isAdditionIngredient(addition)) {
            return ItemStack.EMPTY;
        }
        ItemStack result = base.copy();
        result.setCount(1);
        BeadCharm.attach(result, art, addition.is(Items.SLIME_BALL));
        return result;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BEAD_ATTACH.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.is(ModItems.BEAD_ART.get());
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return !stack.isEmpty() && stack.isDamageableItem();
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return stack.is(Items.STRING) || stack.is(Items.SLIME_BALL);
    }
}
