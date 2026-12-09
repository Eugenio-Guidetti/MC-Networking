package eu.eugenioguidetti.mcnetworking.simulation.logic.protocol;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 02/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.engines.endDevices.EndDeviceL4Engine;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4.L4Job;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TcpConnectionKey;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TcpFlag;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TcpSegment;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TransportProtocol;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.L7Payload;
import org.jspecify.annotations.NonNull;

import java.util.*;

/**
 *
 * @author Eugenio Guidetti
 */
public class TcpManager
{
    Map<TcpConnectionKey, TcpConnection> activeConnections = new HashMap<>();

    private final EndDeviceL4Engine l4Engine;
    private final HostBlockEntity l4NetEntity;


    public TcpManager(EndDeviceL4Engine l4Engine, HostBlockEntity l4NetEntity)
    {
        this.l4Engine = l4Engine;
        this.l4NetEntity = l4NetEntity;
    }

    public boolean handleTcp(@NonNull TcpSegment segment, @NonNull Ipv4Address sourceIp)
    {
        int localPort = segment.destPort();
        TcpConnectionKey connectionKey = new TcpConnectionKey(l4NetEntity.getIpAddress(), localPort, sourceIp, segment.sourcePort());

        // Inoltra il segmento ricevuto alla connessione già esistente
        if (activeConnections.containsKey(connectionKey))
        {
            activeConnections.get(connectionKey).onSegmentReceived(segment);
            return true;
        }

        if (segment.flags().contains(TcpFlag.RST))
        {
            return true;
        }

        // Crea nuova connessione su una porta che era già in ascolto (PASSIVE OPEN)
        EndDeviceL4Engine.PortKey portKey = new EndDeviceL4Engine.PortKey(localPort, TransportProtocol.TCP);
        Optional<L4Job> listeningJob = l4Engine.getL4JobByPortKey(portKey);

        if (segment.flags().size() == 1 && segment.flags().contains(TcpFlag.SYN) && listeningJob.isPresent())
        {
            TcpConnection connection = new TcpConnection(connectionKey, l4Engine, this);
            activeConnections.put(connectionKey, connection);

            connection.onSegmentReceived(segment);

            return true;
        }

        // Porta chiusa
        TcpSegment rstSegment = getRstSegment(segment);
        l4Engine.sendSegment(rstSegment, sourceIp);

        return true;
    }


    public void sendPayload(int sourcePort, int destPort, @NonNull Ipv4Address destIp, @NonNull L7Payload payload)
    {
        TcpConnectionKey connectionKey = new TcpConnectionKey(l4NetEntity.getIpAddress(), sourcePort, destIp, destPort);
        TcpConnection connection;

        // Se esiste già una connessione TCP con il socket di destinazione la usa
        if (activeConnections.containsKey(connectionKey))
        {
            connection = activeConnections.get(connectionKey);
        }
        else
        {
            // Altrimenti, crea una nuova connessione e accoda il payload da inviare (ACTIVE OPEN)

            connection = new TcpConnection(connectionKey, l4Engine, this);
            activeConnections.put(connectionKey, connection);

            connection.open();
        }

        connection.send(payload);
    }


    public void removeConnection(TcpConnectionKey connectionKey)
    {
        activeConnections.remove(connectionKey);
    }

    public void closeConnectionsByLocalPort(int localPort)
    {
        closeConnectionsByLocalPorts(Set.of(localPort));
    }

    public void closeConnectionsByLocalPorts(@NonNull Set<Integer> localPorts)
    {
        if (localPorts.isEmpty())
        {
            return;
        }

        List<TcpConnection> connectionsToClose = new ArrayList<>();
        for (var entry : activeConnections.entrySet())
        {
            if (localPorts.contains(entry.getKey().localPort()))
            {
                connectionsToClose.add(entry.getValue());
            }
        }

        connectionsToClose.forEach(TcpConnection::close);
    }


    private static @NonNull TcpSegment getRstSegment(@NonNull TcpSegment segment)
    {
        EnumSet<TcpFlag> rstFlags = segment.flags().contains(TcpFlag.ACK) ? EnumSet.of(TcpFlag.RST) : EnumSet.of(TcpFlag.RST, TcpFlag.ACK);

        int rstSeq = segment.flags().contains(TcpFlag.ACK) ? segment.ackNumber() : 0;
        int rstAck = segment.flags().contains(TcpFlag.ACK) ? 0 : segment.sequenceNumber() + 1;

        return new TcpSegment(segment.destPort(), segment.sourcePort(), rstSeq, rstAck, rstFlags, null);
    }


    public void tick()
    {
        // Copia difensiva: dentro tick() le connessioni si possono chiudere da sole e rimuovere da activeConnections
        for (TcpConnection connection : List.copyOf(activeConnections.values()))
        {
            connection.tick();
        }
    }
}
