package fr.layraalixis.dimensionseparator.mixin;

import fr.layraalixis.dimensionseparator.DimensionSeparatorConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(StructureStart.class)
public class StructureStartMixin {

    @Inject(
            method = "placeInChunk",
            at = @At("HEAD"),
            cancellable = true
    )
    private void blockStructure(WorldGenLevel level,
                                StructureManager structureManager,
                                ChunkGenerator generator,
                                RandomSource random,
                                BoundingBox box,
                                ChunkPos chunkPos,
                                CallbackInfo ci) {
        var dim = level.getLevel().dimension();

        var id = level.registryAccess()
                .registryOrThrow(Registries.STRUCTURE)
                .getKey(((StructureStart)(Object)this).getStructure());

        if(id == null) return;

        if (DimensionSeparatorConfig.shouldBlock(dim, id.getNamespace(), id.toString(), "structures")) {
            ci.cancel();
        }
    }
}
