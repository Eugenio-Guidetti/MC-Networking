package eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 21/12/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.logic.protocol.TcpConnection;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpReply;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpRequest;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public interface HttpRequestHandler
{
    HttpReply handle(@NonNull HttpRequest request, @NonNull TcpConnection connection);
}
