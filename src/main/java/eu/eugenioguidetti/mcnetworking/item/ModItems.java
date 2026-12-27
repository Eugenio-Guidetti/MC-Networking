package eu.eugenioguidetti.mcnetworking.item;

/*
Nome: Eugenio
Cognome: Guidetti
Data: 24/05/2026
 */

import eu.eugenioguidetti.mcnetworking.MCNetworking;
import eu.eugenioguidetti.mcnetworking.item.custom.CableItem;
import eu.eugenioguidetti.mcnetworking.simulation.models.cables.CableType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;

/**
 *
 * @author Eugenio Guidetti
 */
public class ModItems
{
    public static final Item COPPER_STRAIGHT_CABLE = registerItem("copper_straight_cable",
                                                                  props -> new CableItem(props, CableType.COPPER_STRAIGHT),
                                                                  new Item.Properties());

    public static final Item COPPER_CROSSOVER_CABLE = registerItem("copper_crossover_cable",
                                                                   props -> new CableItem(props, CableType.COPPER_CROSSOVER),
                                                                   new Item.Properties());

    public static final Item FIBER_OPTIC_CABLE = registerItem("fiber_optic_cable",
                                                              props -> new CableItem(props, CableType.FIBER_OPTIC),
                                                              new Item.Properties());

    public static final Item SCISSORS = registerItem("scissors", Item::new, new Item.Properties());

    public static final Item RJ45_INTERFACE = registerItem("rj45_interface", Item::new, new Item.Properties());
    public static final Item FIBER_INTERFACE = registerItem("fiber_interface", Item::new, new Item.Properties());

    public static final Item HUB_MOTHERBOARD = registerItem("hub_motherboard", Item::new, new Item.Properties());
    public static final Item SWITCH_MOTHERBOARD = registerItem("switch_motherboard", Item::new, new Item.Properties());
    public static final Item ROUTER_MOTHERBOARD = registerItem("router_motherboard", Item::new, new Item.Properties());
    public static final Item HOST_MOTHERBOARD = registerItem("host_motherboard", Item::new, new Item.Properties());
    public static final Item SERVER_MOTHERBOARD = registerItem("server_motherboard", Item::new, new Item.Properties());

    public static final Item CHASSIS = registerItem("chassis", Item::new, new Item.Properties());


    public static @NonNull ResourceKey<Item> getRK(Item item)
    {
        return BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow();
    }

    private static @NonNull Item registerItem(String name,
                                              @NonNull Function<Item.Properties, Item> function,
                                              Item.@NonNull Properties settings)
    {
        return Registry.register(BuiltInRegistries.ITEM,
                                 Identifier.fromNamespaceAndPath(MCNetworking.MOD_ID, name),
                                 function.apply(settings.setId(ResourceKey.create(Registries.ITEM,
                                                                                  Identifier.fromNamespaceAndPath(MCNetworking.MOD_ID,
                                                                                                                  name)))));
    }

    public static void registerModItems()
    {
        MCNetworking.LOGGER.info("Registering Mod Items for: " + MCNetworking.MOD_ID);
    }
}
