pluginManagement {
    repositories {
        maven { url = uri("https://maven.leclowndu93150.dev/releases") }
        gradlePluginPortal()
        mavenCentral()
        maven { url = uri("https://maven.fabricmc.net/") }
        maven { url = uri("https://maven.minecraftforge.net/") }
        maven { url = uri("https://maven.neoforged.net/releases") }
        maven { url = uri("https://repo.spongepowered.org/repository/maven-public/") }
        maven { url = uri("https://nexus.gtnewhorizons.com/repository/public/") }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
    id("dev.prism.settings") version "+"
}

rootProject.name = "my-mod"

prism {
    // Legacy Forge on 1.12.2 (RetroFuturaGradle, MCP mappings)
    version("1.12.2") {
        legacyForge()
    }

    // Forge on 1.16.5 (ForgeGradle 6, MCP mappings)
    version("1.16.5") {
        forge16()
    }

    // Multi-loader: shared common + Fabric + Forge (moddev-gradle)
    version("1.20.1") {
        common()
        fabric()
        forge()
    }

    // Multi-loader: shared common + NeoForge + LexForge (ForgeGradle 7)
    version("1.21.1") {
        common()
        neoforge()
        lexForge()
    }

    // Single-loader: Fabric on an unobfuscated version
    version("26.1") {
        fabric()
    }
}
