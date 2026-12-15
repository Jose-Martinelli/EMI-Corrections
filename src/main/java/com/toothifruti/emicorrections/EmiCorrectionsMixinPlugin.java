package com.toothifruti.emicorrections;

import java.util.List;
import java.util.Set;

import com.toothifruti.emicorrections.config.ModConfig;

import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

/**
 * Só aplica um mixin se a classe-alvo existir e a opção correspondente estiver
 * ligada em {@code config/emicorrections/emicorrections.txt}.
 */
public class EmiCorrectionsMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("EMI Corrections");

    @Override
    public void onLoad(String mixinPackage) {
        ModConfig.init();
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!isOptionEnabled(mixinClassName)) {
            LOGGER.info("Opção desligada na config; pulando {}", mixinClassName);
            return false;
        }
        try {
            MixinService.getService().getBytecodeProvider().getClassNode(targetClassName);
            return true;
        } catch (Throwable t) {
            LOGGER.info("Classe {} não encontrada (mod alvo ausente); pulando {}", targetClassName, mixinClassName);
            return false;
        }
    }

    private static boolean isOptionEnabled(String mixinClassName) {
        if (mixinClassName.endsWith("JemiUtilMixin")) {
            return ModConfig.isJemiNullGuardEnabled();
        }
        if (mixinClassName.contains(".accelerator.")) {
            return ModConfig.isAcceleratorClientThreadBakeEnabled();
        }
        if (mixinClassName.contains(".jemi.")) {
            return ModConfig.isJemiApiEnabled();
        }
        return true;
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
        LOGGER.info("Correção aplicada em {}", targetClassName);
    }
}
