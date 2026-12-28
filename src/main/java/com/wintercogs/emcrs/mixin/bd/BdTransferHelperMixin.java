package com.wintercogs.emcrs.mixin.bd;

import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.beyonddimensions.integration.module.jei.transfer.TransferHelper;
import com.wintercogs.emcrs.client.bd.BdClientEmcVirtual;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * JEI recipe transfer reads BD's raw client storage snapshot, which does not
 * include the virtual EMC purchase entries. Append them so JEI's "can craft"
 * check sees the same quantities as the BD terminal.
 */
@Mixin(TransferHelper.class)
public abstract class BdTransferHelperMixin {
    @ModifyVariable(
            method = "transferRecipe",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 1
    )
    private static List<KeyAmount> emcrs$appendVirtualStorage(List<KeyAmount> storage) {
        Map<IStackKey<?>, Long> virtual = BdClientEmcVirtual.getVirtualCounts();
        if (virtual.isEmpty()) {
            return storage;
        }
        List<KeyAmount> merged = new ArrayList<>(storage);
        for (Map.Entry<IStackKey<?>, Long> entry : virtual.entrySet()) {
            if (entry.getKey() instanceof ItemStackKey
                    && entry.getValue() != null && entry.getValue() > 0L) {
                merged.add(new KeyAmount(entry.getKey(), entry.getValue()));
            }
        }
        return merged;
    }
}
