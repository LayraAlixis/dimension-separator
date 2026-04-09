package fr.layraalixis.dimensionseparator.mixin;

import fr.layraalixis.dimensionseparator.DimensionSeparatorConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.registries.Registries;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.apache.logging.log4j.Logger;

@Mixin(PlacedFeature.class)
public class FeatureMixin {

    @Inject(
        method = "place",
        at = @At("HEAD"), 
        cancellable = true
    )
    private void blockFeature(WorldGenLevel level, ChunkGenerator pGenerator, RandomSource pRandom, BlockPos pPos, CallbackInfoReturnable<Boolean> cir) {

        var dim = level.getLevel().dimension();

        var id = level.registryAccess()
                .registryOrThrow(Registries.PLACED_FEATURE)
                .getKey((PlacedFeature)(Object)this);

        if (id != null && DimensionSeparatorConfig.shouldBlock(dim, id.getNamespace(), id.toString(), "features")) {
            cir.setReturnValue(false);
        }
    }
}
