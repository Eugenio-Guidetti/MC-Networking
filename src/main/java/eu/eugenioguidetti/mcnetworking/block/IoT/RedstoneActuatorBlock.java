package eu.eugenioguidetti.mcnetworking.block.IoT;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 22/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.custom.HostBlock;
import eu.eugenioguidetti.mcnetworking.block.custom.ServerBlock;
import eu.eugenioguidetti.mcnetworking.block.entity.ServerBlockEntity;
import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jspecify.annotations.NonNull;

/**
 *
 * @author Eugenio Guidetti
 */
public class RedstoneActuatorBlock extends ServerBlock
{
    public static final IntegerProperty POWER = BlockStateProperties.POWER;

    public RedstoneActuatorBlock(Properties settings)
    {
        super(settings);
        this.registerDefaultState(this.defaultBlockState().setValue(POWER, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NonNull Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(POWER);
    }

    @Override
    protected BlockEntityType<? extends ServerBlockEntity> getBlockEntityType()
    {
        return ModBlockEntities.REDSTONE_ACTUATOR_BLOCK_ENTITY;
    }

    @Override
    protected boolean hasAnalogOutputSignal(@NonNull BlockState state)
    {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(@NonNull BlockState state,
                                        @NonNull Level level,
                                        @NonNull BlockPos pos,
                                        @NonNull Direction direction)
    {
        if (direction == state.getValue(HostBlock.HORIZONTAL_FACING))
        {
            return 0;
        }

        return state.getValue(POWER);
    }
}
