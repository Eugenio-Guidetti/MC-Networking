package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 02/06/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

/**
 *
 * @author Eugenio Guidetti
 */
public record TcpSegment(int sourcePort, int destPort, int sequenceNumber, int ackNumber, EnumSet<TcpFlag> flags,
                         @Nullable NetworkPayload payload) implements TransportSegment
{
    public static final int TCP_HEADER_LENGTH = 20;

    public TcpSegment
    {
        TransportSegment.validatePort(sourcePort);
        TransportSegment.validatePort(destPort);
        flags = flags.isEmpty() ? EnumSet.noneOf(TcpFlag.class) : EnumSet.copyOf(flags);
    }

    @Override
    public @NonNull String getDisplayString()
    {
        return String.format("[TCP %d->%d] %s seq=%d ack=%d %s",
                             sourcePort,
                             destPort,
                             getFlagsString(),
                             sequenceNumber,
                             ackNumber,
                             (payload != null ? payload.getDisplayString() : "Nessun payload"));
    }

    @Override
    public int getSizeInBytes()
    {
        return TCP_HEADER_LENGTH + (payload != null ? payload.getSizeInBytes() : 0);
    }

    @Override
    public TransportProtocol protocol()
    {
        return TransportProtocol.TCP;
    }


    private @NonNull String getFlagsString()
    {
        if (flags.isEmpty())
        {
            return "Nessun flag";
        }
        return flags.stream().map(Enum::name).collect(java.util.stream.Collectors.joining(", "));
    }
}