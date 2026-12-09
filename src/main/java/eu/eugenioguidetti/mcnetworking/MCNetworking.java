package eu.eugenioguidetti.mcnetworking;

import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import eu.eugenioguidetti.mcnetworking.block.registry.ModBlocks;
import eu.eugenioguidetti.mcnetworking.component.ModDataComponentTypes;
import eu.eugenioguidetti.mcnetworking.creativemodetab.ModCreativeModeTabs;
import eu.eugenioguidetti.mcnetworking.item.ModItems;
import eu.eugenioguidetti.mcnetworking.networking.ModPackets;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/*
TODO:
 --- Gameplay: ---
 - item "busta" per creare PDU custom
 - Rivedere ricetta crafting
 - Scambio connettori fisici interfacce
 .
 --- Funzionalità: ---
 - ServerBlockEntity (estende EndDeviceBlockEntity)
 - Gestione servizi dei server: DNS, DHCP, HTTP
 .
 --- Terminale: ---
 .
 --- Comandi: ---
 .
 --- Protocolli: ---
 - ICMP: gestione PROTOCOL UNREACHABLE e PORT UNREACHABLE
 - routing
 - DNS
 - DHCP
 - HTTP
 .
 --- WebUI: ---
 - Disallineamento posizione verticale cli-input-row
 - Ricezione autocompletamenti su tutte le pagine aperte
 .
 */

public class MCNetworking implements ModInitializer
{
    public static final String MOD_ID = "mc-networking";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize()
    {
        ModCreativeModeTabs.registerModCreativeModeTabs();

        ModDataComponentTypes.registerModDataComponentTypes();

        ModItems.registerModItems();
        ModBlocks.registerModBlocks();
        ModBlockEntities.registerModBlocksEntities();

        ModPackets.registerPackets();
    }
}