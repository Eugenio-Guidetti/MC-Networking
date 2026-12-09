package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 02/06/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 *
 * @author Eugenio Guidetti
 */
public interface L7Payload extends NetworkPayload
{
    /**
     * Suddivide il payload applicativo in più frammenti di dimensione massima {@code maxBytes}
     * per la segmentazione TCP (MSS).
     */
    @NonNull List<L7Fragment> fragment(int maxBytes);
}