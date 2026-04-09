package fr.layraalixis.dimensionseparator.handlers;

import fr.layraalixis.dimensionseparator.DimensionSeparatorConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod.EventBusSubscriber(modid = "dimensionseparator")
public class PlayerInteractHandler {

    private static final Logger LOGGER = LogManager.getLogger("DimensionSeparator");

    // Right-click on block
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        checkAndBlock(event, level);
    }

    // Right-click in an empty area
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        checkAndBlock(event, level);
    }

    // Right-click on an entity
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        checkAndBlock(event, level);
    }

    private static void checkAndBlock(PlayerInteractEvent event, ServerLevel level) {
        Item item = event.getItemStack().getItem();
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        if (id == null) return;

        var dim = level.dimension();

        if (DimensionSeparatorConfig.shouldBlock(dim, id.getNamespace(), id.toString(), "items")) {
            event.setCanceled(true);
            LOGGER.info("Item bloqué : {} dans {}", id, dim.location());
        }
    }
}