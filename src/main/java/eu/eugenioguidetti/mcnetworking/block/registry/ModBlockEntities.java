package eu.eugenioguidetti.mcnetworking.block.registry;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 25/05/2026
 */

import eu.eugenioguidetti.mcnetworking.MCNetworking;
import eu.eugenioguidetti.mcnetworking.block.IoT.RedstoneActuatorBlockEntity;
import eu.eugenioguidetti.mcnetworking.block.IoT.RedstoneSensorBlockEntity;
import eu.eugenioguidetti.mcnetworking.block.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class ModBlockEntities
{
    public static final BlockEntityType<HostBlockEntity> HOST_BLOCK_ENTITY = registerBlockEntity("host_block",
                                                                                                 HostBlockEntity::new,
                                                                                                 ModBlocks.HOST_BLOCK);

    public static final BlockEntityType<ServerBlockEntity> SERVER_BLOCK_ENTITY = registerBlockEntity("server_block",
                                                                                                     ServerBlockEntity::new,
                                                                                                     ModBlocks.SERVER_BLOCK);

    public static final BlockEntityType<RedstoneSensorBlockEntity> REDSTONE_SENSOR_BLOCK_ENTITY = registerBlockEntity(
            "redstone_sensor_block",
            RedstoneSensorBlockEntity::new,
            ModBlocks.REDSTONE_SENSOR_BLOCK);

    public static final BlockEntityType<RedstoneActuatorBlockEntity> REDSTONE_ACTUATOR_BLOCK_ENTITY = registerBlockEntity(
            "redstone_actuator_block",
            RedstoneActuatorBlockEntity::new,
            ModBlocks.REDSTONE_ACTUATOR_BLOCK);

    public static final BlockEntityType<HubBlockEntity> HUB_BLOCK_ENTITY = registerBlockEntity("hub_block",
                                                                                               HubBlockEntity::new,
                                                                                               ModBlocks.HUB_BLOCK);

    public static final BlockEntityType<SwitchBlockEntity> SWITCH_BLOCK_ENTITY = registerBlockEntity("switch_block",
                                                                                                     SwitchBlockEntity::new,
                                                                                                     ModBlocks.SWITCH_BLOCK);

    public static final BlockEntityType<RouterBlockEntity> ROUTER_BLOCK_ENTITY = registerBlockEntity("router_block",
                                                                                                     RouterBlockEntity::new,
                                                                                                     ModBlocks.ROUTER_BLOCK);


    private static <T extends BlockEntity> @NonNull BlockEntityType<T> registerBlockEntity(String name,
                                                                                           FabricBlockEntityTypeBuilder.Factory<? extends T> entityFactory,
                                                                                           Block... blocks)
    {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
                                 Identifier.fromNamespaceAndPath(MCNetworking.MOD_ID, name),
                                 FabricBlockEntityTypeBuilder.<T>create(entityFactory, blocks).build());
    }

    public static void registerModBlocksEntities()
    {
        MCNetworking.LOGGER.info("Registering Mod Blocks Entities for: " + MCNetworking.MOD_ID);
    }
}
