package eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 02/12/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;

/**
 *
 * @author Eugenio Guidetti
 */
public record TcpConnectionKey(Ipv4Address localIp, Integer localPort, Ipv4Address remoteIp, Integer remotePort)
{
}