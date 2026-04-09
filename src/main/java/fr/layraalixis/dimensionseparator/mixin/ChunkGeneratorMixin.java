package fr.layraalixis.dimensionseparator.mixin;

import fr.layraalixis.dimensionseparator.DimensionSeparatorConfig;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {
    private static final Logger LOGGER = LogManager.getLogger("DimensionSeparator");

    @Inject(
            method = "tryGenerateStructure",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onTryGenerateStructure(
            StructureSet.StructureSelectionEntry entry,
            StructureManager structureManager,
            RegistryAccess registryAccess,
            RandomState randomState,
            StructureTemplateManager structureTemplateManager,
            long seed,
            ChunkAccess chunkAccess,
            ChunkPos chunkPos,
            SectionPos sectionPos,
            CallbackInfoReturnable<Boolean> cir) {

        var structure = entry.structure().value();
        var id = registryAccess.registryOrThrow(Registries.STRUCTURE).getKey(structure);
        if (id == null) return;

        var level = ((StructureManagerAccessor) structureManager).getLevel();
        if (!(level instanceof WorldGenLevel worldGenLevel)) return;

        var dim = worldGenLevel.getLevel().dimension();

        LOGGER.info("tryGenerateStructure: dim={} id={}", dim.location(), id);

        if (DimensionSeparatorConfig.shouldBlock(dim, id.getNamespace(), id.toString(), "features")) {
            LOGGER.info("Structure bloquée : dim={} id={}", dim.location(), id);
            cir.setReturnValue(false);
        }
    }
}
