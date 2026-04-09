package fr.layraalixis.dimensionseparator.mixin;

import fr.layraalixis.dimensionseparator.DimensionSeparatorConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SummonCommand.class)
public class SummonCommandMixin {

    @Inject(
            method = "createEntity",
            at = @At("RETURN")
    )
    private static void onCreateEntity(
            CommandSourceStack source,
            Holder.Reference<EntityType<?>> type,
            Vec3 pos,
            CompoundTag tag,
            boolean randomizeProperties,
            CallbackInfoReturnable<Entity> cir) {

        Entity entity = cir.getReturnValue();
        if (entity == null) return;

        var level = source.getLevel();
        var dim = level.dimension();
        var id = EntityType.getKey(entity.getType());
        if (id == null) return;

        int bypassLevel = DimensionSeparatorConfig.getBypassLevel(dim);
        if (bypassLevel < 0) return; // pas de bypass configuré

        if (source.hasPermission(bypassLevel)) {
            entity.getPersistentData().putBoolean("DimSepBypass", true);
        }
    }
}