package eu.eugenioguidetti.mcnetworking.command;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 18/12/2026
 */

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import eu.eugenioguidetti.mcnetworking.block.entity.NetworkingBlockEntity;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;


/**
 *
 * @author Eugenio Guidetti
 */
public class ModClientCommands
{
    private static final DateTimeFormatter FILE_NAME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    public static void registerModCommands(@NonNull CommandDispatcher<FabricClientCommandSource> dispatcher,
                                           CommandBuildContext registryAccess)
    {
        dispatcher.register(ClientCommands
                                    .literal("exporttopology")
                                    .then(ClientCommands
                                                  .argument("pos", new BlockPosArgumentType())
                                                  .executes(ModClientCommands::executeCommandWithArg)));
    }

    private static int executeCommandWithArg(@NonNull CommandContext<FabricClientCommandSource> context)
    {
        BlockPos pos = context.getArgument("pos", BlockPos.class);
        ClientLevel level = context.getSource().getLevel();

        if (!(level.getBlockEntity(pos) instanceof NetworkingBlockEntity netEntity))
        {
            String errore = Component
                    .translatable("mcnetworking.command.exporttopology.invalid_block_format", pos.toShortString())
                    .getString();
            context.getSource().sendError(Component.literal(errore));
            return -1;
        }

        StringBuilder output = new StringBuilder(Component.translatable("mcnetworking.command.exporttopology.title").getString());

        HashSet<BlockPos> giaVisti = new HashSet<>();

        try
        {
            appendInfoRecursive(level, pos, giaVisti, output);

            Path exportDir = Minecraft.getInstance().gameDirectory.toPath().resolve("exports");
            Files.createDirectories(exportDir);

            String timestamp = LocalDateTime.now().format(FILE_NAME_FORMATTER);
            String fileName = String.format("topology_%d_%d_%d_%s.txt", pos.getX(), pos.getY(), pos.getZ(), timestamp);
            Path outputFile = exportDir.resolve(fileName);

            Files.writeString(outputFile, output.toString(), StandardCharsets.UTF_8);

            Component fileLink = Component
                    .literal(fileName)
                    .withStyle(ChatFormatting.UNDERLINE)
                    .withStyle(style -> style.withClickEvent(new ClickEvent.OpenFile(outputFile.toAbsolutePath().toString())));

            context.getSource().sendFeedback(Component.translatable("mcnetworking.command.exporttopology.success", fileLink));

            return Command.SINGLE_SUCCESS;
        }
        catch (Exception e)
        {
            String errore = String.format(Component.translatable("mcnetworking.cli.error_format").getString(), e.getMessage());
            context.getSource().sendError(Component.literal(errore));

            return -1;
        }
    }

    private static void appendInfoRecursive(ClientLevel level, BlockPos pos, @NonNull HashSet<BlockPos> giaVisti, StringBuilder output)
    {
        if (giaVisti.contains(pos))
        {
            return;
        }

        if (!(level.getBlockEntity(pos) instanceof NetworkingBlockEntity netEntity))
        {
            String errore = String.format(Component.translatable("mcnetworking.command.exporttopology.invalid_block_format").getString(),
                                          pos.toShortString());
            throw new IllegalStateException(errore);
        }

        output.append("\n");
        output.append(netEntity.getBlockInfo());
        giaVisti.add(pos);

        for (BlockPos neighbour : netEntity.getConnectedDevicesPos())
        {
            appendInfoRecursive(level, neighbour, giaVisti, output);
        }
    }
}
