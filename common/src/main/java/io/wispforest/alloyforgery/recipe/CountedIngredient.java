package io.wispforest.alloyforgery.recipe;


import io.wispforest.alloyforgery.utils.EndecUtils;
import io.wispforest.endec.Deserializer;
import io.wispforest.endec.Endec;
import io.wispforest.endec.SerializationContext;
import io.wispforest.endec.Serializer;
import io.wispforest.endec.StructEndec;
import io.wispforest.endec.impl.StructField;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public record CountedIngredient(Ingredient ingredient, int count) {
    private static final StructField<CountedIngredient, Ingredient> LEGACY_INGREDIENT =
        EndecUtils.optionalFieldOf("ingredient", EndecUtils.INGREDIENT, CountedIngredient::ingredient, () -> null);
    private static final StructField<CountedIngredient, String> LEGACY_INGREDIENT_STRING =
        EndecUtils.optionalFieldOf("ingredient", Endec.STRING, countedIngredient -> null, () -> null);

    private static final StructField<CountedIngredient, Integer> COUNT =
        Endec.INT.optionalFieldOf("count", CountedIngredient::count, 1);

    public static final StructEndec<CountedIngredient> ENDEC = new StructEndec<>() {
        @Override
        public void encodeStruct(SerializationContext ctx, Serializer<?> serializer, Serializer.Struct struct, CountedIngredient value) {
            LEGACY_INGREDIENT.encodeField(ctx, serializer, struct, value);
            COUNT.encodeField(ctx, serializer, struct, value);
        }

        @Override
        public CountedIngredient decodeStruct(SerializationContext ctx, Deserializer<?> deserializer, Deserializer.Struct struct) {
            Ingredient ingredient = null;

            try {
                ingredient = LEGACY_INGREDIENT.decodeField(ctx, deserializer, struct);
            } catch (Throwable ignored) {
            }

            if (ingredient == null) {
                ingredient = parseLegacyIngredientString(LEGACY_INGREDIENT_STRING.decodeField(ctx, deserializer, struct));
            }

            if (ingredient == null) {
                ingredient = EndecUtils.STRUCT_INGREDIENT.decodeStruct(ctx, deserializer, struct);
            }

            return new CountedIngredient(ingredient, COUNT.decodeField(ctx, deserializer, struct));
        }
    };

    private static @Nullable Ingredient parseLegacyIngredientString(@Nullable String raw) {
        if (raw == null || raw.isBlank()) return null;

        if (raw.startsWith("#")) {
            var tagId = Identifier.of(raw.substring(1));
            return Ingredient.fromTag(TagKey.of(RegistryKeys.ITEM, tagId));
        }

        var itemId = Identifier.of(raw);
        return Ingredient.ofItems(Registries.ITEM.get(itemId));
    }
}
