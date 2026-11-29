package com.cubedrip;

import com.cubedrip.net.CosmeticNetworking;
import com.cubedrip.net.ServerHandler;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CubeDrip implements ModInitializer {
    public static final String MOD_ID = "cubedrip";
    public static final Logger LOG = LoggerFactory.getLogger("CubeDrip");

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        CosmeticNetworking.registerPayloads();
        ServerHandler.init();
        LOG.info("CubeDrip Cosmetics betöltve: {} kozmetikum", Cosmetics.all().size());
    }
}
