package com.wintercogs.emcrs.client;

import com.wintercogs.emcrs.EMCRS;
import com.wintercogs.emcrs.client.bd.BdClientTicker;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/**
 * Optional Beyond Dimensions client hooks. Refined Storage-specific client
 * events live in {@link RsClientEvents} and are registered only when RS exists.
 */
@Mod.EventBusSubscriber(modid = EMCRS.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (ModList.get().isLoaded("beyonddimensions")) {
            BdClientTicker.renderEmc(event);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (ModList.get().isLoaded("beyonddimensions")) {
            BdClientTicker.tick();
        }
    }
}
