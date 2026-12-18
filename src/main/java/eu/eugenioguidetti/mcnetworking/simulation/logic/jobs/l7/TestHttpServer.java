package eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 03/10/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4.TcpL4Job;
import eu.eugenioguidetti.mcnetworking.simulation.logic.protocol.TcpConnection;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TcpConnectionKey;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpReply;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpRequest;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.L7Payload;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class TestHttpServer extends TcpL4Job
{
    public TestHttpServer(@NonNull HostBlockEntity l4netEntity, int port)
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

        if (!(payload instanceof HttpRequest request))
        {
            session.sendOutput("Ricevuto payload non valido: " + payload + "\n");
            connection.close();
            return;
        }

        session.sendOutput("Rispondo a: " + request.getDisplayString() + "\n");

        L7Payload reply = HttpReply.builder(200, "OK").body("Risposta alla richiesta: \n" + request.getDisplayString()).build();
        Ipv4Address destIp = connectionKey.remoteIp();
        int destPort = connectionKey.remotePort();

        sendData(reply, destIp, destPort);
    }


    @Override
    public void onTcpConnectionClosed(@NonNull TcpConnection connection)
    {
        session.sendOutput("Client disconnesso: " + connection.getConnectionKey() + "\n");
        connection.close();
    }

    @Override
    protected boolean internalTick()
    {
        return false;
    }
}
