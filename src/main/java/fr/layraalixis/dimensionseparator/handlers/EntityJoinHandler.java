package fr.layraalixis.dimensionseparator.handlers;

import fr.layraalixis.dimensionseparator.DimensionSeparatorConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod.EventBusSubscriber(modid = "dimensionseparator")
public class EntityJoinHandler {

    private static final Logger LOGGER = LogManager.getLogger("DimensionSeparator");

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        Entity entity = event.getEntity();

        if (entity.getPersistentData().getBoolean("DimSepBypass")) {
            entity.getPersistentData().remove("DimSepBypass");
            return;
        }

        ResourceLocation id = EntityType.getKey(entity.getType());
        if (id == null) return;

        var dim = level.dimension();

        LOGGER.info("EntityJoinLevel: dim={} id={} class={}",
                dim.location(), id, entity.getClass().getSimpleName());

        if (DimensionSeparatorConfig.shouldBlock(dim, id.getNamespace(), id.toString(), "mobs")) {
            event.setCanceled(true);
        }
    }
}