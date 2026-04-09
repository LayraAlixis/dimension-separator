package fr.layraalixis.dimensionseparator;

import  net.minecraftforge.fml.common.Mod;

@Mod("dimensionseparator")
public class DimensionSeparatorMod {
    public DimensionSeparatorMod(){
        DimensionSeparatorConfig.load();
        new DimensionSeparatorCommands();
    }
}
