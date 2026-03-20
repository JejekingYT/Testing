package net.jejeking.testmod.worldgen.tree;

import net.jejeking.testmod.FirstMod;
import net.jejeking.testmod.worldgen.ModConfiguredFeatures;
import net.minecraft.world.level.block.grower.TreeGrower;

import java.util.Optional;


public class ModTreeGrowers {
    public static final TreeGrower WALNUT = new TreeGrower(FirstMod.MOD_ID + ":walnut",
            Optional.empty(), Optional.of(ModConfiguredFeatures.WALNUT_KEY), Optional.empty());

}
