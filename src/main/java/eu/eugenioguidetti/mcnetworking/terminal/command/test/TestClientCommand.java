package eu.eugenioguidetti.mcnetworking.terminal.command.test;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 09/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4.TestClientL4Job;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.terminal.ConsoleSession;
import eu.eugenioguidetti.mcnetworking.terminal.command.TerminalCommand;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class TestClientCommand implements TerminalCommand
{
    @Override
    public void execute(@NonNull ConsoleSession session, String @NonNull [] args)
    {
        if (!(session.getDevice() instanceof HostBlockEntity l4netEntity))
        {
            return;
        }

        Ipv4Address ipServer = new Ipv4Address("192.168.1.15");
        int porta = 80;

        if (args.length >= 2)
        {
            ipServer = new Ipv4Address(args[1]);

            if (args.length >= 3)
            {
                porta = Integer.parseInt(args[2]);
            }
        }

        session.getDevice().startJob(new TestClientL4Job(l4netEntity, ipServer, porta), true);
    }

    @Override
    public boolean canRunCommand(@NonNull ConsoleSession session)
    {
        return session.getDevice() instanceof HostBlockEntity;
    }

    @Override
    public String getDescription(@NonNull ConsoleSession session)
    {
        return "test client [ip_server [porta]] Avvia un client TCP di test\n";
    }
}
