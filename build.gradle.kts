plugins {
    id("fabric-loom") version "1.9.2"
}

group = "com.dungeonmod"
version = "1.0.0+1.21.1"

dependencies {
    minecraft("com.mojang:minecraft:1.21.1")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:0.16.10")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.108.0+1.21.1")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release = 21
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}

loom {
    mixin {
        defaultRefmapName = "dungeonmod.refmap.json"
    }
}

val modsDir = "C:/Users/zyhan/Desktop/game/.minecraft/versions/1.21.1-Fabric 0.16.10/mods"

tasks.register<Copy>("deploy") {
    dependsOn("build")
    from("build/libs")
    include("*.jar")
    exclude("*-dev.jar", "*-sources.jar", "*-sources-dev.jar")
    into(modsDir)
}
