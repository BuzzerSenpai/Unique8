package com.buzzin.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class MirrorOfRuinItem extends Item {

    public MirrorOfRuinItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}