// SPDX-License-Identifier: LGPL-3.0-only
// Copyright (C) 2026 MineAgent

package dev.dsh.killaura;

import com.example.httpd.HttpdProvider;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NeoForge client entrypoint: starts the tick hook and mounts {@code /ka} on MGHttpdProvider's
 * shared server (127.0.0.1:3420). There is no key binding; the mod is controlled over HTTP.
 *
 * <p>The tick listener runs on the client thread, so the engine needs no additional locking.</p>
 */
@Mod(value = AuraClient.MOD_ID, dist = Dist.CLIENT)
public final class AuraClient {
    public static final String MOD_ID = "killaura_reimpl";

    private static final Logger LOG = LoggerFactory.getLogger("Kill Aura");

    public AuraClient() {
        AuraEngine engine = new AuraEngine(FMLPaths.CONFIGDIR.get().resolve("killaura.json"));

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> engine.onTick(Minecraft.getInstance()));
        HttpdProvider.register(AuraEndpoint.PREFIX, AuraEndpoint.NAME, AuraEndpoint.ENDPOINTS, new AuraEndpoint(engine));

        LOG.info("Kill Aura (reimpl) loaded - control via http://{}:{}{}",
                HttpdProvider.HOST, HttpdProvider.PORT, AuraEndpoint.PREFIX);
    }
}
