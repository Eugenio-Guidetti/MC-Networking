package eu.eugenioguidetti.mcnetworking.terminal.command.show;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 30/07/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.RouterBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.engines.networkDevices.RoutingTable;
import eu.eugenioguidetti.mcnetworking.terminal.ConsoleSession;
import eu.eugenioguidetti.mcnetworking.terminal.TerminalMode;
import eu.eugenioguidetti.mcnetworking.terminal.command.TerminalCommand;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class ShowRoutingTableCommand implements TerminalCommand
{
    @Override
    public void execute(@NonNull ConsoleSession session, String @NonNull [] args)
    {
        RoutingTable routingTable = null;

        if (!(session.getDevice() instanceof RouterBlockEntity router))
        {
            return;
        }

        session.sendOutput(router.getRoutingTableString());
    }

    @Override
    public boolean canRunCommand(@NonNull ConsoleSession session)
    {
        return session
                .getCurrentMode()
                .equals(TerminalMode.PRIV_EXEC) && session.getDevice() instanceof RouterBlockEntity routerBlockEntity;
    }

    @Override
    public String getDescription(@NonNull ConsoleSession session)
    {
        return Component.translatable("mcnetworking.cli.command.description.show.routing_table").getString();
    }
}
