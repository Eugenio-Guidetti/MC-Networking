package eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l7;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 16/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l4.L4Job;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TransportProtocol;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l4.TransportSegment;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class HttpServer extends L4Job
{
    public HttpServer(@NonNull HostBlockEntity l4netEntity)
    {
        super(l4netEntity, TransportProtocol.TCP, 80);
    }

    public HttpServer(@NonNull HostBlockEntity l4netEntity, int port)
    {
        super(l4netEntity, TransportProtocol.TCP, port);
    }

    @Override
    public void onSegmentReceived(@NonNull TransportSegment segment, @NonNull Ipv4Address sourceIp)
    {

    }

    @Override
    protected boolean internalTick()
    {
        return false;
    }
}
