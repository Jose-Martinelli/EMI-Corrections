package com.toothifruti.emicorrections.mixin.jemi;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.jemi.JemiUtil;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Corrige o erro do log (ex.: TConstruct Entity Melting / Severing via JEMI):
 * <pre>
 * Exception thrown adding adding JEI recipe
 * java.lang.NullPointerException: Cannot invoke "ItemStack.m_41619_()" because "stack" is null
 *   at EmiStack.of → JemiUtil.getStack → JemiIngredientAcceptor.addIngredient
 * </pre>
 * Plugins JEI às vezes passam ingredientes nulos (ex.: ovos vazios mapeados para {@code null}).
 * O EMI chama {@code EmiStack.of} sem checar; devolvemos {@link EmiStack#EMPTY}.
 */
@Mixin(value = JemiUtil.class, remap = false)
public abstract class JemiUtilMixin {

    @Inject(
            method = "getStack(Lmezz/jei/api/ingredients/IIngredientType;Ljava/lang/Object;)Ldev/emi/emi/api/stack/EmiStack;",
            at = @At("HEAD"),
            cancellable = true)
    private static void emicorrections$guardNullTyped(
            IIngredientType<?> type,
            Object ingredient,
            CallbackInfoReturnable<EmiStack> cir) {
        if (type == null || ingredient == null) {
            cir.setReturnValue(EmiStack.EMPTY);
        }
    }

    @Inject(
            method = "getStack(Ljava/lang/Object;)Ldev/emi/emi/api/stack/EmiStack;",
            at = @At("HEAD"),
            cancellable = true)
    private static void emicorrections$guardNullObject(
            Object ingredient,
            CallbackInfoReturnable<EmiStack> cir) {
        if (ingredient == null) {
            cir.setReturnValue(EmiStack.EMPTY);
        }
    }

    @Inject(
            method = "getStack(Lmezz/jei/api/ingredients/ITypedIngredient;)Ldev/emi/emi/api/stack/EmiStack;",
            at = @At("HEAD"),
            cancellable = true)
    private static void emicorrections$guardNullITyped(
            ITypedIngredient<?> typed,
            CallbackInfoReturnable<EmiStack> cir) {
        if (typed == null || typed.getIngredient() == null) {
            cir.setReturnValue(EmiStack.EMPTY);
        }
    }
}
