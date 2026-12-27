package eu.eugenioguidetti.mcnetworking.datagen;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 24/05/2026
 */

import eu.eugenioguidetti.mcnetworking.MCNetworking;
import eu.eugenioguidetti.mcnetworking.block.registry.ModBlocks;
import eu.eugenioguidetti.mcnetworking.item.ModItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
@SuppressWarnings("SameParameterValue")
public class ModModelProvider extends FabricModelProvider
{
    private static final Material IRON_BLOCK = new Material(Identifier.withDefaultNamespace("block/iron_block"));
    private static final Material RJ45_FACE = texBlock("rj45_face");

    public ModModelProvider(FabricPackOutput output)
    {
        super(output);
    }

    private static @NonNull Material texBlock(String name)
    {
        return new Material(Identifier.fromNamespaceAndPath(MCNetworking.MOD_ID, "block/" + name));
    }

    private static @NonNull Material texItem(String name)
    {
        return new Material(Identifier.fromNamespaceAndPath(MCNetworking.MOD_ID, "item/" + name));
    }

    private static @NonNull TextureMapping deviceBottomTop(Material bottom, Material side, Material top)
    {
        return new TextureMapping().put(TextureSlot.BOTTOM, bottom).put(TextureSlot.SIDE, side).put(TextureSlot.TOP, top);
    }

    private static @NonNull TextureMapping orientableDevice(Material bottom, Material front, Material top)
    {
        return new TextureMapping()
                .put(TextureSlot.BOTTOM, bottom)
                .put(TextureSlot.FRONT, front)
                .put(TextureSlot.SIDE, IRON_BLOCK)
                .put(TextureSlot.TOP, top);
    }

