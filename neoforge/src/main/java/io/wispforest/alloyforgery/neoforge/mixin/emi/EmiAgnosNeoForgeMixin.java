package io.wispforest.alloyforgery.neoforge.mixin.emi;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Pseudo
@Mixin(targets = "dev.emi.emi.platform.neoforge.EmiAgnosNeoForge", remap = false)
public class EmiAgnosNeoForgeMixin {

    @Inject(method = "getModNameAgnos", at = @At("HEAD"), cancellable = true, remap = false)
    private void alloyForgery$resolveDashedNamespace(String namespace, CallbackInfoReturnable<String> cir) {
        if (!namespace.contains("-")) return;

        Optional<? extends ModContainer> container = ModList.get().getModContainerById(namespace.replace('-', '_'));
        container.ifPresent(value -> cir.setReturnValue(value.getModInfo().getDisplayName()));
    }
}

