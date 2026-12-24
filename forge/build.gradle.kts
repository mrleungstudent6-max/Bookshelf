import groovy.json.JsonSlurper

// The conventions plugin does not support Forge, so this module is configured here.
plugins {
    `java-library`
    `maven-publish`
    id("net.minecraftforge.gradle") version "7.0.42"
}

@Suppress("UNCHECKED_CAST")
val mod = (JsonSlurper().parse(rootProject.file("build-config.json")) as Map<String, Any>)["mod"] as Map<String, Any>
val modId = mod["id"] as String
val modName = mod["name"] as String
val authors = (mod["authors"] as List<*>).joinToString(", ")
val minecraftVersion = property("minecraft_version") as String
val forgeVersion = property("forge_version") as String
val mixinConfigs = listOf("$modId.common.mixins.json", "$modId.forge.mixins.json")

group = mod["group"] as String
version = project(":common").version

base {
    archivesName = "$modName-forge-$minecraftVersion"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
    withSourcesJar()
    withJavadocJar()
}

// Forge expects the classes and resources of a mod to be in the same directory.
sourceSets.configureEach {
    val dir = layout.buildDirectory.dir("sourcesSets/$name")
    output.setResourcesDir(dir)
    java.destinationDirectory = dir
}

minecraft {
    runs {
        configureEach {
            systemProperty("forge.enabledGameTestNamespaces", modId)
            mixinConfigs.forEach { args("--mixin.config", it) }
        }
        register("client") {
            workingDir = layout.projectDirectory.dir("runs/client")
        }
        register("server") {
            workingDir = layout.projectDirectory.dir("runs/server")
            args("--nogui")
        }
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:$minecraftVersion-$forgeVersion"))
}

// The common code is compiled again as part of this module.
val commonMain = project(":common").file("src/main")
// JEI is not available on Forge for this version of the game.
val commonJava = fileTree(commonMain.resolve("java")) {
    exclude("**/addons/jei/**")
}

tasks.compileJava {
    source(commonJava)
    options.encoding = "UTF-8"
}

tasks.javadoc {
    source(commonJava)
    (options as StandardJavadocDocletOptions).addStringOption("Xdoclint:-missing", "-quiet")
}

tasks.processResources {
    from(commonMain.resolve("resources"))
    val props = mapOf(
        "id" to modId,
        "name" to modName,
        "authors" to authors,
        "description" to mod["description"],
        "license" to mod["license"],
        "repo" to mod["repo"],
        "version" to version.toString(),
        "minecraft_version" to minecraftVersion,
        "forge_version" to forgeVersion,
        "forge_major" to forgeVersion.substringBefore('.')
    )
    inputs.properties(props)
    filesMatching("META-INF/mods.toml") {
        expand(props)
    }
}

tasks.named<Jar>("sourcesJar") {
    from(commonJava)
    from(commonMain.resolve("resources"))
}

tasks.withType<Jar>().configureEach {
    from(rootProject.file("LICENSE")) {
        rename { "license_$modId.txt" }
    }
}

tasks.jar {
    manifest {
        attributes(
            "Specification-Title" to modName,
            "Specification-Vendor" to authors,
            "Specification-Version" to version,
            "Implementation-Title" to project.name,
            "Implementation-Version" to version,
            "Implementation-Vendor" to authors,
            "Built-On-Minecraft" to minecraftVersion,
            "MixinConfigs" to mixinConfigs.joinToString(",")
        )
    }
}

publishing {
    publications {
        register<MavenPublication>("mavenJava") {
            artifactId = base.archivesName.get()
            artifact(tasks.jar)
            artifact(tasks.named("sourcesJar"))
            artifact(tasks.named("javadocJar"))
        }
    }
    repositories {
        System.getenv("local_maven_url")?.let { maven(it) }
    }
}
