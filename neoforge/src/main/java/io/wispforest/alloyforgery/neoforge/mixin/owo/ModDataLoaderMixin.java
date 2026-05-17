package io.wispforest.alloyforgery.neoforge.mixin.owo;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.wispforest.owo.moddata.ModDataConsumer;
import io.wispforest.owo.moddata.ModDataLoader;
import net.minecraft.util.Identifier;
import net.neoforged.fml.loading.moddiscovery.ModInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(ModDataLoader.class)
public class ModDataLoaderMixin {
    @Shadow
    private static void tryLoadFilesFrom(Map<Identifier, JsonObject> foundFiles, String namespace, Path path) {
        throw new AssertionError();
    }

    @WrapMethod(method = "lambda$load$0")
    private static void adjustOutput(ModDataConsumer consumer, Map<Identifier, JsonObject> foundFiles, ModInfo container, Operation<Void> original) {
        var modids = new ArrayList<>(container.<List<String>>getConfigElement("provides").orElse(List.of()));

        modids.add(container.getModId());
        modids.add(container.getNamespace());

        for (var currentModid : modids) {
            var dataPath = container.getOwningFile()
                .getFile()
                .getFilePath()
                .resolve(String.format("data/%s/%s", currentModid, consumer.getDataSubdirectory()));

            tryLoadFilesFrom(foundFiles, currentModid, dataPath);
        }
    }
}
