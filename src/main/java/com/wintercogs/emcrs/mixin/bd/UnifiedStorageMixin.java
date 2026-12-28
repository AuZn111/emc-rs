package com.wintercogs.emcrs.mixin.bd;

import com.wintercogs.beyonddimensions.api.dimensionnet.UnifiedStorage;
import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.impl.EmptyStackKey;
import com.wintercogs.emcrs.integration.bd.BdEmcIntegration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes Beyond Dimensions' network storage understand EMC:
 * insert auto-sells eligible items, extract falls back to EMC after real stock.
 */
@Mixin(UnifiedStorage.class)
public abstract class UnifiedStorageMixin {
    @Inject(
            method = "insert(Lcom/wintercogs/beyonddimensions/api/storage/key/IStackKey;JZ)Lcom/wintercogs/beyonddimensions/api/storage/key/KeyAmount;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void emcrs$autoSell(IStackKey<?> key, long amount, boolean simulate,
                                CallbackInfoReturnable<KeyAmount> cir) {
        UnifiedStorage self = (UnifiedStorage) (Object) this;
        if (BdEmcIntegration.tryAutoSell(self, key, amount, simulate)) {
            cir.setReturnValue(new KeyAmount(EmptyStackKey.INSTANCE, 0L));
        }
    }

    @Inject(
            method = "extract(Lcom/wintercogs/beyonddimensions/api/storage/key/IStackKey;JZZ)Lcom/wintercogs/beyonddimensions/api/storage/key/KeyAmount;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void emcrs$emcExtract(IStackKey<?> key, long amount, boolean simulate, boolean fuzzy,
                                  CallbackInfoReturnable<KeyAmount> cir) {
        KeyAmount real = cir.getReturnValue();
        long realAmount = real == null ? 0L : Math.max(0L, real.amount());
        if (real != null && realAmount > 0L && real.key() != null
                && !real.key().isSameTypeSameComponents(key)) {
            return;
        }
        UnifiedStorage self = (UnifiedStorage) (Object) this;
        long extra = BdEmcIntegration.tryEmcExtract(self, key, amount, realAmount, simulate);
        if (extra > 0L) {
            cir.setReturnValue(new KeyAmount(key, realAmount + extra));
        }
    }
}
