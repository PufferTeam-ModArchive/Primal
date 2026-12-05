package net.pufferlab.primal.scripts;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import net.pufferlab.primal.Constants;
import net.pufferlab.primal.quests.QuestType;
import net.pufferlab.primal.recipes.*;
import net.pufferlab.primal.utils.ItemUtils;

import cpw.mods.fml.common.registry.LanguageRegistry;

public interface IScript {

    int wildcard = Constants.wildcard;

    default ItemStack getItem(String s) {
        return ItemUtils.getItem(s);
    }

    default ItemStack getItem(String mod, String item) {
        return ItemUtils.getItem(mod, item);
    }

    default ItemStack getItem(String mod, String item, int meta, int number) {
        return ItemUtils.getItem(mod, item, meta, number);
    }

    default ItemStack getModItem(String wood, int number) {
        return ItemUtils.getModItem(wood, number);
    }

    default ItemStack getModItem(String type, String wood, int number) {
        return ItemUtils.getModItem(type, wood, number);
    }

    default FluidStack getFluid(String fluid, int number) {
        return ItemUtils.getFluid(fluid, number);
    }

    default String getOreDictionaryName(String prefix, String suffix) {
        return ItemUtils.getOreDictionaryName(prefix, suffix);
    }

    default ItemStack getOreDictItem(String oreDict) {
        return ItemUtils.getOreDictItem(oreDict);
    }

    default ItemStack getOreDictItem(String oreDict, int amount) {
        return ItemUtils.getOreDictItem(oreDict, amount);
    }

    default void addOreDict(String name, ItemStack item) {
        if (item != null) {
            OreDictionary.registerOre(name, item);
        }
    }

    default void addCampfireLightingRecipe(ItemStack output, ItemStack input) {
        if (output != null && input != null) {
            CampfireRecipe.addSpecialRecipe(output, input);
        }
    }

    default void addCampfireRecipe(ItemStack output, ItemStack input) {
        if (output != null && input != null) {
            CampfireRecipe.addRecipe(output, input);
        }
    }

    default void addQuernRecipe(ItemStack output, String input) {
        if (output != null && (input != null && ItemUtils.isValidOreDict(input))) {
            QuernRecipe.addRecipe(output, input);
        }
    }

    default void addQuernRecipe(ItemStack output, ItemStack input) {
        if (output != null && input != null) {
            QuernRecipe.addRecipe(output, input);
        }
    }

    default void addChoppingLogRecipe(ItemStack output, String input) {
        if (output != null && (input != null && ItemUtils.isValidOreDict(input))) {
            ChoppingLogRecipe.addRecipe(output, input);
        }
    }

    default void addTanningRecipe(ItemStack output, ItemStack input) {
        if (output != null && input != null) {
            TanningRecipe.addRecipe(output, input);
        }
    }

    default void addKnappingRecipe(KnappingType type, ItemStack item, String... rows) {
        if (type != null && item != null) {
            KnappingRecipe.addRecipe(type, item, rows);
        }
    }

    default void addShapelessRecipe(ItemStack output, Object... recipe) {
        if (output != null) {
            RecipesHelper.addShapelessRecipe(output, recipe);
        }
    }

    default void addShapedRecipe(ItemStack output, Object... recipe) {
        if (output != null) {
            RecipesHelper.addShapedRecipe(output, recipe);
        }
    }

    default void addShapelessToolRecipe(ItemStack output, Object... recipe) {
        if (output != null) {
            RecipesHelper.addShapelessToolRecipe(output, recipe);
        }
    }

    default void addShapedToolRecipe(ItemStack output, Object... recipe) {
        if (output != null) {
            RecipesHelper.addShapedToolRecipe(output, recipe);
        }
    }

    default void addPitKilnRecipe(ItemStack output, ItemStack input) {
        if (output != null && input != null) {
            PitKilnRecipe.addRecipe(output, input);
        }
    }

    default void addMeltingRecipe(FluidStack output, String input) {
        if (ItemUtils.isValidOreDict(input) && output != null) {
            MeltingRecipe.addRecipe(output, input);
        }
    }

    default void addAlloyingRecipe(FluidStack output, Object... inputs) {
        if (output != null && inputs != null) {
            AlloyingRecipe.addRecipe(output, inputs);
        }
    }

    default void addMeltingRecipe(FluidStack output, ItemStack input) {
        if (output != null && input != null) {
            MeltingRecipe.addRecipe(output, input);
        }
    }

    default void addAnvilRecipe(ItemStack output, String input, Object... steps) {
        if (output != null && input != null && steps != null) {
            AnvilRecipe.addRecipe(output, input, steps);
        }
    }

    default void addCastingRecipe(ItemStack cast, ItemStack output, FluidStack input) {
        if (output != null && input != null) {
            CastingRecipe.addRecipe(cast, output, input);
        }
    }

    default void addBarrelRecipe(ItemStack output, FluidStack outputLiquid, ItemStack input, FluidStack inputLiquid,
        int processing) {
        if ((output != null || outputLiquid != null) && (input != null || inputLiquid != null)) {
            BarrelRecipe.addRecipe(output, outputLiquid, input, inputLiquid, processing);
        }
    }

    default void addBarrelRecipe(ItemStack output, FluidStack outputLiquid, String input, FluidStack inputLiquid,
        int processing) {
        if ((output != null || outputLiquid != null) && (ItemUtils.isValidOreDict(input) || inputLiquid != null)) {
            BarrelRecipe.addRecipe(output, outputLiquid, input, inputLiquid, processing);
        }
    }

    @SuppressWarnings("deprecation")
    default void addLocalization(String localization, String name) {
        LanguageRegistry.instance()
            .addStringLocalization(localization, name);
    }

    default QuestType addQuest(int x, int y, String name, ItemStack stack) {
        return QuestType.addQuest(x, y, name, stack);
    }

    default QuestType addQuest(int x, int y, String name, ItemStack stack, String oreDict) {
        return QuestType.addQuest(x, y, name, stack, oreDict);
    }

    default QuestType addQuest(int x, int y, String name, ItemStack stack, Block block, int meta) {
        return QuestType.addQuest(x, y, name, stack, block, meta);
    }
}
