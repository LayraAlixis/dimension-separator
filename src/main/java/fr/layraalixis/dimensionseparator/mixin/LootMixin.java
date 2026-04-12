package fr.layraalixis.dimensionseparator.mixin;

import fr.layraalixis.dimensionseparator.DimensionSeparatorConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Consumer;

@Mixin(LootTable.class)
public class LootMixin {
    @Inject(method = "getRandomItems",
            at = @At("HEAD"),
            cancellable = true)
    private void blockLoot(LootParams params, long seed, Consumer<ItemStack> output, CallbackInfo ci) {
        var entity = params.getOptionalParameter(LootContextParams.THIS_ENTITY);
        var level = entity != null ? entity.level() : params.getLevel();
        var dim = level.dimension();
        var id = ((LootTable)(Object)this).getLootTableId();

        if (id != null && DimensionSeparatorConfig.shouldBlock(dim, id.getNamespace(), id.toString(), "loot")) {
            ci.cancel();
        }
    }
}