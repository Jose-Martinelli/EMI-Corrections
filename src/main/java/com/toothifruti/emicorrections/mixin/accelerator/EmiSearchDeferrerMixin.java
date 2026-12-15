package com.toothifruti.emicorrections.mixin.accelerator;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import net.minecraft.client.Minecraft;
import org.chatterjay.emi_accelerator.util.EmiSearchDeferrer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * O emi_accelerator agenda {@code EmiSearch.bake()} no background executor.
 * Bake chama tooltips de itens; com C2ME isso vira
 * {@code ConcurrentModificationException: ThreadLocalRandom accessed from a different thread}.
 * Redirecionamos o bake para a client thread ({@link Minecraft#execute}).
 */
@Mixin(value = EmiSearchDeferrer.class, remap = false)
public abstract class EmiSearchDeferrerMixin {

    @Redirect(
            method = "doDefer",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/concurrent/CompletableFuture;runAsync(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"))
    private static CompletableFuture<Void> emicorrections$runBakeOnClientThread(
            Runnable task,
            Executor ignored) {
        return CompletableFuture.runAsync(task, Minecraft.getInstance());
    }
}