    @Override
    public void generateBlockStateModels(@NonNull BlockModelGenerators blockModelGenerators)
    {
        // Hub, Switch, Router
        Identifier hubModel = ModelTemplates.CUBE_BOTTOM_TOP.create(ModBlocks.HUB_BLOCK,
                                                                    deviceBottomTop(IRON_BLOCK, RJ45_FACE, texBlock("hub_block")),
                                                                    blockModelGenerators.modelOutput);

        Identifier switchModel = ModelTemplates.CUBE_BOTTOM_TOP.create(ModBlocks.SWITCH_BLOCK,
                                                                       deviceBottomTop(IRON_BLOCK, RJ45_FACE, texBlock("switch_block")),
                                                                       blockModelGenerators.modelOutput);

        Identifier routerModel = ModelTemplates.CUBE_BOTTOM_TOP.create(ModBlocks.ROUTER_BLOCK,
                                                                       deviceBottomTop(IRON_BLOCK, RJ45_FACE, texBlock("router_block")),
                                                                       blockModelGenerators.modelOutput);


        // Host e Server
        Identifier hostModel = ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.create(ModBlocks.HOST_BLOCK,
                                                                                orientableDevice(IRON_BLOCK,
                                                                                                 RJ45_FACE,
                                                                                                 texBlock("host_block")),
                                                                                blockModelGenerators.modelOutput);

        Identifier serverModel = ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.create(ModBlocks.SERVER_BLOCK,
                                                                                  orientableDevice(IRON_BLOCK,
                                                                                                   RJ45_FACE,
                                                                                                   texBlock("server_block")),
                                                                                  blockModelGenerators.modelOutput);


        // Sensore e Attuatore
        Identifier sensor = ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.create(ModBlocks.REDSTONE_SENSOR_BLOCK,
                                                                             orientableDevice(IRON_BLOCK,
                                                                                              RJ45_FACE,
                                                                                              texBlock("redstone_sensor_block")),
                                                                             blockModelGenerators.modelOutput);

        Identifier sensorPowered = ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.createWithSuffix(ModBlocks.REDSTONE_SENSOR_BLOCK,
                                                                                              "_powered",
                                                                                              orientableDevice(IRON_BLOCK,
                                                                                                               RJ45_FACE,
                                                                                                               texBlock(
                                                                                                                       "redstone_sensor_block_powered")),
                                                                                              blockModelGenerators.modelOutput);

        Identifier actuator = ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.create(ModBlocks.REDSTONE_ACTUATOR_BLOCK,
                                                                               orientableDevice(IRON_BLOCK,
                                                                                                RJ45_FACE,
                                                                                                texBlock("redstone_actuator_block")),
                                                                               blockModelGenerators.modelOutput);

        Identifier actuatorPowered = ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.createWithSuffix(ModBlocks.REDSTONE_ACTUATOR_BLOCK,
                                                                                                "_powered",
                                                                                                orientableDevice(IRON_BLOCK,
                                                                                                                 RJ45_FACE,
                                                                                                                 texBlock(
                                                                                                                         "redstone_actuator_block_powered")),
                                                                                                blockModelGenerators.modelOutput);


        //
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.HUB_BLOCK,
                                                                                    BlockModelGenerators.plainVariant(hubModel)));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.SWITCH_BLOCK,
                                                                                    BlockModelGenerators.plainVariant(switchModel)));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.ROUTER_BLOCK,
                                                                                    BlockModelGenerators.plainVariant(routerModel)));

        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator
                                                             .dispatch(ModBlocks.HOST_BLOCK, BlockModelGenerators.plainVariant(hostModel))
                                                             .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator
                                                             .dispatch(ModBlocks.SERVER_BLOCK,
                                                                       BlockModelGenerators.plainVariant(serverModel))
                                                             .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));

        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator
                                                             .dispatch(ModBlocks.REDSTONE_SENSOR_BLOCK)
                                                             .with(PropertyDispatch
                                                                           .initial(BlockStateProperties.POWER)
                                                                           .generate(power -> BlockModelGenerators.plainVariant(power == 0 ? sensor : sensorPowered)))
                                                             .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));

        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator
                                                             .dispatch(ModBlocks.REDSTONE_ACTUATOR_BLOCK)
                                                             .with(PropertyDispatch
                                                                           .initial(BlockStateProperties.POWER)
                                                                           .generate(power -> BlockModelGenerators.plainVariant(power == 0 ? actuator : actuatorPowered)))
                                                             .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
    }

    private static void generateFlatItem(@NonNull ItemModelGenerators itemModelGenerators,
                                         @NonNull ItemLike itemLike,
                                         @NonNull Material texture)
    {
        Item item = itemLike.asItem();
        Identifier modelId = ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(item),
                                                             new TextureMapping().put(TextureSlot.LAYER0, texture),
                                                             itemModelGenerators.modelOutput);

        itemModelGenerators.itemModelOutput.accept(item, ItemModelUtils.plainModel(modelId));
    }

    @Override
    public void generateItemModels(@NonNull ItemModelGenerators itemModelGenerators)
    {
        itemModelGenerators.generateFlatItem(ModItems.COPPER_STRAIGHT_CABLE, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(ModItems.COPPER_CROSSOVER_CABLE, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(ModItems.FIBER_OPTIC_CABLE, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(ModItems.SCISSORS, ModelTemplates.FLAT_ITEM);

        generateFlatItem(itemModelGenerators, ModItems.CHASSIS, IRON_BLOCK);
        itemModelGenerators.generateFlatItem(ModItems.RJ45_INTERFACE, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(ModItems.FIBER_INTERFACE, ModelTemplates.FLAT_ITEM);

        generateFlatItem(itemModelGenerators, ModItems.HUB_MOTHERBOARD, texItem("motherboard"));
        generateFlatItem(itemModelGenerators, ModItems.SWITCH_MOTHERBOARD, texItem("motherboard"));
        generateFlatItem(itemModelGenerators, ModItems.ROUTER_MOTHERBOARD, texItem("motherboard"));
        generateFlatItem(itemModelGenerators, ModItems.HOST_MOTHERBOARD, texItem("motherboard"));
        generateFlatItem(itemModelGenerators, ModItems.SERVER_MOTHERBOARD, texItem("motherboard"));


        // Texture 2D per gli item dei NetworkingBlockEntity
        generateFlatItem(itemModelGenerators, ModBlocks.HOST_BLOCK, texBlock("host_block"));
        generateFlatItem(itemModelGenerators, ModBlocks.SERVER_BLOCK, texBlock("server_block"));
        generateFlatItem(itemModelGenerators, ModBlocks.REDSTONE_SENSOR_BLOCK, texBlock("redstone_sensor_block"));
        generateFlatItem(itemModelGenerators, ModBlocks.REDSTONE_ACTUATOR_BLOCK, texBlock("redstone_actuator_block"));
        generateFlatItem(itemModelGenerators, ModBlocks.HUB_BLOCK, texBlock("hub_block"));
        generateFlatItem(itemModelGenerators, ModBlocks.SWITCH_BLOCK, texBlock("switch_block"));
        generateFlatItem(itemModelGenerators, ModBlocks.ROUTER_BLOCK, texBlock("router_block"));
    }
}
