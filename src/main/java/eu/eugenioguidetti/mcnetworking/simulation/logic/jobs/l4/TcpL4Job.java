package eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 03/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.protocol.TcpConnection;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TransportProtocol;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TransportSegment;
import org.jspecify.annotations.NonNull;

/**
 * Questa interfaccia serve a fornire ai Job L4 gli eventi del ciclo di vita delle connessioni TCP
 *
 * @author Eugenio Guidetti
 */
public abstract class TcpL4Job extends L4Job
{
    protected TcpL4Job(@NonNull HostBlockEntity l4netEntity)
    {
        super(l4netEntity, TransportProtocol.TCP);
    }

    protected TcpL4Job(@NonNull HostBlockEntity l4netEntity, int port)
    {
        super(l4netEntity, TransportProtocol.TCP, port);
    }

    @Override
    public final void onSegmentReceived(@NonNull TransportSegment segment, @NonNull Ipv4Address sourceIp)
    {
        // Non usato in TCP: i dati passano da onTcpDataReceived(TcpConnection)
    }

    public void onTcpConnectionEstablished(@NonNull TcpConnection connection)
    {
    }

    public void onTcpDataReceived(@NonNull TcpConnection connection)
    {
        NetworkPayload payload;
        while ((payload = connection.pollPayload()) != null)
        {
            handlePayload(payload, connection);
        }
    }

    protected abstract void handlePayload(@NonNull NetworkPayload payload, @NonNull TcpConnection connection);

    /**
     * Chiamato una volta quando il peer remoto invia FIN (lo stato passa a CLOSE_WAIT).
     */
    public void onTcpPeerClosed(@NonNull TcpConnection connection)
    {
        connection.close();
    }

    /**
     * Chiamato una volta sola alla chiusura definitiva (lo stato passa a CLOSED).
     */
    public void onTcpConnectionClosed(@NonNull TcpConnection connection)
    {
    }
}
