package eu.eugenioguidetti.mcnetworking.command;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 18/12/2026
 */

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.concurrent.CompletableFuture;

/**
 * Fabric non ha come argomento nativo per i comandi minecraft solo client uno per passare una block pos
 *
 * @author Eugenio Guidetti
 */
public class BlockPosArgumentType implements ArgumentType<BlockPos>
{
    /**
     * Parse the BlockPos from the reader in the x y z format.
     */
    @Override
    public BlockPos parse(StringReader reader) throws CommandSyntaxException
    {
        try
        {
            int x = reader.readInt();
            reader.skipWhitespace();
            int y = reader.readInt();
            reader.skipWhitespace();
            int z = reader.readInt();

            return new BlockPos(x, y, z);
        }
        catch (Exception e)
        {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().create("Invalid BlockPos format. Expected x y z");
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder)
    {
        HitResult hitResult = Minecraft.getInstance().hitResult;

        if (hitResult instanceof BlockHitResult blockHit && hitResult.getType() == HitResult.Type.BLOCK)
        {
            BlockPos pos = blockHit.getBlockPos();

            builder.suggest(pos.getX());
            builder.suggest(pos.getX() + " " + pos.getY());
            builder.suggest(pos.getX() + " " + pos.getY() + " " + pos.getZ());
        }

        return builder.buildFuture();
    }
}
