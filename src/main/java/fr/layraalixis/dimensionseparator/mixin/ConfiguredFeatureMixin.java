package fr.layraalixis.dimensionseparator.mixin;

import fr.layraalixis.dimensionseparator.DimensionSeparatorConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ConfiguredFeature.class)
public class ConfiguredFeatureMixin {

    @Inject(
            method = "place",
            at = @At("HEAD"),
            cancellable = true
    )
    private void preventNamespaceGen(WorldGenLevel context,
                                     ChunkGenerator chunkGenerator,
                                     RandomSource random,
                                     BlockPos pos,
                                     CallbackInfoReturnable<Boolean> cir){

        var dim = context.getLevel().dimension();
        var id = context.registryAccess()
                .registryOrThrow(Registries.CONFIGURED_FEATURE)
                .getKey((ConfiguredFeature<?, ?>)(Object)this);

        if (id != null && DimensionSeparatorConfig.shouldBlock(dim, id.getNamespace(), id.toString(), "features")) {
            cir.setReturnValue(false);
        }
    }
}
