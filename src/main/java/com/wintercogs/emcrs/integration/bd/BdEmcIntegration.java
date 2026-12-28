package com.wintercogs.emcrs.integration.bd;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.dimensionnet.UnifiedStorage;
import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.emcrs.config.EmcConfig;
import com.wintercogs.emcrs.logic.EmcBlacklist;
import com.wintercogs.emcrs.logic.EmcCore;
import com.wintercogs.emcrs.logic.TransmutationGate;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.proxy.IEMCProxy;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Optional Beyond Dimensions network compatibility.
 *
 * <p>BD's {@link UnifiedStorage} is hooked by mixins, but all EMC/ProjectE
 * rules live here and reuse the same logic as the Refined Storage side.</p>
 */
public final class BdEmcIntegration {
    private static final String CATCH_UP_KEY = "emc_rs_bd_catchup_done";

    private BdEmcIntegration() {
    }

    @Nullable
    private static ServerPlayer resolveOwner(@Nullable DimensionsNet net) {
        if (net == null) {
            return null;
        }
        UUID owner = net.getOwner();
        if (owner == null) {
            return null;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        return server.getPlayerList().getPlayer(owner);
    }

    /**
     * @return true if the inserted items should be consumed instead of stored.
     */
    public static boolean tryAutoSell(UnifiedStorage storage, IStackKey<?> key, long amount, boolean simulate) {
        if (!(key instanceof ItemStackKey itemKey) || amount <= 0) {
            return false;
        }
        ServerPlayer owner = resolveOwner(storage.getNet());
        if (owner == null) {
            return false;
        }
        IKnowledgeProvider provider = EmcCore.getProvider(owner);
        if (provider == null) {
            return false;
        }

        ItemStack stack = itemKey.copyStackWithCount(1);
        if (stack.isEmpty()) {
            return false;
        }
        ItemInfo info = ItemInfo.fromStack(stack);

        boolean canUseEmc = TransmutationGate.canUseEmc(owner);
        if (!canUseEmc) {
            if (!EmcConfig.CONVERT_WITHOUT_TABLE.get()) {
                if (!simulate && IEMCProxy.INSTANCE.getValue(info) > 0L) {
                    EmcCore.learn(provider, owner, info);
                }
                return false;
            }
        }

        if (IEMCProxy.INSTANCE.getValue(info) <= 0L) {
            return false;
        }
        if (!EmcConfig.SELL_NBT_ITEMS.get() && stack.hasTag()) {
            return false;
        }
        if (EmcBlacklist.sell().matches(stack)) {
            return false;
        }
        long unitValue = IEMCProxy.INSTANCE.getSellValue(info);
        if (unitValue <= 0L) {
            return false;
        }

        if (!simulate) {
            BigInteger gain = BigInteger.valueOf(unitValue).multiply(BigInteger.valueOf(amount));
            EmcCore.learn(provider, owner, info);
            EmcCore.addEmc(provider, owner, gain);
        }
        return true;
    }

    /**
     * @return the number of additional items supplied by EMC, or 0.
     */
    public static long tryEmcExtract(UnifiedStorage storage, IStackKey<?> key, long requested,
                                     long realExtracted, boolean simulate) {
        if (!(key instanceof ItemStackKey itemKey) || requested <= 0L) {
            return 0L;
        }
        long shortfall = requested - realExtracted;
        if (shortfall <= 0L) {
            return 0L;
        }
        ServerPlayer owner = resolveOwner(storage.getNet());
        if (owner == null) {
            return 0L;
        }
        IKnowledgeProvider provider = EmcCore.getProvider(owner);
        if (provider == null || !TransmutationGate.canUseEmc(owner)) {
            return 0L;
        }

        ItemStack stack = itemKey.copyStackWithCount(1);
        if (stack.isEmpty()) {
            return 0L;
        }
        ItemInfo info = ItemInfo.fromStack(stack);
        if (!provider.hasKnowledge(info) || EmcBlacklist.buy().matches(info)) {
            return 0L;
        }
        long value = IEMCProxy.INSTANCE.getValue(info);
        if (value <= 0L) {
            return 0L;
        }
        BigInteger affordable = provider.getEmc().divide(BigInteger.valueOf(value));
        long take = affordable.min(BigInteger.valueOf(shortfall)).longValueExact();
        if (take <= 0L) {
            return 0L;
        }

        if (!simulate) {
            BigInteger cost = BigInteger.valueOf(value).multiply(BigInteger.valueOf(take));
            EmcCore.setEmc(provider, owner, provider.getEmc().subtract(cost));
        }
        return take;
    }

    /**
     * Converts real BD network stock once after the owner unlocks the EMC shop.
     */
    public static void tickPlayer(ServerPlayer player) {
        if (!TransmutationGate.isCatchUpEnabled() || !TransmutationGate.canUseEmc(player)) {
            return;
        }
        if (player.getPersistentData().getBoolean(CATCH_UP_KEY)) {
            return;
        }
        List<DimensionsNet> nets = DimensionsNet.getAllNetFromPlayer(player);
        if (nets.isEmpty()) {
            return;
        }
        player.getPersistentData().putBoolean(CATCH_UP_KEY, true);

        IKnowledgeProvider provider = EmcCore.getProvider(player);
        if (provider == null) {
            return;
        }

        int sold = 0;
        BigInteger gained = BigInteger.ZERO;
        for (DimensionsNet net : nets) {
            UnifiedStorage storage = net.getUnifiedStorage();
            List<KeyAmount> snapshot = new ArrayList<>(storage.getStorage());
            for (KeyAmount entry : snapshot) {
                if (!(entry.key() instanceof ItemStackKey itemKey) || entry.isEmpty()) {
                    continue;
                }
                ItemStack stack = itemKey.copyStackWithCount(1);
                if (stack.isEmpty() || TransmutationGate.isTransmutationItem(stack)) {
                    continue;
                }
                ItemInfo info = ItemInfo.fromStack(stack);
                if (IEMCProxy.INSTANCE.getValue(info) <= 0L) {
                    continue;
                }
                if (!EmcConfig.SELL_NBT_ITEMS.get() && stack.hasTag()) {
                    continue;
                }
                if (EmcBlacklist.sell().matches(stack)) {
                    continue;
                }
                long unitValue = IEMCProxy.INSTANCE.getSellValue(info);
                if (unitValue <= 0L) {
                    continue;
                }
                KeyAmount extracted = storage.extract(itemKey, entry.amount(), false, false);
                if (extracted.isEmpty()) {
                    continue;
                }
                long count = extracted.amount();
                sold += (int) Math.min(Integer.MAX_VALUE, count);
                gained = gained.add(BigInteger.valueOf(unitValue).multiply(BigInteger.valueOf(count)));
                EmcCore.learn(provider, player, info);
            }
        }

        if (gained.signum() > 0) {
            EmcCore.addEmc(provider, player, gained);
            player.displayClientMessage(Component.translatable(
                    "message.emc_rs.network.catch_up", sold, EmcCore.formatEmc(gained)), false);
        }
    }
}
