package eu.eugenioguidetti.mcnetworking.block.custom;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 16/12/2026
 */

import eu.eugenioguidetti.mcnetworking.block.entity.HostBlockEntity;
import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 *
 * @author Eugenio Guidetti
 */
public class ServerBlock extends HostBlock
{
    public ServerBlock(Properties settings)
    {
        super(settings);
    }

    @Override
    protected BlockEntityType<? extends HostBlockEntity> getBlockEntityType()
    {
        return ModBlockEntities.SERVER_BLOCK_ENTITY;
    }
}
