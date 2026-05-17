import io.wispforest.helpers.Extensions.fabricModule

plugins {
    id("multiloader-mojmap")
    id("multiloader-publishing")
}

dependencies {
    // Core Libs
    compileOnly(libs.mixin.extras.common)
    annotationProcessor(libs.mixin.extras.common)
    // --

    // General Libs
    fabricModule(this::modCompileOnlyApi, "fabric-api-base")
    // --
}

sourceSets {
    main {
        java {
            exclude("io/wispforest/alloyforgery/compat/rei/**")
            exclude("io/wispforest/alloyforgery/compat/CountedIngredientDisplay.java")
            exclude("io/wispforest/alloyforgery/data/builders/**")
            exclude("io/wispforest/alloyforgery/data/providers/AlloyForgeryBaseRecipeProvider.java")
            exclude("io/wispforest/alloyforgery/data/providers/AlloyForgeryRecipeProvider.java")
            exclude("io/wispforest/alloyforgery/data/providers/RecipeExporterConditionWrapper.java")
        }
    }
}
