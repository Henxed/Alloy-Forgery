package io.wispforest.alloyforgery.utils.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.JsonOps;
import io.wispforest.alloyforgery.utils.GeneralPlatformUtils;
import io.wispforest.endec.Endec;
import io.wispforest.endec.SerializationContext;
import io.wispforest.owo.serialization.CodecUtils;
import io.wispforest.owo.serialization.RegistriesAttribute;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.resource.JsonDataLoader;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.profiler.Profiler;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.*;


// TODO: 1.21.4 ADJUSTMENTS SHOULD BE MADE TO USE LESS DIRECT CODE ANYWAYS
public abstract class EndecDataLoader<T> extends JsonDataLoader {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().setLenient().create();

    protected final String type;

    protected final Identifier id;
    protected final Endec<T> endec;

    protected final Set<Identifier> dependencies;

    protected final SerializationContext context;

    protected final boolean requiresRegistries;

    private EndecDataLoader(Identifier id, String type, Endec<T> endec, SerializationContext context, boolean requiresRegistries, Set<Identifier> value) {
        super(GSON, type);

        this.id = id;
        this.type = type;
        this.endec = endec;
        this.context = context;
        this.requiresRegistries = requiresRegistries;
        this.dependencies = Collections.unmodifiableSet(value);

        setupCodec();
    }

    public static <T> EndecDataLoader.Builder<T> builder(String type, Endec<T> endec) {
        return new Builder<>(type, endec);
    }

    public static class Builder<T> {
        protected final String type;
        protected final Endec<T> endec;

        //--

        protected final Set<Identifier> dependencies = new HashSet<>();

        protected SerializationContext context = SerializationContext.empty();

        protected boolean requiresRegistries = false;

        Builder(String type, Endec<T> endec) {
            this.type = type;
            this.endec = endec;
        }

        public Builder<T> addDependencies(Identifier ...dependencies) {
            return addDependencies(List.of(dependencies));
        }

        public Builder<T> addDependencies(Collection<Identifier> dependencies) {
            this.dependencies.addAll(dependencies);

            return this;
        }

        public Builder<T> requiresRegistries(boolean value) {
            this.requiresRegistries = value;

            return this;
        }

        public Builder<T> setContext(SerializationContext context) {
            this.context = context;

            return this;
        }

        public EndecDataLoader<T> create(Identifier id, ResourceType packType, LoadedDataHandler<T> handler) {
            var loader = new EndecDataLoader<T>(id, this.type, this.endec, this.context, this.requiresRegistries, this.dependencies) {
                @Override
                protected void applyDecoded(Map<Identifier, T> prepared, ResourceManager manager, Profiler profiler) {
                    handler.handleData(prepared, manager, profiler);
                }
            };

            GeneralPlatformUtils.INSTANCE.registerLoader(id, packType, loader, this.requiresRegistries);

            return loader;
        }
    }

    public Identifier getLoaderId() {
        return id;
    }

    public Set<Identifier> getDependencyIds() {
        return dependencies;
    }

    public boolean requiresRegistries() {
        return this.requiresRegistries;
    }

    protected void setupCodec() {
        // JsonDataLoader in 1.21.1 is Gson-backed, so decoding happens in apply().
    }

    @Nullable
    private RegistryWrapper.WrapperLookup registries = null;

    @Nullable
    @ApiStatus.Internal
    public EndecDataLoader<T> setRegistries(RegistryWrapper.WrapperLookup registries) {
        this.registries = registries;

        return this;
    }

    private SerializationContext getContext() {
        if (requiresRegistries) {
            Objects.requireNonNull(registries, "Can not build the needed context for the ManagedEndecDataLoader: " + this.getLoaderId());

            return this.context.withAttributes(RegistriesAttribute.fromCachedInfoGetter(new RegistryOps.CachedRegistryInfoGetter(registries)));
        }

        return this.context;
    }

    @Override
    protected void apply(Map<Identifier, JsonElement> prepared, ResourceManager manager, Profiler profiler) {
        if (requiresRegistries && registries == null) {
            throw new IllegalStateException("Unable to apply files as the given Registry access has not been setup on the server! [Id: " + this.getLoaderId() + "]");
        }

        var codec = CodecUtils.toCodec(endec, this.getContext());
        var ops = requiresRegistries ? RegistryOps.of(JsonOps.INSTANCE, registries) : JsonOps.INSTANCE;
        var decoded = new LinkedHashMap<Identifier, T>();

        prepared.forEach((identifier, jsonElement) -> {
            var result = codec.parse(ops, jsonElement);
            decoded.put(identifier, result.getOrThrow(message -> new JsonSyntaxException("Failed to decode " + identifier + ": " + message)));
        });

        this.applyDecoded(decoded, manager, profiler);
        this.registries = null;
    }

    protected abstract void applyDecoded(Map<Identifier, T> prepared, ResourceManager manager, Profiler profiler);

    public interface LoadedDataHandler<T> {
        void handleData(Map<Identifier, T> data, ResourceManager manager, Profiler profiler);
    }
}
