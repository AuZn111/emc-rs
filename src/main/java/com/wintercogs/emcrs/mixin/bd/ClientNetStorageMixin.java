package com.wintercogs.emcrs.mixin.bd;

import com.wintercogs.beyonddimensions.api.storage.handler.impl.AbstractUnorderedStackHandler;
import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.common.menu.widget.ClientNetStorage;
import com.wintercogs.emcrs.client.bd.BdClientEmcVirtual;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Adds the virtual EMC purchase entries to the client-side BD terminal view.
 * Real BD stock stays first; the displayed amount is real + EMC-affordable.
 */
@Mixin(ClientNetStorage.class)
public abstract class ClientNetStorageMixin {
    private static final Map<ClientNetStorage, Set<IStackKey<?>>> EMC_VIRTUAL_KEYS = new WeakHashMap<>();

    @Shadow
    @Final
    private AbstractUnorderedStackHandler sourceStorage;

    @Shadow
    private boolean matchFilter(IStackKey<?> key) {
        throw new AssertionError();
    }

    @Inject(method = "resolvePendingOrAllUpdate", at = @At("TAIL"))
    private void emcrs$refreshVirtualItems(boolean onlyAmountUpdate, CallbackInfo ci) {
        ClientNetStorage self = (ClientNetStorage) (Object) this;
        Map<IStackKey<?>, Long> virtual = BdClientEmcVirtual.getVirtualCounts();
        Set<IStackKey<?>> old = EMC_VIRTUAL_KEYS.remove(self);

        Map<IStackKey<?>, Long> applied = new HashMap<>();
        for (Map.Entry<IStackKey<?>, Long> entry : virtual.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0L && this.matchFilter(entry.getKey())) {
                applied.put(entry.getKey(), entry.getValue());
            }
        }

        Set<IStackKey<?>> touched = new HashSet<>();
        if (old != null) {
            touched.addAll(old);
        }
        touched.addAll(applied.keySet());

        for (IStackKey<?> key : touched) {
            long real = this.sourceStorage.getStackByKey(key).amount();
            long extra = applied.getOrDefault(key, 0L);
            long target = real + extra;
            if (target <= 0L) {
                self.setAmountByKey(key, 0L);
            } else {
                self.setAmountByKey(key, target);
            }
        }
        EMC_VIRTUAL_KEYS.put(self, applied.keySet());
    }
}
