package com.dungeonmod.dungeonmod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DungeonMod implements ModInitializer {
    public static final String MOD_ID = "dungeonmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("DungeonMod initialized - dungeons are brewing...");
    }
}
