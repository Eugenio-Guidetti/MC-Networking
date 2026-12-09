package eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 03/10/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.protocol.TcpConnection;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TcpConnectionKey;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.ApplicationPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.L7Payload;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class TestServerL4Job extends TcpL4Job
{
    public TestServerL4Job(@NonNull HostBlockEntity l4netEntity, int port)
    {
        super(l4netEntity, port);
    }

    @Override
    protected void onL4Start()
    {
        super.onL4Start();

        session.sendOutput("Server avviato sulla porta: " + getLocalPort() + "/" + protocol.name() + "\n");
    }

    @Override
    public void onTcpConnectionEstablished(@NonNull TcpConnection connection)
    {
        session.sendOutput("Client connesso: " + connection.getConnectionKey() + "\n");
    }

    @Override
    public void handlePayload(@NonNull NetworkPayload payload, @NonNull TcpConnection connection)
    {
        TcpConnectionKey connectionKey = connection.getConnectionKey();

        session.sendOutput("Rispondo a: " + payload.getDisplayString() + "\n");

        L7Payload reply = new ApplicationPayload("RISPOSTA a: " + payload.getDisplayString());
        Ipv4Address destIp = connectionKey.remoteIp();
        int destPort = connectionKey.remotePort();

        sendData(reply, destIp, destPort);
    }


    @Override
    public void onTcpConnectionClosed(@NonNull TcpConnection connection)
    {
        session.sendOutput("Client disconnesso: " + connection.getConnectionKey() + "\n");
    }

    @Override
    protected boolean internalTick()
    {
        return false;
    }
}
