package eu.eugenioguidetti.mcnetworking.block.entity;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 25/05/2026
 */

import eu.eugenioguidetti.mcnetworking.block.custom.HostBlock;
import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import eu.eugenioguidetti.mcnetworking.simulation.logic.NetworkInterface;
import eu.eugenioguidetti.mcnetworking.simulation.logic.engines.endDevices.EndDeviceL2Engine;
import eu.eugenioguidetti.mcnetworking.simulation.logic.engines.endDevices.EndDeviceL3Engine;
import eu.eugenioguidetti.mcnetworking.simulation.logic.engines.endDevices.EndDeviceL4Engine;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.MacAddress;
import eu.eugenioguidetti.mcnetworking.simulation.models.cables.ConnectorType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class HostBlockEntity extends AbstractL3NetworkingBlockEntity
{
    private final EndDeviceL2Engine l2Engine = new EndDeviceL2Engine(this);
    private final EndDeviceL3Engine l3Engine = new EndDeviceL3Engine(this);
    private final EndDeviceL4Engine l4Engine = new EndDeviceL4Engine(this);

    @Nullable
    private Ipv4Address dnsServer = null;

    public HostBlockEntity(BlockPos pos, BlockState state)
    {
        this(ModBlockEntities.HOST_BLOCK_ENTITY, pos, state);
    }

    protected HostBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
        initialize(pos, state);
    }

    protected void initialize(BlockPos pos, @NonNull BlockState state)
    {
        this.stack.setL2Engine(l2Engine);
        this.stack.setL3Engine(l3Engine);
        this.stack.setL4Engine(l4Engine);

        hostname = "Host";

        Direction facing = state.getValue(HostBlock.HORIZONTAL_FACING);
        putInterface(new NetworkInterface(MacAddress.ALL_ZEROS, "eth0", pos, facing, ConnectorType.RJ45));

        // putInterface(new NetworkInterface(MacAddress.ALL_ZEROS, "up", pos, Direction.UP, ConnectorType.FIBER));
        // putInterface(new NetworkInterface(MacAddress.ALL_ZEROS, "down", pos, Direction.DOWN, ConnectorType.FIBER));
    }


    @Override
    public int getDeviceLayer()
    {
        return 7;
    }


    public void setDefaultGateway(Ipv4Address dg)
    {
        l3Engine.setDefaultGateway(dg);
    }

    @Override
    public String getBlockInfo()
    {
        return super.getBlockInfo() + "\tDefault gateway: " + this.l3Engine.getDefaultGateway() + "\n";
    }


    /**
     * @return L'indirizzo IPv4 dell'unica interfaccia (eth0) attiva
     */
    public Ipv4Address getIpAddress()
    {
        return getInterface("eth0").getIpAddress().address();
    }


    // --- Salvataggio/caricamento defaultGateway e dnsServer in NBT ---

    @Override
    protected void saveAdditional(@NonNull ValueOutput output)
    {
        super.saveAdditional(output);

        if (l3Engine.getDefaultGateway() != null)
        {
            output.putString("DefaultGateway", l3Engine.getDefaultGateway().toString());
        }
        if (this.dnsServer != null)
        {
            output.putString("DnsServer", this.dnsServer.toString());
        }
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input)
    {
        super.loadAdditional(input);

        this.l3Engine.setDefaultGateway(input.getString("DefaultGateway").map(Ipv4Address::new).orElse(null));
        this.dnsServer = input.getString("DnsServer").map(Ipv4Address::new).orElse(null);
    }

    @Override
    public void tickServer(Level level)
    {
        super.tickServer(level);
        l4Engine.tick();
    }
}
