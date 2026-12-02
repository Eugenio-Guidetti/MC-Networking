package eu.eugenioguidetti.mcnetworking.terminal.command.ip;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 30/07/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.terminal.ConsoleSession;
import eu.eugenioguidetti.mcnetworking.terminal.TerminalMode;
import eu.eugenioguidetti.mcnetworking.terminal.command.UndoableTerminalCommand;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class IpDefaultGatewayCommand implements UndoableTerminalCommand
{
    @Override
    public void execute(@NonNull ConsoleSession session,
                        String @NonNull [] args) throws IllegalArgumentException, ArrayIndexOutOfBoundsException
    {
        if (!(session.getDevice() instanceof HostBlockEntity host))
        {
            throw new IllegalStateException(String.format(Component
                                                                  .translatable(
                                                                          "mcnetworking.cli.command.cant_assign_default_gateway_to_format")
                                                                  .getString(), session.getDevice().getClass().getSimpleName()));
        }

        Ipv4Address dg = new Ipv4Address(args[1]);

        if (dg.isLoopback() || dg.isBroadcast())
        {
            throw new IllegalArgumentException(String.format(Component
                                                                     .translatable("mcnetworking.cli.command.invalid_default_gateway_format")
                                                                     .getString(), dg));
        }

        host.setDefaultGateway(dg);
    }

    @Override
    public boolean canRunCommand(@NonNull ConsoleSession session)
    {
        return session.getCurrentMode().equals(TerminalMode.GLOBAL_CONFIG) && session.getDevice() instanceof HostBlockEntity;
    }

    @Override
    public String getDescription(@NonNull ConsoleSession session)
    {
        return Component.translatable("mcnetworking.cli.command.description.ip.default_gateway").getString();
    }

    @Override
    public void undo(@NonNull ConsoleSession session, String @NonNull [] args)
    {
        if (!(session.getDevice() instanceof HostBlockEntity host))
        {
            throw new IllegalStateException(String.format(Component
                                                                  .translatable(
                                                                          "mcnetworking.cli.command.cant_assign_default_gateway_to_format")
                                                                  .getString(), session.getDevice().getClass().getSimpleName()));
        }

        host.setDefaultGateway(Ipv4Address.ALL_ZEROS);
    }
}