package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 04/12/2026
 */

import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 *
 * @author Eugenio Guidetti
 */
public record L7Fragment(@NonNull L7Payload originalPayload, int partIndex, int totalParts, int chunkBytes) implements L7Payload
{
    public int getSizeInBytes()
    {
        return chunkBytes;
    }

    public @NonNull String getDisplayString()
    {
        return String.format("Fragment %d/%d (%dB) of %s",
                             partIndex + 1,
                             totalParts,
                             chunkBytes,
                             originalPayload.getClass().getSimpleName());
    }

    @Override
    public @NonNull List<L7Fragment> fragment(int maxBytes)
    {
        return List.of(this);
    }

    @Override
    public @NonNull String toString()
    {
        return getDisplayString();
    }
}
