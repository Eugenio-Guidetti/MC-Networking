package eu.eugenioguidetti.mcnetworking.simulation.logic.engines;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 12/06/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.models.adress.MacAddress;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l2.EthernetFrame;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public interface L2Engine
{
    void processFrame(@NonNull EthernetFrame frame, @NonNull String from);

    void sendPayload(NetworkPayload payload, MacAddress destMac, String outName);

    void sendFrame(@NonNull EthernetFrame frame, String outName);
}