package eu.eugenioguidetti.mcnetworking;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 06/06/2026
 */

import eu.eugenioguidetti.mcnetworking.simulation.logic.NetworkInterface;
import eu.eugenioguidetti.mcnetworking.simulation.logic.engines.AbstractL3Engine;
import eu.eugenioguidetti.mcnetworking.simulation.models.adress.Ipv4Address;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static eu.eugenioguidetti.mcnetworking.GlobalConstants.LOOPBACK_NAME;

/**
 *
 * @author Eugenio Guidetti
 */
public abstract class Utils
{
    public static @NonNull Vec3 getInterfaceCenterPoint(@NonNull BlockPos pos, @NonNull Direction face)
    {
        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY() + 0.5;
        double centerZ = pos.getZ() + 0.5;

        double edgeX = centerX + (face.getStepX() * 0.505); // Evita z fighting
        double edgeY = centerY + (face.getStepY() * 0.505);
        double edgeZ = centerZ + (face.getStepZ() * 0.505);

        return new Vec3(edgeX, edgeY, edgeZ);
    }

    /**
     * Cerca se l'indirizzo IP 'targetIp' appartiene a una rete direttamente connessa a una delle interfacce 'nics'.
     *
     * @return Il nome dell'interfaccia oppure null se non trovata.
     */
    public static AbstractL3Engine.@Nullable OutPacketData getOutPacketData(@NonNull Ipv4Address targetIp,
                                                                            @NonNull Collection<NetworkInterface> nics)
    {
        if (targetIp.isLoopback())
        {
            return new AbstractL3Engine.OutPacketData(Ipv4Address.LOOPBACK, LOOPBACK_NAME);
        }

        for (NetworkInterface nic : nics)
        {
            // Salta interfacce non configurate e di loopback
            if (nic.isLoopback() || !nic.isConnected() || nic.getIpAddress().address().isAllZeros())
            {
                continue;
            }

            if (nic.getIpAddress().contieneIp(targetIp))
            {
                // Rete di destinazione direttamente connessa
                return new AbstractL3Engine.OutPacketData(targetIp, nic.getName());
            }
        }

        return null;
    }


    public static @NonNull String listAvailableCommands(List<String> commands, String draftCommand)
    {
        if (commands == null || commands.isEmpty())
        {
            return Component.translatable("mcnetworking.cli.command.no_available_commands_format", draftCommand).getString();
        }

        commands.sort(String::compareTo);

        StringBuilder sb = new StringBuilder(Component.translatable("mcnetworking.cli.command.available_commands").getString());
        sb.append(commands.getFirst());

        for (int i = 1; i < commands.size(); i++)
        {
            sb.append(", ");
            sb.append(commands.get(i));
        }

        sb.append("\n");
        return sb.toString();
    }


    public static int calcDistanceSquared(@NonNull BlockPos posA, @NonNull BlockPos posB)
    {
        int dist = 0;

        dist += (int) Math.pow(posA.getX() - posB.getX(), 2);
        dist += (int) Math.pow(posA.getY() - posB.getY(), 2);
        dist += (int) Math.pow(posA.getZ() - posB.getZ(), 2);

        return dist;
    }


    public static @NonNull Map<String, String> queryToMap(String query)
    {
        Map<String, String> result = new HashMap<>();

        if (query == null)
        {
            return result;
        }

        String[] pairs = query.split("&");
        for (String pair : pairs)
        {
            String[] keyValue = pair.split("=");
            if (keyValue.length > 1)
            {
                result.put(keyValue[0], keyValue[1]);
            }
            else
            {
                result.put(keyValue[0], ""); // Se non c'è un valore dopo "="
            }
        }

        return result;
    }
}
