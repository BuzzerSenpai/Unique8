package com.buzzin;

import net.fabricmc.api.ModInitializer;
import com.buzzin.item.ModItems;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.buzzin.config.Unique8Config;
import com.buzzin.command.Unique8Commands;
import com.buzzin.event.Unique8Events;
import com.buzzin.event.AtlasStepEvents;
import com.buzzin.event.AtlasStepTeleportScheduler;
import com.buzzin.entity.ModEntities;
import com.buzzin.world.GenesisWaterManager;
import com.buzzin.effect.ModEffects;
import com.buzzin.mirror.MirrorOfRuinManager;
import com.buzzin.wings.HeavenlyWingsManager;

public class TheAxeOfCreation implements ModInitializer {
	public static final String MOD_ID = "unique8";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
        Unique8Config.load();
		ModItems.registerModItems();
        Unique8Commands.register();
        Unique8Events.register();
        AtlasStepEvents.register();
        AtlasStepTeleportScheduler.register();
        ModEntities.registerModEntities();
        GenesisWaterManager.register();
        ModEffects.registerModEffects();
        MirrorOfRuinManager.initialize();
        MirrorOfRuinManager.initialize();
        HeavenlyWingsManager.initialize();

		LOGGER.info("Unique 8 loaded!");
	}
}