package eu.eugenioguidetti.mcnetworking;

import eu.eugenioguidetti.mcnetworking.block.registry.ModBlockEntities;
import eu.eugenioguidetti.mcnetworking.block.registry.ModBlocks;
import eu.eugenioguidetti.mcnetworking.command.ModClientCommands;
import eu.eugenioguidetti.mcnetworking.component.ModDataComponentTypes;
import eu.eugenioguidetti.mcnetworking.creativemodetab.ModCreativeModeTabs;
import eu.eugenioguidetti.mcnetworking.item.ModItems;
import eu.eugenioguidetti.mcnetworking.networking.ModPackets;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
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
 - Gestione servizi dei server: DNS, DHCP
 - Server HTTP
 - Client HTTP (comando curl)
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
 - Risolvere problemi TCP
 .
 --- WebUI: ---
 - Client HTTP tramite browser giocatore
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

        ClientCommandRegistrationCallback.EVENT.register(ModClientCommands::registerModCommands);
    }
}