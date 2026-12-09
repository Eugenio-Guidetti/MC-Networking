package eu.eugenioguidetti.mcnetworking.terminal.command.test;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 09/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4.TestServerL4Job;
import eu.eugenioguidetti.mcnetworking.terminal.ConsoleSession;
import eu.eugenioguidetti.mcnetworking.terminal.command.TerminalCommand;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class TestServerCommand implements TerminalCommand
{

    @Override
    public void execute(@NonNull ConsoleSession session, String @NonNull [] args)
    {
        if (!(session.getDevice() instanceof HostBlockEntity l4netEntity))
        {
            return;
        }

        int porta;

        if (args.length >= 2)
        {
            porta = Integer.parseInt(args[1]);
        }
        else
        {
            porta = 80;
        }

        session.getDevice().startJob(new TestServerL4Job(l4netEntity, porta), false);
    }

    @Override
    public boolean canRunCommand(@NonNull ConsoleSession session)
    {
        return session.getDevice() instanceof HostBlockEntity;
    }

    @Override
    public String getDescription(@NonNull ConsoleSession session)
    {
        return "test server [porta] Avvia un server TCP di test\n";
    }
}
