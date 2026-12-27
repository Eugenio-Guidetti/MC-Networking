package eu.eugenioguidetti.mcnetworking.block.IoT;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 21/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.ServerBlockEntity;
import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l7.HttpServer;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpReply;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpRequest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class RedstoneSensorBlockEntity extends ServerBlockEntity
{
    public RedstoneSensorBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.REDSTONE_SENSOR_BLOCK_ENTITY, pos, state);
    }

    @Override
    protected void initialize(BlockPos pos, @NonNull BlockState state)
    {
        super.initialize(pos, state);

        this.hostname = "Redstone Sensor";
    }

    @Override
    protected void avviaServizi()
    {
        HttpServer httpServer = new HttpServer(this).addHandler(HttpRequest.HttpMethod.GET, "/power", (request, connection) ->
        {
            if (this.getLevel() == null)
            {
                return new HttpReply(500, "Internal Server Error");
            }

            int power = getBlockState().getValue(RedstoneSensorBlock.POWER);

            String body = "{\"power\":" + power + "}";

            return HttpReply.builder(200, "OK").addHeader("Content-Type", "application/json; charset=UTF-8").body(body).build();
        });

        startJob(httpServer, false);
    }
}
