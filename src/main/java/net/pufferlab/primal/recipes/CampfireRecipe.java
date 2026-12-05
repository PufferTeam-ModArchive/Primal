package net.pufferlab.primal.recipes;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.pufferlab.primal.utils.ItemUtils;
import net.pufferlab.primal.utils.Utils;

public class CampfireRecipe extends Recipe<CampfireRecipe> {

    private static final RecipeList<CampfireRecipe> recipeList = new RecipeList<>();

    public static void addRecipe(ItemStack output, List<ItemStack> input) {
        recipeList.add(new CampfireRecipe(input, output).setRecipeID(input, output));
    }

    public static void addRecipe(ItemStack output, String input) {
        recipeList.add(new CampfireRecipe(input, output).setRecipeID(input, output));
    }

    public static void addRecipe(ItemStack output, ItemStack input) {
        recipeList.add(new CampfireRecipe(input, output).setRecipeID(input, output));
    }

    public static void addSpecialRecipe(ItemStack output, ItemStack input) {
        recipeList.add(
            new CampfireRecipe(input, output).setRecipeID(input, output)
                .setIsSpecial());
    }

    public static void removeRecipe(ItemStack output, List<ItemStack> input) {
        recipeList.removeIf(r -> {
            if (Utils.containsStack(r.input, input) && Utils.equalsStack(r.output, output)) {
                return true;
            }
            return false;
        });
    }

    public static ItemStack getOutput(ItemStack input) {
        for (CampfireRecipe recipe : recipeList) {
            if (Utils.containsStack(recipe.input, input)) {
                return recipe.output;
            }
        }
        return null;
    }

    public static ItemStack getSpecialOutput(ItemStack input) {
        for (CampfireRecipe recipe : recipeList) {
            if (!recipe.isSpecial()) continue;
            if (Utils.containsStack(recipe.input, input)) {
                return recipe.output;
            }
        }
        return null;
    }

    public static boolean hasRecipe(ItemStack input) {
        if (input == null) return false;
        if (input.getItem() == null) return false;
        ItemStack outputSpecial = getSpecialOutput(input);
        if (outputSpecial != null) return false;
        ItemStack output = getOutput(input);
        return output != null;
    }

    public static List<CampfireRecipe> getRecipeList() {
        return recipeList;
    }

    public List<ItemStack> input;
    public ItemStack output;
    private boolean special;

    public CampfireRecipe(ItemStack input, ItemStack output) {
        this(Utils.asList(input), output);
        this.setRecipeID(input, output);
    }

    public CampfireRecipe(String input, ItemStack output) {
        this(ItemUtils.getOres(input), output);
        this.setRecipeID(input, output);
    }

    public CampfireRecipe(List<ItemStack> input, ItemStack output) {
        this.input = input;
        this.output = output;
    }

    @Override
    public Object[] getRecipeElements() {
        return new Object[] { input, output };
    }

    public boolean isSpecial() {
        return this.special;
    }

    public CampfireRecipe setIsSpecial() {
        this.special = true;
        return this;
    }

    @Override
    public String getIdentifier() {
        return "campfire";
    }
}
