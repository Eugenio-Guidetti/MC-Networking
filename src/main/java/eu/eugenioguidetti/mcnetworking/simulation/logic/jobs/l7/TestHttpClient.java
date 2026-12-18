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
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class TestHttpClient extends TcpL4Job
{
    private boolean ricevuto = false;

    private final int destPort;
    private final Ipv4Address ipServer;

    public TestHttpClient(HostBlockEntity netEntity, Ipv4Address ipServer, int destPort)
    {
        super(netEntity);

        this.destPort = destPort;
        this.ipServer = ipServer;
    }

    @Override
    protected void onL4Start()
    {
        super.onL4Start();

        L7Payload request = HttpRequest.builder(HttpRequest.HttpMethod.GET, "/").build();

        sendData(request, ipServer, destPort);
    }

    @Override
    public void handlePayload(@NonNull NetworkPayload payload, @NonNull TcpConnection connection)
    {
        if (!(payload instanceof HttpReply reply))
        {
            session.sendOutput("Ricevuto payload non valido: " + payload + "\n");
            connection.close();
            return;
        }

        session.sendOutput(reply + "\n");

        ricevuto = true;

        connection.close();
    }

    @Override
    public void onTcpConnectionClosed(@NonNull TcpConnection connection)
    {
        super.onTcpConnectionClosed(connection);

        session.sendOutput("Connessione chiusa\n");

        terminate();
    }

    @Override
    protected boolean internalTick()
    {
        return ricevuto;
    }
}
