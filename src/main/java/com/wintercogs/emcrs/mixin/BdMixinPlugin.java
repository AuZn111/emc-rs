package com.wintercogs.emcrs.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Applies the Beyond Dimensions mixins only when BD is present, so the base
 * mod still works without Beyond Dimensions installed.
 */
public final class BdMixinPlugin implements IMixinConfigPlugin {
    private static boolean bdLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        try {
            Class.forName("com.wintercogs.beyonddimensions.BeyondDimensions", false,
                    BdMixinPlugin.class.getClassLoader());
            bdLoaded = true;
        } catch (Throwable ignored) {
            bdLoaded = false;
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return bdLoaded;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
