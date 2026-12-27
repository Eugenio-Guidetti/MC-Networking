package eu.eugenioguidetti.mcnetworking.block.IoT;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 22/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.ServerBlockEntity;
import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import eu.eugenioguidetti.mcnetworking.simulation.logic.jobs.l7.HttpServer;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpReply;
import eu.eugenioguidetti.mcnetworking.simulation.models.protocol.l7.HttpRequest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class RedstoneActuatorBlockEntity extends ServerBlockEntity
{
    public RedstoneActuatorBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.REDSTONE_ACTUATOR_BLOCK_ENTITY, pos, state);
    }

    @Override
    protected void initialize(BlockPos pos, @NonNull BlockState state)
    {
        super.initialize(pos, state);

        this.hostname = "Redstone Actuator";
    }

    @Override
    protected void avviaServizi()
    {
        HttpServer httpServer = new HttpServer(this).addHandler(HttpRequest.HttpMethod.POST, "/power", (request, connection) ->
        {
            int power = Integer.parseInt(request.queryToMap().get("power"));

            if (power < 0 || power > 15)
            {
                return HttpReply.builder(400, "Bad Request").body("Valore di potenza " + power + " non valido").build();
            }

            setPowerOutput(power);

            String body = "{\"power\":" + power + "}";
            return HttpReply.builder(200, "OK").addHeader("Content-Type", "application/json; charset=UTF-8").body(body).build();
        });

        startJob(httpServer, false);
    }

    private void setPowerOutput(int powerOutput)
    {
        this.level.setBlock(this.worldPosition, getBlockState().setValue(RedstoneActuatorBlock.POWER, powerOutput), Block.UPDATE_ALL);
    }
}
