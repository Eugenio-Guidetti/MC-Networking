package eu.eugenioguidetti.mcnetworking.block.entity;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 01/08/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.Job;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l3.ArpManager;
import eu.eugenioguidetti.mcnetworking.simulation.logic.protocol.IcmpManager;
import eu.eugenioguidetti.mcnetworking.terminal.ConsoleSession;
import eu.eugenioguidetti.mcnetworking.terminal.TerminalCache;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 *
 * @author Eugenio Guidetti
 */
public abstract class AbstractL3NetworkingBlockEntity extends NetworkingBlockEntity
{
    private int arpManagerJobId;
    protected final IcmpManager icmpManager;

    public AbstractL3NetworkingBlockEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState)
    {
        super(type, worldPosition, blockState);

        this.icmpManager = new IcmpManager(this);
    }


    @Override
    protected void onStart()
    {
        super.onStart();

        ConsoleSession session = TerminalCache.getOrCreateSession(this).session();
        try
        {
            avviaDemoni();
        }
        catch (RuntimeException e)
        {
            session.sendError(Component.translatable("mcnetworking.cli.couldnt_start_daemons"), e);
        }
    }

    protected void avviaDemoni() throws RuntimeException
    {
        avviaArpManager();
    }

    public void avviaArpManager() throws RuntimeException
    {
        arpManagerJobId = startJob(new ArpManager(this), false);
    }


    public Optional<ArpManager> getArpManager()
    {
        if (arpManagerJobId == -1)
        {
            return Optional.empty();
        }

        Optional<Job> foundJob = getJob(arpManagerJobId);

        if (foundJob.isEmpty())
        {
            arpManagerJobId = -1;
            return Optional.empty();
        }

        return Optional.of((ArpManager) foundJob.get());
    }

    public IcmpManager getIcmpManager()
    {
        return icmpManager;
    }


    @Override
    public int getDeviceLayer()
    {
        return 3;
    }
}
