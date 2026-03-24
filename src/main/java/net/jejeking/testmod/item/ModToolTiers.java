package net.jejeking.testmod.item;

import net.jejeking.testmod.util.ModTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

public class ModToolTiers {
    public static final Tier ALEXANDRITE = new ForgeTier(2200, 9, 4.5f, 23,
            ModTags.Blocks.NEEDS_ALEXANDRITE_TOOL, () -> Ingredient.of(ModItems.ALEXANDRITE.get()),
            ModTags.Blocks.INCORRECT_FOR_ALEXANDRITE_TOOL);

    public static final Tier AURORA = new ForgeTier(2500, 10, 5.0f, 26,
            ModTags.Blocks.NEEDS_AURORA_TOOL, () -> Ingredient.of(ModItems.AURORA_SHARD.get()),
            ModTags.Blocks.INCORRECT_FOR_AURORA_TOOL);
}
