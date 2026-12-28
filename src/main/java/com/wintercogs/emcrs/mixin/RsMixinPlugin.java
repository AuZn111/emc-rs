package com.wintercogs.emcrs.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Applies the Refined Storage mixins only when Refined Storage is installed,
 * allowing the mod to run with only Beyond Dimensions.
 */
public final class RsMixinPlugin implements IMixinConfigPlugin {
    private static boolean rsLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        try {
            Class.forName("com.refinedmods.refinedstorage.RS", false,
                    RsMixinPlugin.class.getClassLoader());
            rsLoaded = true;
        } catch (Throwable ignored) {
            rsLoaded = false;
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return rsLoaded;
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
