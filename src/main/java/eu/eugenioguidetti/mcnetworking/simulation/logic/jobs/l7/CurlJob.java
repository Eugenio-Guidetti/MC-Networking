package eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 17/08/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4.TcpL4Job;
import eu.eugenioguidetti.mcnetworking.simulation.logic.protocol.TcpConnection;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpReply;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpRequest;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.L7Payload;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class CurlJob extends TcpL4Job
{
    private final Ipv4Address destIp;
    private final int destPort;
    private final String uri;
    private final HttpRequest.HttpMethod metodo;
    private final String body;

    public CurlJob(@NonNull HostBlockEntity l4netEntity,
                   @NonNull Ipv4Address destIp,
                   int destPort,
                   @NonNull String uri,
                   HttpRequest.HttpMethod metodo,
                   String body)
    {
        super(l4netEntity);

        this.destIp = destIp;
        this.destPort = destPort;
        this.uri = uri;
        this.metodo = metodo;
        this.body = body;
    }


    @Override
    protected void onL4Start()
    {
        super.onL4Start();

        L7Payload request = HttpRequest
                .builder(metodo, uri)
                .addHeader("User-Agent", this.getClass().getSimpleName())
                .addHeader("Accept", "*/*")
                .body(body)
                .build();

        sendData(request, destIp, destPort);
    }

    @Override
    public void handlePayload(@NonNull NetworkPayload payload, @NonNull TcpConnection connection)
    {
        if (!(payload instanceof HttpReply reply))
        {
            session.sendOutput(Component.translatable("mcnetworking.cli.command.curl.received_invalid_payload_format", payload));
            connection.close();
            return;
        }

        session.sendOutput(reply + "\n");

        connection.close();
    }

    @Override
    public void onTcpConnectionClosed(@NonNull TcpConnection connection)
    {
        super.onTcpConnectionClosed(connection);

        session.sendOutput(Component.translatable("mcnetworking.cli.command.curl.connection_closed"));

        terminate();
    }

    @Override
    protected boolean internalTick()
    {
        return false;
    }
}
