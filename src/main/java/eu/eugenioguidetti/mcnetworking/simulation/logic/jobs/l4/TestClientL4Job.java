package eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 17/08/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.protocol.TcpConnection;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.ApplicationPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.L7Payload;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class TestClientL4Job extends TcpL4Job
{
    private boolean ricevuto = false;

    private final int destPort;
    private final Ipv4Address ipServer;

    public TestClientL4Job(HostBlockEntity netEntity, Ipv4Address ipServer, int destPort)
    {
        super(netEntity);

        this.destPort = destPort;
        this.ipServer = ipServer;
    }

    @Override
    protected void onL4Start()
    {
        super.onL4Start();

        session.updateOutput();

        L7Payload payload = new ApplicationPayload("MESSAGGIO");

        sendData(payload, ipServer, destPort);
    }

    @Override
    public void handlePayload(@NonNull NetworkPayload payload, @NonNull TcpConnection connection)
    {
        session.sendOutput(payload + "\n");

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
