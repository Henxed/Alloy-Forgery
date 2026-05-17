package io.wispforest.alloyforgery.neoforge;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.wispforest.alloyforgery.AlloyForgery;
import io.wispforest.alloyforgery.forges.ForgeDefinition;
import net.minecraft.util.Identifier;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

final class ForgeDefinitionBootstrap {

    private static final Logger LOGGER = AlloyForgery.LOGGER;
    private static final String NEOFORGE_MOD_ID = "alloy_forgery";

    private ForgeDefinitionBootstrap() {}

    static void load() {
        var modFile = ModList.get().getModFileById(NEOFORGE_MOD_ID);
        if (modFile == null) {
            modFile = ModList.get().getModFileById(AlloyForgery.MOD_ID);
        }
        if (modFile == null) {
            LOGGER.error("Unable to locate mod file for '{}' or '{}', using built-in forge definitions fallback", NEOFORGE_MOD_ID, AlloyForgery.MOD_ID);
            registerBuiltinFallback();
            return;
        }

        var filePath = modFile.getFile().getFilePath();
        if (Files.isDirectory(filePath)) {
            var loaded = loadFromRoot(filePath);
            LOGGER.info("Loaded {} forge controller definitions from exploded mod directory", loaded);
            if (loaded == 0) registerBuiltinFallback();
            return;
        }

        try (FileSystem ignored = FileSystems.newFileSystem(filePath)) {
            var loaded = loadFromRoot(ignored.getPath("/"));
            LOGGER.info("Loaded {} forge controller definitions from mod jar", loaded);
            if (loaded == 0) registerBuiltinFallback();
        } catch (IOException e) {
            LOGGER.error("Unable to open mod file [{}] for forge definition loading", filePath, e);
            registerBuiltinFallback();
        }
    }

    private static void registerBuiltinFallback() {
        LOGGER.warn("Falling back to built-in forge controller definitions");
        register("bricks_forge", "minecraft:bricks", List.of("minecraft:stone_bricks"));
        register("deepslate_bricks_forge", "minecraft:deepslate_bricks", List.of("minecraft:chiseled_deepslate"));
        register("end_stone_bricks_forge", "minecraft:end_stone_bricks", List.of("minecraft:end_stone"));
        register("polished_blackstone_forge", "minecraft:polished_blackstone", List.of("minecraft:polished_blackstone_bricks", "minecraft:chiseled_polished_blackstone"));
        register("prismarine_bricks_forge", "minecraft:prismarine_bricks", List.of("minecraft:prismarine"));
        register("stone_bricks_forge", "minecraft:stone_bricks", List.of("minecraft:chiseled_stone_bricks"));
    }

    private static void register(String idPath, String material, List<String> additional) {
        var additionalIds = additional.stream().map(Identifier::of).toList();
        ForgeDefinition.loadAndEnqueueRaw(
            AlloyForgery.id(idPath),
            Identifier.of(material),
            additionalIds,
            false
        );
    }

    private static int loadFromRoot(Path root) {
        return loadRawDefinitions(root, "alloy_forge/controller")
            + loadLegacyDefinitions(root, "alloy_forges");
    }

    private static int loadRawDefinitions(Path root, String subdirectory) {
        var dataRoot = root.resolve("data");
        if (!Files.exists(dataRoot)) return 0;
        final int[] loaded = {0};

        try (Stream<Path> namespaces = Files.list(dataRoot)) {
            namespaces.filter(Files::isDirectory).forEach(namespacePath -> {
                var namespace = namespacePath.getFileName().toString();
                var sourcePath = namespacePath.resolve(subdirectory);

                if (!Files.exists(sourcePath)) return;

                try (Stream<Path> files = Files.walk(sourcePath)) {
                    files.filter(path -> path.toString().endsWith(".json")).forEach(path -> {
                        try {
                            var relative = sourcePath.relativize(path).toString().replace('\\', '/');
                            var idPath = relative.substring(0, relative.length() - ".json".length());
                            var id = Identifier.of(namespace, idPath);
                            var object = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();

                            var material = Identifier.of(object.get("material").getAsString());
                            var additional = new ArrayList<Identifier>();
                            if (object.has("additional_materials")) {
                                object.getAsJsonArray("additional_materials").forEach(element -> additional.add(Identifier.of(element.getAsString())));
                            }
                            var isBlockEntity = object.has("is_block_entity") && object.get("is_block_entity").getAsBoolean();

                            ForgeDefinition.loadAndEnqueueRaw(id, material, additional, isBlockEntity);
                            loaded[0]++;
                        } catch (Throwable t) {
                            LOGGER.error("Failed loading forge definition from [{}]", path, t);
                        }
                    });
                } catch (IOException e) {
                    LOGGER.error("Failed scanning forge definition directory [{}]", sourcePath, e);
                }
            });
        } catch (IOException e) {
            LOGGER.error("Failed scanning namespace directories under [{}]", dataRoot, e);
        }
        return loaded[0];
    }

    private static int loadLegacyDefinitions(Path root, String subdirectory) {
        var dataRoot = root.resolve("data");
        if (!Files.exists(dataRoot)) return 0;
        final int[] loaded = {0};

        try (Stream<Path> namespaces = Files.list(dataRoot)) {
            namespaces.filter(Files::isDirectory).forEach(namespacePath -> {
                var namespace = namespacePath.getFileName().toString();
                var sourcePath = namespacePath.resolve(subdirectory);

                if (!Files.exists(sourcePath)) return;

                try (Stream<Path> files = Files.walk(sourcePath)) {
                    files.filter(path -> path.toString().endsWith(".json")).forEach(path -> {
                        try {
                            var relative = sourcePath.relativize(path).toString().replace('\\', '/');
                            var idPath = relative.substring(0, relative.length() - ".json".length());
                            var id = Identifier.of(namespace, idPath);
                            JsonObject object = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();

                            ForgeDefinition.loadAndEnqueue(id, object);
                            loaded[0]++;
                        } catch (Throwable t) {
                            LOGGER.error("Failed loading legacy forge definition from [{}]", path, t);
                        }
                    });
                } catch (IOException e) {
                    LOGGER.error("Failed scanning legacy forge definition directory [{}]", sourcePath, e);
                }
            });
        } catch (IOException e) {
            LOGGER.error("Failed scanning namespace directories under [{}]", dataRoot, e);
        }
        return loaded[0];
    }
}
