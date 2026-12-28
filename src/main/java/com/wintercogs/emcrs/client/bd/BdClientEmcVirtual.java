package com.wintercogs.emcrs.client.bd;

import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.emcrs.logic.EmcCore;
import com.wintercogs.emcrs.logic.GateClientState;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.capabilities.PECapabilities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Client-side virtual EMC item counts for the BD terminal. Uses the local
 * player's synced ProjectE knowledge and EMC.
 */
public final class BdClientEmcVirtual {
    private BdClientEmcVirtual() {
    }

    public static Map<IStackKey<?>, Long> getVirtualCounts() {
        if (!GateClientState.isUnlocked()) {
            return Collections.emptyMap();
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return Collections.emptyMap();
        }
        IKnowledgeProvider provider = player
                .getCapability(PECapabilities.KNOWLEDGE_CAPABILITY)
                .resolve()
                .orElse(null);
        if (provider == null) {
            return Collections.emptyMap();
        }

        Map<IStackKey<?>, Long> result = new HashMap<>();
        for (Map.Entry<ItemInfo, Integer> entry : EmcCore.getBuyCounts(provider).entrySet()) {
            ItemStack stack = entry.getKey().createStack();
            if (stack.isEmpty() || entry.getValue() == null || entry.getValue() <= 0) {
                continue;
            }
            IStackKey<?> key = new ItemStackKey(stack);
            result.merge(key, entry.getValue().longValue(), Long::sum);
        }
        return result;
    }
}
