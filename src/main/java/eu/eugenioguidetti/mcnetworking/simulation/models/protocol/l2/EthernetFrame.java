package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l2;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 02/06/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.models.adress.MacAddress;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l3.Ipv4Packet;
import org.jspecify.annotations.NonNull;

import static eu.eugenioguidetti.mcnetworking.GlobalConstants.*;

/**
 *
 * @author Eugenio Guidetti
 */
public record EthernetFrame(MacAddress sourceMac, MacAddress destMac, NetworkPayload payload) implements NetworkPayload
{
    public static final int ETHERNET_HEADER_LENGTH = 18;

    public int ethernetType()
    {
        return switch (payload)
        {
            case Ipv4Packet _ -> IPV4_ETH_TYPE;
            case ArpPayload _ -> ARP_ETH_TYPE;
            default -> DEFAULT_ETH_TYPE;
        };
    }

    public @NonNull EthernetFrame copy()
    {
        return new EthernetFrame(sourceMac, destMac, payload);
    }

    @Override
    public @NonNull String getDisplayString()
    {
        return String.format("[ETH %s -> %s] %s", sourceMac, destMac, payload.getDisplayString());
    }

    @Override
    public int getSizeInBytes()
    {
        return ETHERNET_HEADER_LENGTH + payload.getSizeInBytes();
    }
}