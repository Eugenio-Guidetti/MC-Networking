package eu.eugenioguidetti.mcnetworking.datagen;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 01/06/2026
 */

import eu.eugenioguidetti.mcnetworking.MCNetworking;
import eu.eugenioguidetti.mcnetworking.block.registry.ModBlocks;
import eu.eugenioguidetti.mcnetworking.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

/**
 *
 * @author Eugenio Guidetti
 */
public class ModRecipeProvider extends FabricRecipeProvider
{
    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture)
    {
        super(output, registriesFuture);
    }

    @Override
    protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider registries,
                                                           @NonNull BootstrapContext<Recipe<?>> recipes,
                                                           @NonNull BootstrapContext<Advancement> advancements)
    {
        return new RecipeProvider(recipes, advancements)
        {
            @Override
            public void buildRecipes()
            {
                // --- Cables ---

                shaped(RecipeCategory.REDSTONE, ModItems.COPPER_STRAIGHT_CABLE)
                        .pattern("HGH")
                        .pattern("HCH")
                        .pattern("HCH")
                        .define('H', Items.HONEYCOMB)
                        .define('C', Items.COPPER_INGOT)
                        .define('G', Items.GOLD_NUGGET)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModItems.COPPER_CROSSOVER_CABLE)
                        .pattern("HCH")
                        .pattern("HCH")
                        .pattern("HGH")
                        .define('H', Items.HONEYCOMB)
                        .define('C', Items.COPPER_INGOT)
                        .define('G', Items.GOLD_NUGGET)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModItems.FIBER_OPTIC_CABLE)
                        .pattern("HGH")
                        .pattern("HGH")
                        .pattern("HGH")
                        .define('H', Items.HONEYCOMB)
                        .define('G', Items.GLASS_PANE)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModItems.SCISSORS)
                        .pattern("I I")
                        .pattern(" I ")
                        .pattern("H H")
                        .define('I', Items.IRON_INGOT)
                        .define('H', Items.HONEYCOMB)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                // --- End devices ---

                shaped(RecipeCategory.REDSTONE, ModBlocks.HOST_BLOCK)
                        .pattern("CIC")
                        .pattern("CMC")
                        .pattern("CCC")
                        .define('C', ModItems.CHASSIS)
                        .define('I', ModItems.RJ45_INTERFACE)
                        .define('M', ModItems.HOST_MOTHERBOARD)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModBlocks.SERVER_BLOCK)
                        .pattern("CIC")
                        .pattern("CMC")
                        .pattern("CCC")
                        .define('C', ModItems.CHASSIS)
                        .define('I', ModItems.RJ45_INTERFACE)
                        .define('M', ModItems.SERVER_MOTHERBOARD)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModBlocks.REDSTONE_SENSOR_BLOCK)
                        .pattern("R")
                        .pattern("S")
                        .pattern("R")
                        .define('R', Items.REDSTONE)
                        .define('S', ModBlocks.SERVER_BLOCK)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModBlocks.REDSTONE_ACTUATOR_BLOCK)
                        .pattern("RSR")
                        .define('R', Items.REDSTONE)
                        .define('S', ModBlocks.SERVER_BLOCK)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                // --- Network devices ---

                shaped(RecipeCategory.REDSTONE, ModBlocks.HUB_BLOCK)
                        .pattern("CIC")
                        .pattern("IMI")
                        .pattern("CIC")
                        .define('C', ModItems.CHASSIS)
                        .define('I', ModItems.RJ45_INTERFACE)
                        .define('M', ModItems.HUB_MOTHERBOARD)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModBlocks.SWITCH_BLOCK)
                        .pattern("CIC")
                        .pattern("IMI")
                        .pattern("CIC")
                        .define('C', ModItems.CHASSIS)
                        .define('I', ModItems.RJ45_INTERFACE)
                        .define('M', ModItems.SWITCH_MOTHERBOARD)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModBlocks.ROUTER_BLOCK)
                        .pattern("CIC")
                        .pattern("IMI")
                        .pattern("CIC")
                        .define('C', ModItems.CHASSIS)
                        .define('I', ModItems.RJ45_INTERFACE)
                        .define('M', ModItems.ROUTER_MOTHERBOARD)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                // --- Crafting ---

                shaped(RecipeCategory.REDSTONE, ModItems.CHASSIS)
                        .pattern("III")
                        .pattern("I I")
                        .pattern("III")
                        .define('I', Items.IRON_INGOT)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModItems.RJ45_INTERFACE)
                        .pattern("HGH")
                        .pattern("HCH")
                        .pattern("HHH")
                        .define('H', Items.HONEYCOMB)
                        .define('G', Items.GOLD_INGOT)
                        .define('C', Items.COPPER_INGOT)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModItems.FIBER_INTERFACE)
                        .pattern("HBH")
                        .pattern("HPH")
                        .pattern("HHH")
                        .define('H', Items.HONEYCOMB)
                        .define('B', Items.GLASS)
                        .define('P', Items.GLASS_PANE)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModItems.HUB_MOTHERBOARD)
                        .pattern("RCR")
                        .pattern("CCC")
                        .pattern("RCR")
                        .define('R', Items.REDSTONE)
                        .define('C', Items.COPPER_INGOT)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModItems.SWITCH_MOTHERBOARD)
                        .pattern("RCR")
                        .pattern("CGC")
                        .pattern("RCR")
                        .define('R', Items.REDSTONE)
                        .define('C', Items.COPPER_INGOT)
                        .define('G', Items.GOLD_INGOT)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModItems.ROUTER_MOTHERBOARD)
                        .pattern("RCR")
                        .pattern("CKC")
                        .pattern("RCR")
                        .define('R', Items.REDSTONE)
                        .define('C', Items.COPPER_INGOT)
                        .define('K', Items.COMPARATOR)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModItems.HOST_MOTHERBOARD)
                        .pattern("RCR")
                        .pattern("GKG")
                        .pattern("RGR")
                        .define('R', Items.REDSTONE)
                        .define('C', Items.COPPER_INGOT)
                        .define('G', Items.GOLD_INGOT)
                        .define('K', Items.COMPARATOR)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);

                shaped(RecipeCategory.REDSTONE, ModItems.SERVER_MOTHERBOARD)
                        .pattern("RCR")
                        .pattern("GDG")
                        .pattern("RGR")
                        .define('R', Items.REDSTONE)
                        .define('C', Items.COPPER_INGOT)
                        .define('G', Items.GOLD_INGOT)
                        .define('D', Items.DIAMOND)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(output);
            }
        };
    }


    @Override
    public @NonNull String getName()
    {
        return MCNetworking.MOD_ID + " Recipes";
    }
}
