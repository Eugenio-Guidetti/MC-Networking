package eu.eugenioguidetti.mcnetworking.block.entity;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 16/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l7.TestHttpServer;
import eu.eugenioguidetti.mcnetworking.terminal.TerminalCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class ServerBlockEntity extends HostBlockEntity
{
    private boolean serviziAvviati = false;

    public ServerBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.SERVER_BLOCK_ENTITY, pos, state);
    }


    @Override
    protected void initialize(BlockPos pos, @NonNull BlockState state)
    {
        super.initialize(pos, state);
        hostname = "Server";
    }


    @Override
    public void tickServer(Level level)
    {
        // Avvio dei servizi, solo lato server (MC)

        super.tickServer(level);

        if (!serviziAvviati)
        {
            TerminalCache.getOrCreateSession(this);
            startJob(new TestHttpServer(this, 80), false);

            serviziAvviati = true;
        }
    }
}
