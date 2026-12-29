package eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 16/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4.TcpL4Job;
import eu.eugenioguidetti.mcnetworking.simulation.logic.protocol.TcpConnection;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpReply;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpRequest;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Eugenio Guidetti
 */
public class HttpServer extends TcpL4Job
{
    private record EndpointKey(HttpRequest.HttpMethod method, String path)
    {
    }

    private final Map<EndpointKey, HttpRequestHandler> handlers = new HashMap<>();

    public HttpServer(@NonNull HostBlockEntity l4netEntity)
    {
        this(l4netEntity, 80);
    }

    public HttpServer(@NonNull HostBlockEntity l4netEntity, int port)
    {
        super(l4netEntity, port);
    }


    public HttpServer addHandler(HttpRequest.HttpMethod method, String path, HttpRequestHandler handler)
    {
        EndpointKey key = new EndpointKey(method, path);

        handlers.put(key, handler);

        return this;
    }

    private boolean hasHandlerForPath(String path)
    {
        for (EndpointKey key : handlers.keySet())
        {
            if (key.path.equals(path))
            {
                return true;
            }
        }

        return false;
    }


    @Override
    protected void onL4Start()
    {
        super.onL4Start();

        session.sendOutput(Component.translatable("mcnetworking.cli.command.http_server_started_format", getLocalPort()));
    }

    @Override
    protected final void handlePayload(@NonNull NetworkPayload payload, @NonNull TcpConnection connection)
    {
        if (!(payload instanceof HttpRequest request))
        {
            // Ricevuto payload non valido
            connection.close();
            return;
        }

        HttpRequest.HttpMethod method = request.getMethod();
        String path = request.getPath();
        EndpointKey key = new EndpointKey(method, path);
        HttpRequestHandler handler = handlers.get(key);
        HttpReply reply;

        if (handler != null)
        {
            try
            {
                reply = handler.handle(request, connection);
            }
            catch (Exception e)
            {
                reply = HttpReply.builder(500, "Internal Server Error").body(e.toString()).build();
            }
        }
        else if (hasHandlerForPath(path))
        {
            reply = HttpReply.builder(405, "Method Not Allowed").build();
        }
        else
        {
            reply = HttpReply.builder(404, "Not Found").body("Endpoint non trovato: " + method + " " + path).build();
        }

        connection.send(reply);
    }


    @Override
    protected boolean internalTick()
    {
        return false;
    }
}
