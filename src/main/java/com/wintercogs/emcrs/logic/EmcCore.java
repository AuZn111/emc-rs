package com.wintercogs.emcrs.logic;

import com.wintercogs.emcrs.config.EmcConfig;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.capabilities.PECapabilities;
import moze_intel.projecte.api.event.PlayerAttemptLearnEvent;
import moze_intel.projecte.api.proxy.IEMCProxy;
import moze_intel.projecte.utils.Constants;
import moze_intel.projecte.utils.PlayerHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

/**
 * RS-free ProjectE core shared by the Refined Storage and Beyond Dimensions
 * integrations. This class must not reference any Refined Storage classes so
 * it can load when only Beyond Dimensions is installed.
 */
public final class EmcCore {
    private static final BigInteger MAX_DISPLAYED_COUNT = BigInteger.valueOf(1_000_000_000L);

    private EmcCore() {
    }

    @Nullable
    public static IKnowledgeProvider getProvider(@Nullable ServerPlayer player) {
        if (player == null) {
            return null;
        }
        return player.getCapability(PECapabilities.KNOWLEDGE_CAPABILITY).resolve().orElse(null);
    }

    @NotNull
    public static Map<ItemInfo, Integer> getBuyCounts(@NotNull IKnowledgeProvider provider) {
        Map<ItemInfo, Integer> result = new HashMap<>();
        BigInteger emc = provider.getEmc();
        if (emc.signum() <= 0) {
            return result;
        }

        EmcBlacklist.Matcher buyBlacklist = EmcBlacklist.buy();
        for (ItemInfo info : provider.getKnowledge()) {
            if (buyBlacklist.matches(info)) {
                continue;
            }
            long value = IEMCProxy.INSTANCE.getValue(info);
            if (value <= 0L) {
                continue;
            }
            BigInteger affordable = emc.divide(BigInteger.valueOf(value));
            if (affordable.signum() <= 0) {
                continue;
            }
            int count = affordable.min(MAX_DISPLAYED_COUNT).intValue();
            if (count > 0) {
                result.put(info, count);
            }
        }
        return result;
    }

    public static void learn(@NotNull IKnowledgeProvider provider, @NotNull ServerPlayer owner, @NotNull ItemInfo info) {
        ItemInfo persistent = IEMCProxy.INSTANCE.getPersistentInfo(info);
        if (!provider.hasKnowledge(persistent)
                && !MinecraftForge.EVENT_BUS.post(new PlayerAttemptLearnEvent(owner, info, persistent))
                && provider.addKnowledge(persistent)) {
            provider.syncKnowledgeChange(owner, persistent, true);
        }
    }

    public static void addEmc(@NotNull IKnowledgeProvider provider, @NotNull ServerPlayer owner, @NotNull BigInteger gain) {
        if (gain.signum() <= 0) {
            return;
        }
        setEmc(provider, owner, provider.getEmc().add(gain));
    }

    public static void setEmc(@NotNull IKnowledgeProvider provider, @NotNull ServerPlayer owner, @NotNull BigInteger emc) {
        BigInteger value = emc.signum() < 0 ? BigInteger.ZERO : emc;
        provider.setEmc(value);
        provider.syncEmc(owner);
        PlayerHelper.updateScore(owner, PlayerHelper.SCOREBOARD_EMC, value);
    }

    @NotNull
    public static String formatEmc(@NotNull BigInteger emc) {
        return Constants.EMC_FORMATTER.format(emc);
    }

    @NotNull
    public static String formatEmc(long emc) {
        return formatEmc(BigInteger.valueOf(emc));
    }
}
