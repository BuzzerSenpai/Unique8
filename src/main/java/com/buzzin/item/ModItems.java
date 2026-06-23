package com.buzzin.item;

import com.buzzin.TheAxeOfCreation;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Rarity;
import com.buzzin.item.HeavenlyWingsItem;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.world.entity.EquipmentSlot;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.world.entity.EquipmentSlot;

public class ModItems {
    public static final Item AXE_OF_CREATION = registerItem(
            "axe_of_creation",
                    new AxeOfCreationItem(
                            Tiers.WOOD,
                            6.0F,
                            -3.2F,
                            new Item.Properties()
                    )
    );

    private static Item registerItem(String name, Item item) {
        return Registry.register(
                BuiltInRegistries.ITEM,
                new ResourceLocation(TheAxeOfCreation.MOD_ID, name),
                item
        );
    }

    public static final Item ATLAS_STEP = registerItem(
            "atlas_step",
            new AtlasStepItem(
                    new Item.Properties()
                            .stacksTo(1))
    );

    public static final Item GENESIS_WATER = registerItem(
            "genesis_water",
            new GenesisWaterItem(
                    new Item.Properties()
                            .durability(4))
    );

    public static final Item GENTLEMANS_GUST = registerItem(
            "gentlemans_gust",
            new GentlemansGustItem(
                    new Item.Properties()
                            .stacksTo(1))
    );
    public static final Item MIRROR_OF_RUIN = registerItem(
            "mirror_of_ruin",
            new MirrorOfRuinItem(
                    new Item.Properties()
                            .stacksTo(1)
            )
    );
    public static final Item HEAVENLY_WINGS = registerItem(
            "heavenly_wings",
            new HeavenlyWingsItem(
                    new FabricItemSettings()
                            .equipmentSlot(stack -> EquipmentSlot.CHEST)
                            .stacksTo(1)
            )
    );
    public static final Item HADES_ARMAGEDDON = registerItem(
            "hades_armageddon",
            new HadesArmageddonItem(
                    new FabricItemSettings()
                            .stacksTo(1)
            )
    );
    public static final Item ZEUS_JUICES = registerItem(
            "zeus_juices",
            new ZeusJuicesItem(
                    new FabricItemSettings()
                            .stacksTo(1)
            )
    );

    public static void registerModItems() {
        TheAxeOfCreation.LOGGER.info("Registering Unique 8 Items");

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(AXE_OF_CREATION);
            entries.accept(ATLAS_STEP);
            entries.accept(GENTLEMANS_GUST);
            entries.accept(MIRROR_OF_RUIN);
            entries.accept(HADES_ARMAGEDDON);
            entries.accept(GENESIS_WATER);
            entries.accept(ZEUS_JUICES);
            entries.accept(HEAVENLY_WINGS);
        });
    }
}