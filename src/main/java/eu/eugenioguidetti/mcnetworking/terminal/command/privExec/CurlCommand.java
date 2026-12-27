package eu.eugenioguidetti.mcnetworking.terminal.command.privExec;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 23/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l7.CurlJob;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpRequest;
import eu.eugenioguidetti.mcnetworking.terminal.ConsoleSession;
import eu.eugenioguidetti.mcnetworking.terminal.TerminalMode;
import eu.eugenioguidetti.mcnetworking.terminal.command.TerminalCommand;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.Locale;

/**
 *
 * @author Eugenio Guidetti
 */
public class CurlCommand implements TerminalCommand
{
    @Override
    public void execute(@NonNull ConsoleSession session, String @NonNull [] args) throws RuntimeException
    {
        if (!(session.getDevice() instanceof HostBlockEntity host))
        {
            return;
        }

        String[] serverSocket = args[1].split(":", 2);

        Ipv4Address serverAddress = new Ipv4Address(serverSocket[0]);
        int serverPort = serverSocket.length == 2 ? Integer.parseInt(serverSocket[1]) : 80;


        String uri = args.length > 2 ? args[2] : "/";
        if (!uri.startsWith("/"))
        {
            uri = "/" + uri;
        }


        HttpRequest.HttpMethod metodo = args.length > 3 ? HttpRequest.HttpMethod.valueOf(args[3].toUpperCase(Locale.ROOT)) : HttpRequest.HttpMethod.GET;


        String body = args.length > 4 ? String.join(" ", Arrays.copyOfRange(args, 4, args.length)) : null;

        CurlJob job = new CurlJob(host, serverAddress, serverPort, uri, metodo, body);
        host.startJob(job, true);
    }

    @Override
    public boolean canRunCommand(@NonNull ConsoleSession session)
    {
        return session.getCurrentMode() == TerminalMode.PRIV_EXEC && session.getDevice() instanceof HostBlockEntity;
    }

    @Override
    public Component getDescription(@NonNull ConsoleSession session)
    {
        return Component.translatable("mcnetworking.cli.command.description.curl");
    }
}
