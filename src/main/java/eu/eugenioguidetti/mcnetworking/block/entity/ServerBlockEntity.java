package eu.eugenioguidetti.mcnetworking.block.entity;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 16/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l7.HttpServer;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpReply;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpRequest;
import eu.eugenioguidetti.mcnetworking.terminal.ConsoleSession;
import eu.eugenioguidetti.mcnetworking.terminal.TerminalCache;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class ServerBlockEntity extends HostBlockEntity
{
    public ServerBlockEntity(BlockPos pos, BlockState state)
    {
        this(ModBlockEntities.SERVER_BLOCK_ENTITY, pos, state);
    }

    public ServerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }


    @Override
    protected void initialize(BlockPos pos, @NonNull BlockState state)
    {
        super.initialize(pos, state);
        hostname = "Server";
    }


    @Override
    protected void onStart()
    {
        // Avvio dei servizi, solo lato server (MC)

        super.onStart();

        ConsoleSession session = TerminalCache.getOrCreateSession(this).session();

        try
        {
            avviaServizi();
        }
        catch (RuntimeException e)
        {
            session.sendError(Component.translatable("mcnetworking.cli.couldnt_start_services"), e);
        }
    }

    protected void avviaServizi() throws RuntimeException
    {
        HttpServer httpServer = new HttpServer(this).addHandler(HttpRequest.HttpMethod.GET, "/", (request, connection) ->
        {
            return HttpReply.builder(200, "OK").build();
        });
        startJob(httpServer, false);
    }
}
