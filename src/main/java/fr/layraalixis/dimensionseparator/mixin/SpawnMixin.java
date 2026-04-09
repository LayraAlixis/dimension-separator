package fr.layraalixis.dimensionseparator.mixin;

import fr.layraalixis.dimensionseparator.DimensionSeparatorConfig;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Array;
import java.util.Arrays;

@Mixin(NaturalSpawner.class)
public class SpawnMixin {

    private static final Logger LOGGER = LogManager.getLogger("DimensionSeparator");

    @Inject(method = "spawnMobsForChunkGeneration",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void blockBiomeSpawn(
            ServerLevelAccessor pLevelAccessor,
            Holder<Biome> pBiome,
            ChunkPos pChunkPos,
            RandomSource pRandom,
            CallbackInfo ci) {

        if (!(pLevelAccessor instanceof ServerLevel level)) return;

        var dim = level.dimension();
        var mobSettings = pBiome.value().getMobSettings();

        boolean shouldBlock = Arrays.stream(MobCategory.values())
                .flatMap(category -> mobSettings.getMobs(category).unwrap().stream())
                .anyMatch(spawnerData -> {
                    var id = EntityType.getKey(spawnerData.type);
                    return id != null && DimensionSeparatorConfig.shouldBlock(
                            dim, id.getNamespace(), id.toString(), "mobs");
                });

        if (shouldBlock) ci.cancel();
    }
}