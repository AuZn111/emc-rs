package com.wintercogs.emcrs.client.bd;

import com.wintercogs.beyonddimensions.client.gui.DimensionsNetGUI;
import com.wintercogs.beyonddimensions.common.menu.DimensionsNetMenu;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.capabilities.PECapabilities;
import moze_intel.projecte.utils.TransmutationEMCFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ScreenEvent;

/**
 * Refreshes the BD terminal's virtual EMC counts periodically and draws the
 * EMC balance on BD network screens.
 */
public final class BdClientTicker {
    private static int ticks;

    private BdClientTicker() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        if (minecraft.player.containerMenu instanceof DimensionsNetMenu menu && menu.clientNetStorage != null) {
            if (++ticks >= 20) {
                ticks = 0;
                menu.markForceAllUpdateClientView();
                menu.updateViewerStorage(false);
            }
        } else {
            ticks = 0;
        }
    }

    public static void renderEmc(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof DimensionsNetGUI<?> gui)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        IKnowledgeProvider provider = player
                .getCapability(PECapabilities.KNOWLEDGE_CAPABILITY)
                .resolve()
                .orElse(null);
        if (provider == null) {
            return;
        }
        String text = Component.translatable(
                "gui.emc_rs.emc", TransmutationEMCFormatter.formatEMC(provider.getEmc())).getString();
        int width = minecraft.font.width(text);
        int x = gui.getGuiLeft() + gui.getXSize() - width - 4;
        int y = gui.getGuiTop() + 6;
        event.getGuiGraphics().drawString(minecraft.font, text, x, y, 0xFFD700, false);
    }
}
