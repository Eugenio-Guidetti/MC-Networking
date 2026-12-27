package eu.eugenioguidetti.mcnetworking.block.IoT;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 21/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.custom.ServerBlock;
import eu.eugenioguidetti.mcnetworking.block.entity.ServerBlockEntity;
import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 *
 * @author Eugenio Guidetti
 */
public class RedstoneSensorBlock extends ServerBlock
{
    public static final IntegerProperty POWER = BlockStateProperties.POWER;

    public RedstoneSensorBlock(Properties settings)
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
        return ModBlockEntities.REDSTONE_SENSOR_BLOCK_ENTITY;
    }


    @Override
    protected boolean shouldRedstoneWireConnectTo(@NonNull BlockState state,
                                                  @NonNull BlockGetter level,
                                                  @NonNull BlockPos pos,
                                                  @Nullable Direction direction)
    {
        return true;
    }

    @Override
    protected void neighborChanged(@NonNull BlockState state,
                                   @NonNull Level level,
                                   @NonNull BlockPos pos,
                                   @NonNull Block block,
                                   @Nullable Orientation orientation,
                                   boolean movedByPiston)
    {
        int newPower = level.getBestNeighborSignal(pos);
        level.setBlock(pos, state.setValue(RedstoneActuatorBlock.POWER, newPower), Block.UPDATE_ALL);
    }
}
