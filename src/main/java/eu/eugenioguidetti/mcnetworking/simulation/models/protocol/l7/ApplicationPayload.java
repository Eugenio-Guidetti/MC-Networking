package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 02/06/2026
 */

import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public record ApplicationPayload(String message) implements L7Payload
{
    @Override
    public @NonNull String getDisplayString()
    {
        return message;
    }

    @Override
    public int getSizeInBytes()
    {
        return message.length();
    }
}
