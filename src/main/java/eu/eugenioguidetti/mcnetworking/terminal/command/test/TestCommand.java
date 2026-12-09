package eu.eugenioguidetti.mcnetworking.terminal.command.test;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 17/08/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.terminal.ConsoleSession;
import eu.eugenioguidetti.mcnetworking.terminal.command.CommandRegistrar;
import eu.eugenioguidetti.mcnetworking.terminal.command.TerminalCommand;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;

/**
 *
 * @author Eugenio Guidetti
 */
public class TestCommand extends CommandRegistrar implements TerminalCommand
{
    public TestCommand()
    {
        super();

        commands.put("client", new TestClientCommand());
        commands.put("server", new TestServerCommand());
    }

    @Override
    public void execute(@NonNull ConsoleSession session, String @NonNull [] args)
    {
        String[] newArgs = Arrays.copyOfRange(args, 1, args.length);
        processInput(session, newArgs);

        session.getDevice().sync();
    }

    @Override
    public boolean canRunCommand(@NonNull ConsoleSession session)
    {
        return session.getDevice() instanceof HostBlockEntity;
    }

    @Override
    public String getDescription(@NonNull ConsoleSession session)
    {
        return "Creazione di job L4 di test\n";
    }
}
