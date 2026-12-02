package eu.eugenioguidetti.mcnetworking.simulation.logic.engines;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 12/06/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l3.Ipv4Packet;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public interface L3Engine
{
    void processPacket(@NonNull Ipv4Packet packet, @NonNull String from);

    void sendPayload(NetworkPayload payload, Ipv4Address destIp, int ttl);

    void sendPacket(@NonNull Ipv4Packet packet);

    void sendPacket(@NonNull Ipv4Packet packet, AbstractL3Engine.OutPacketData outPacketData);
}
