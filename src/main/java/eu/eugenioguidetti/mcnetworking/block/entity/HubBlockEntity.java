package eu.eugenioguidetti.mcnetworking.block.entity;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 02/06/2026
 */

import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import eu.eugenioguidetti.mcnetworking.simulation.logic.NetworkInterface;
import eu.eugenioguidetti.mcnetworking.simulation.logic.engines.networkDevices.HubL2Engine;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.MacAddress;
import eu.eugenioguidetti.mcnetworking.simulation.models.cables.ConnectorType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 *
 * @author Eugenio Guidetti
 */
public class HubBlockEntity extends NetworkingBlockEntity
{
    private final HubL2Engine l2Engine = new HubL2Engine(this);

    public HubBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.HUB_BLOCK_ENTITY, pos, state);

        this.stack.setL2Engine(l2Engine);

        hostname = "Hub";

        putInterface(new NetworkInterface(MacAddress.ALL_ZEROS, "eth0", pos, Direction.NORTH, ConnectorType.RJ45));
        putInterface(new NetworkInterface(MacAddress.ALL_ZEROS, "eth1", pos, Direction.SOUTH, ConnectorType.RJ45));
        putInterface(new NetworkInterface(MacAddress.ALL_ZEROS, "eth2", pos, Direction.EAST, ConnectorType.RJ45));
        putInterface(new NetworkInterface(MacAddress.ALL_ZEROS, "eth3", pos, Direction.WEST, ConnectorType.RJ45));
    }

    @Override
    public int getDeviceLayer()
    {
        return 1;
    }
}
