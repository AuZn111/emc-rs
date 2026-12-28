package com.wintercogs.emcrs;

import com.wintercogs.emcrs.config.EmcConfig;
import com.wintercogs.emcrs.client.RsClientEvents;
import com.wintercogs.emcrs.integration.bd.BdEmcIntegration;
import com.wintercogs.emcrs.logic.TransmutationGate;
import com.wintercogs.emcrs.network.EmcNetworkHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(EMCRS.MODID)
public class EMCRS {
    public static final String MODID = "emc_rs";

    public EMCRS() {
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON, EmcConfig.SPEC, "emc_rs-common.toml");

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.addListener(TransmutationGate::onBlockPlaced);
        MinecraftForge.EVENT_BUS.addListener(EMCRS::onPlayerLogin);
        MinecraftForge.EVENT_BUS.addListener(EMCRS::onPlayerTick);
        if (ModList.get().isLoaded("refinedstorage")) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> RsClientEvents.register());
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(EmcNetworkHandler::register);
    }

    private static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TransmutationGate.syncToClient(player);
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        if (!ModList.get().isLoaded("beyonddimensions")) {
            return;
        }
        BdEmcIntegration.tickPlayer(player);
    }
}
