package fr.layraalixis.dimensionseparator;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "dimensionseparator")
public class DimensionSeparatorCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(
                Commands.literal("dimensionseparator")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("reload")
                                .executes(ctx -> {
                                    DimensionSeparatorConfig.load();
                                    ctx.getSource().sendSuccess(
                                            () -> Component.translatable("commands.dimensionseparator.reload.success"),
                                            true
                                    );
                                    return 1;
                                })
                        )
        );
    }
}
