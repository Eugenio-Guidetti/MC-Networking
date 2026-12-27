package eu.eugenioguidetti.mcnetworking.block.registry;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 24/05/2026
 */

import eu.eugenioguidetti.mcnetworking.MCNetworking;
import eu.eugenioguidetti.mcnetworking.block.IoT.RedstoneActuatorBlock;
import eu.eugenioguidetti.mcnetworking.block.IoT.RedstoneSensorBlock;
import eu.eugenioguidetti.mcnetworking.block.custom.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;

/**
 *
 * @author Eugenio Guidetti
 */
@SuppressWarnings("SameParameterValue")
public class ModBlocks
{
    public static final Block HOST_BLOCK = registerBlock("host_block", HostBlock::new, BlockBehaviour.Properties.of().strength(4), true);

    public static final Block SERVER_BLOCK = registerBlock("server_block",
                                                           ServerBlock::new,
                                                           BlockBehaviour.Properties.of().strength(4),
                                                           true);

    public static final Block REDSTONE_SENSOR_BLOCK = registerBlock("redstone_sensor_block",
                                                                    RedstoneSensorBlock::new,
                                                                    BlockBehaviour.Properties.of().strength(4),
                                                                    true);

    public static final Block REDSTONE_ACTUATOR_BLOCK = registerBlock("redstone_actuator_block",
                                                                      RedstoneActuatorBlock::new,
                                                                      BlockBehaviour.Properties.of().strength(4),
                                                                      true);

    public static final Block HUB_BLOCK = registerBlock("hub_block", HubBlock::new, BlockBehaviour.Properties.of().strength(4), true);

    public static final Block SWITCH_BLOCK = registerBlock("switch_block",
                                                           SwitchBlock::new,
                                                           BlockBehaviour.Properties.of().strength(4),
                                                           true);

    public static final Block ROUTER_BLOCK = registerBlock("router_block",
                                                           RouterBlock::new,
                                                           BlockBehaviour.Properties.of().strength(4),
                                                           true);

    public static @NonNull ResourceKey<Block> getRK(Block block)
    {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }

    private static @NonNull Block registerBlock(String name,
                                                @NonNull Function<BlockBehaviour.Properties, Block> blockFactory,
                                                BlockBehaviour.@NonNull Properties settings,
                                                boolean shouldRegisterItem)
    {
        // Create a registry key for the block
        ResourceKey<Block> blockKey = keyOfBlock(name);
        // Create the block instance
        Block block = blockFactory.apply(settings.setId(blockKey));

        // Sometimes, you may not want to register an item for the block.
        // Eg: if it's a technical block like `minecraft:moving_piston` or `minecraft:end_gateway`
        if (shouldRegisterItem)
        {
            // Items need to be registered with a different type of registry key, but the ID
            // can be the same.
            ResourceKey<Item> itemKey = keyOfItem(name);

            BlockItem blockItem = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
            Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
        }

        return Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
    }

    private static @NonNull ResourceKey<Block> keyOfBlock(String name)
    {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MCNetworking.MOD_ID, name));
    }

    private static @NonNull ResourceKey<Item> keyOfItem(String name)
    {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MCNetworking.MOD_ID, name));
    }

    public static void registerModBlocks()
    {
        MCNetworking.LOGGER.info("Registering Mod Blocks for: " + MCNetworking.MOD_ID);
    }
}
