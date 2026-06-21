package com.buzzin.tag;

import com.buzzin.TheAxeOfCreation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModBlockTags {
    public static final TagKey<Block> AXE_OF_CREATION_BLACKLIST = TagKey.create(
            Registries.BLOCK,
            new ResourceLocation(TheAxeOfCreation.MOD_ID, "axe_of_creation_blacklist")
    );
}