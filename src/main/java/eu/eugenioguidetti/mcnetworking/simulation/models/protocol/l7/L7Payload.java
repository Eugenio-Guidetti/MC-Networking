package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 02/06/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.NetworkPayload;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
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
    default @NonNull List<L7Fragment> fragment(int maxBytes)
    {
        int size = getSizeInBytes();

        if (size == 0)
        {
            return List.of(new L7Fragment(this, 0, 1, 0));
        }


        int resto = size % maxBytes;
        boolean divisibile = resto == 0;
        int quoto = size / maxBytes;
        int tot = quoto + (divisibile ? 0 : 1);
        int i = 0;

        List<L7Fragment> fragments = new ArrayList<>(tot);
        while (i < quoto)
        {
            fragments.add(new L7Fragment(this, i, tot, maxBytes));
            i++;
        }
        if (!divisibile)
        {
            fragments.add(new L7Fragment(this, i, tot, resto));
        }

        return fragments;
    }
}