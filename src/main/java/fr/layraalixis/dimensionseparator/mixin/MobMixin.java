package fr.layraalixis.dimensionseparator.mixin;

import fr.layraalixis.dimensionseparator.DimensionSeparatorConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.units.qual.A;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public class MobMixin {

    private static final Logger LOGGER = LogManager.getLogger("DimensionSeparator");

    @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
    private void blockEntityAdd(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        var level = (ServerLevel)(Object)this;
        var dim = level.dimension();
        var id = EntityType.getKey(entity.getType());

        if (id == null) return;

        if (DimensionSeparatorConfig.shouldBlock(dim, id.getNamespace(), id.toString(), "mobs")) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
        method = "addFreshEntity", 
        at = @At("HEAD"), 
        cancellable = true
    )
    private void blockEntity(Entity entity, CallbackInfoReturnable<Boolean> cir) {

        var level = (ServerLevel)(Object)this;
        var dim = level.dimension();

        var id = EntityType.getKey(entity.getType());

        if (id == null) return;

        if (DimensionSeparatorConfig.shouldBlock(dim, id.getNamespace(), id.toString(), "mobs")) {
            cir.setReturnValue(false);
        }
    }
}