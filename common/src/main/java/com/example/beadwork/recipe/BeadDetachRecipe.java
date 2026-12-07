package com.example.beadwork.recipe;

import com.example.beadwork.charm.BeadCharm;
import com.example.beadwork.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class BeadDetachRecipe extends CustomRecipe {
    public BeadDetachRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 1 && height >= 1;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        ItemStack found = ItemStack.EMPTY;
        int count = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            count++;
            if (count > 1 || !BeadCharm.has(stack)) {
                return false;
            }
            found = stack;
        }
        return count == 1 && !found.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess access) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty() && BeadCharm.has(stack)) {
                ItemStack result = stack.copy();
                result.setCount(1);
                CompoundTag tag = result.getTag();
                if (tag != null) {
                    tag.remove(BeadCharm.TAG);
                    if (tag.isEmpty()) {
                        result.setTag(null);
                    }
                }
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty() && BeadCharm.has(stack)) {
                ItemStack art = BeadCharm.getArt(stack).copy();
                art.setCount(1);
                BeadCharm.copyPoseToArt(stack, art);
                remaining.set(i, art);
                break;
            }
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BEAD_DETACH.get();
    }
}
