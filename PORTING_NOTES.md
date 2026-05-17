# Alloy Forgery NeoForge 1.21.1 Port Notes

## Target

- Minecraft: 1.21.1
- NeoForge: 21.1.228
- Java: 21
- Runtime dependency expected in the game: owo-lib NeoForge 0.12.15.5 or compatible 0.12.15.x for 1.21.x

## Incompatibilities Found

- The project version catalog was targeting Minecraft 1.21.10 / NeoForge 21.10.x APIs, not 1.21.1.
- Several Minecraft APIs used by the source were newer than 1.21.1:
  - `ReadView` / `WriteView` block-entity serialization.
  - `ServerRecipeManager` / `PreparedRecipes`.
- `Ingredient.CODEC` and newer recipe display APIs.
- Alloy Forge counted ingredients changed JSON shape between the newer source and the 1.21.1 reference. Newer JSON used an `ingredient` wrapper, while the 1.21.1 data uses flat `item` / `tag` ingredient fields.
  - `IngredientPlacement`.
  - `SlotDisplay` registry.
  - `TooltipDisplayComponent`.
  - Render pipeline based `DrawContext#drawTexture`.
- NeoForge 21.1 does not have the newer `net.neoforged.neoforge.transfer.*` API used by the source.
- NeoForge reload listener event names/signatures differ from later versions.
- `TagGroupLoader.TagDependencies` / `TagLoader.SortingEntry` are not safe to instantiate from mod code at runtime on NeoForge 1.21.1 because the constructor access differs after transformation.
- NeoForge's valid runtime mod id is `alloy_forgery`, while the original mod resources and registry namespace use `alloy-forgery`. oωo's NeoForge `ModDataLoader` only scans the runtime mod id by default, so forge controller definitions under `data/alloy-forgery` were not loaded without the mod-data namespace bridge.
- Datagen code was using newer recipe datagen classes and was not compatible with 1.21.1 as-is.
- REI integration source was tied to newer REI/common recipe display APIs.
- JEI/EMI recipe viewer integrations were not active after the initial compile backport. EMI source was commented out upstream, REI was excluded due incompatible APIs, and no JEI plugin existed.

## Fixes Applied

- Updated Gradle/version catalog to Minecraft 1.21.1 and NeoForge 21.1.228.
- Restricted the Gradle project to the native NeoForge target; the Fabric module is no longer included in the root build.
- Restored 1.21.1-style `BlockEntity#readNbt` / `writeNbt` persistence for forge controller inventory, disabled slots, and fluid amount.
- Restored 1.21.1 recipe API methods:
  - `RecipeInput#getSize`.
  - `Recipe#getIngredients`.
  - `Recipe#fits`.
  - `Recipe#getResult`.
- Reworked recipe injection to target 1.21.1 `RecipeManager` fields directly.
- Reworked recipe tag resolution for 1.21.1 `RecipeEntry#id()` identifiers.
- Replaced recipe tag dependency sorting with a local DFS resolver using public `TagEntry` dependency methods, avoiding runtime access to `TagLoader.SortingEntry`.
- Replaced forge controller bootstrap loading with a native NeoForge loader (`ForgeDefinitionBootstrap`) that reads `data/*/alloy_forge/controller` and legacy `data/*/alloy_forges` directly from the mod resources (directory or jar filesystem).
- This removes runtime dependence on oωo `ModDataLoader` mixin behavior for core forge-definition bootstrap; controllers now load independently of `provides` namespace bridge quirks.
- Removed `owo.ModDataLoaderMixin` from the active NeoForge mixin config to avoid startup failures from loader-internal classpath differences on NeoForge 21.1.x.
- Corrected NeoForge dependency table keys to use `alloy_forgery`, matching the actual NeoForge mod id.
- Removed newer `SlotDisplay` registration because it does not exist in 1.21.1.
- Replaced NeoForge transfer fluid handler with a 1.21.1 `IFluidHandler` implementation.
- Updated NeoForge item/fluid capability registrations to `Capabilities.ItemHandler` and `Capabilities.FluidHandler`.
- Updated reload listener usage to `AddReloadListenerEvent` / `RegisterClientReloadListenersEvent`.
- Backported blast furnace recipe adaptation to 1.21.1 recipe accessors.
- Made `CountedIngredient` decoding accept both the newer `ingredient` wrapper and the 1.21.1 flat `item` / `tag` format. This fixes runtime recipe injection crashes from the built-in blast furnace adapter recipe and keeps compatibility with existing generated JSON.
- Added a `STRUCT_INGREDIENT` Endec helper based on the 1.21.1 Fabric reference `MapCodecStructEndec` pattern.
- Updated GUI rendering calls to the 1.21.1 texture and matrix APIs.
- Excluded incompatible runtime-irrelevant datagen and REI integration sources from the native NeoForge build path.
- Added a minimal native NeoForge JEI plugin for the Alloy Forge recipe category, catalysts, and loaded `alloy-forgery:forging` recipes.
- Added a native NeoForge EMI plugin for the Alloy Forge recipe category, catalysts, and loaded `alloy-forgery:forging` recipes.

## Fabric Reference Usage

- Used the Fabric 1.21.1 reference for Minecraft 1.21.1 method signatures and recipe/tag behavior.
- Used the Fabric 1.21.1 reference for the flat counted ingredient data shape (`item` / `tag` inside `inputs`).
- Did not copy Fabric loader entrypoints.
- Did not use Fabric API in NeoForge runtime code.
- Did not introduce Sinytra Connector or Fabric hooks.

## Recipe / Data Status

- Recipe serializer and recipe type are registered under `alloy-forgery:forging`.
- Built jar contains:
  - 79 recipe JSON files under `data/alloy-forgery/recipe`.
  - forge tier/controller data under `data/alloy-forgery/alloy_forge`.
  - fuel data under `data/alloy-forgery/alloy_forge_fuels`.
  - assets under `assets/alloy-forgery`.
- `gradlew build` succeeds and produces `neoforge/build/libs/alloy-forgery-neoforge-3.0.7+1.21.1.jar`.
- Build validation in this workspace requires Java 21 (`JAVA_HOME=C:\Program Files\Java\jdk-21`). Running Gradle with Java 25 caused Kotlin DSL bootstrap failure (`IllegalArgumentException: 25.0.1`).

## Potentially Unstable / Needs In-Game Validation

- Fluid insertion was backported to `IFluidHandler`; bucket insertion should be tested in game.
- Datagen code is excluded from runtime compilation and needs a separate 1.21.1 datagen backport if new generated recipes are required.
- REI integration was excluded from the NeoForge build. JEI and EMI now have native NeoForge plugins for Alloy Forge category visibility.
- I did not run a real Minecraft client in this environment, so final validation still needs:
  - launch on NeoForge 21.1.228,
  - place/load forge multiblock,
  - confirm datapack recipes load,
  - confirm recipes show in JEI/EMI,
  - confirm alloy smelting consumes fuel and produces output.
