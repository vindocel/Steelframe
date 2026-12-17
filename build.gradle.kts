plugins {
    id("net.neoforged.moddev")
}

// Every Minecraft version is built from this script as the Gradle project :<minecraft> (versions/<minecraft>).
// Shared values are in the root gradle.properties; versions/<minecraft>/gradle.properties has the version's own
// (NeoForge, Java). Code that differs between versions uses Stonecutter conditions (//? if >=26.3 {); resources that
// differ live in versions/<minecraft>/src/main/resources and replace the shared file at the same path.

val modId = property("mod_id") as String
val modName = property("mod_name") as String
// gradle.properties holds the base version of the open update (mod_version=0.1.0); a release build passes the full
// version from its tag (-Prelease_version=0.1.0-beta.1), so alphas and betas need no version commit.
val releaseVersion = providers.gradleProperty("release_version").orElse(property("mod_version") as String).get()
val minecraftVersion = sc.current.version
val neoVersion = property("neo_version") as String
val javaVersion = (property("java_version") as String).toInt()

version = releaseVersion
group = property("mod_group_id") as String

base {
    // The Minecraft version is part of the file name, so builds of different versions never look alike.
    archivesName = "$modId-$minecraftVersion"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
    withSourcesJar()
}

/** An optional property of this Minecraft version (null when the version does not use that mod). */
fun optional(name: String): String? = findProperty(name) as String?

repositories {
    mavenCentral()
    exclusiveContent {
        forRepository { maven("https://maven.blamejared.com/") { name = "BlameJared" } }
        filter { includeGroup("mezz.jei") }
    }
    exclusiveContent {
        forRepository { maven("https://maven.shedaniel.me/") { name = "Shedaniel" } }
        filter {
            includeGroup("me.shedaniel")
            includeGroup("me.shedaniel.cloth")
            includeGroup("dev.architectury")
        }
    }
    exclusiveContent {
        forRepository { maven("https://maven.terraformersmc.com/") { name = "TerraformersMC" } }
        filter { includeGroup("dev.emi") }
    }
}

// Recipe viewers are optional: the library keeps their lists clear of tabs and windows when they are installed.
dependencies {
    if (sc.current.parsed < "26.1") {
        compileOnly("org.jspecify:jspecify:1.0.0")
    }
    optional("jei_version")?.let { compileOnly("mezz.jei:jei-$minecraftVersion-neoforge-api:$it") }
    optional("rei_version")?.let { rei ->
        compileOnly("me.shedaniel:RoughlyEnoughItems-neoforge:$rei")
        compileOnly("dev.architectury:architectury-neoforge:${property("architectury_version")}")
    }
    optional("emi_version")?.let { compileOnly("dev.emi:emi-neoforge:$it:api") }
}

sourceSets.main {
    java {
        if (optional("jei_version") == null) exclude("steelframe/impl/compat/jei/**")
        if (optional("rei_version") == null) exclude("steelframe/impl/compat/rei/**")
        if (optional("emi_version") == null) exclude("steelframe/impl/compat/emi/**")
    }
}

// The GameTests: their own source set and test mod (steelframe_gametest), loaded only by the gameTestServer run,
// so they never reach the released jar or the other runs. Stonecutter adds src/gametest of the repository root to
// this source set, as it does for src/main.
val gametest = sourceSets.create("gametest") {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}
configurations.named(gametest.compileOnlyConfigurationName) { extendsFrom(configurations.compileOnly.get()) }

// The example mod (steelframe_example): a small mod that uses the library as another mod would, with a real block,
// block entity and menu synced with the server. Its own source set and run (exampleClient); never in the released jar.
val example = sourceSets.create("example") {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}
configurations.named(example.compileOnlyConfigurationName) { extendsFrom(configurations.compileOnly.get()) }

neoForge {
    version = neoVersion
    addModdingDependenciesTo(gametest)
    addModdingDependenciesTo(example)
    // real menu slots move with the floating window that holds them (Window.slot)
    accessTransformers.from(rootProject.file("src/main/resources/META-INF/accesstransformer.cfg"))

    optional("parchment_mappings_version")?.let { mappings ->
        parchment {
            mappingsVersion = mappings
            minecraftVersion = property("parchment_minecraft_version") as String
        }
    }

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
        register("steelframe_gametest") {
            sourceSet(gametest)
        }
        register("steelframe_example") {
            sourceSet(example)
        }
    }

    runs {
        register("client") {
            client()
            loadedMods = setOf(mods.getByName(modId))
            // Version-specific instances keep settings and saves independent.
            gameDirectory = rootProject.file("run/$minecraftVersion")
        }
        // ./gradlew :<minecraft>:runExampleClient plays with the example mod next to the library.
        register("exampleClient") {
            client()
            sourceSet = example
            loadedMods = setOf(mods.getByName(modId), mods.getByName("steelframe_example"))
            gameDirectory = rootProject.file("run/$minecraftVersion-example")
        }
        register("server") {
            server()
            loadedMods = setOf(mods.getByName(modId))
            gameDirectory = rootProject.file("run/$minecraftVersion-server")
            programArgument("--nogui")
        }
        // ./gradlew :<minecraft>:runGameTestServer runs every GameTest and stops; CI and releases look for
        // "required tests passed" in its output.
        register("gameTestServer") {
            type = "gameTestServer"
            sourceSet = gametest
            gameDirectory = rootProject.file("run/$minecraftVersion-gametest")
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
            if (sc.current.parsed >= "26.1") {
                programArguments.addAll("--tests", "$modId:*")
            }
        }
        configureEach {
            val runRoot = providers.gradleProperty("test_run_root").orNull
            if (runRoot != null) {
                gameDirectory = rootProject.file(runRoot).resolve("$minecraftVersion/$name")
            }
        }
    }
}

// Stonecutter writes this version's sources before NeoForge prepares the game for them.
tasks.named("createMinecraftArtifacts") {
    dependsOn("stonecutterGenerate")
}

tasks.processResources {
    // versions/<minecraft>/src/main/resources holds the files whose format differs on that version; each one
    // replaces the shared file at the same path.
    val versionResources = project.file("src/main/resources")
    if (versionResources.isDirectory) {
        val replaced = fileTree(versionResources).files
            .map { it.relativeTo(versionResources).invariantSeparatorsPath }.toSet()
        exclude { it.relativePath.pathString in replaced && !it.file.startsWith(versionResources) }
    }
    // From 26.3 the game links vertex and fragment shaders separately, so its shaders declare their inputs and
    // outputs by location; that version uses the shaders in shaders/core/separate. On 1.21.1, versions/1.21.1
    // supplies GLSL 150 shaders and item models, while 26.x items/* and 26.3 worldgen/feature/* are excluded.
    if (sc.current.parsed >= "26.3") {
        exclude("assets/*/shaders/core/steelframe_*")
    } else {
        exclude("assets/*/shaders/core/separate/**")
    }
    if (sc.current.parsed < "26.1") {
        exclude("assets/*/items/**")
        exclude("data/*/worldgen/feature/**")
    }
    val metadata = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_version" to releaseVersion,
        "minecraft_version" to minecraftVersion,
        "neo_version" to neoVersion,
        "mod_images" to if (sc.current.parsed >= "26.3") {
            "bannerFile=\"logo.png\"\niconFile=\"icon.png\""
        } else {
            "logoFile=\"logo.png\""
        },
    )
    inputs.properties(metadata)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(metadata)
    }
}

tasks.named<ProcessResources>("processExampleResources") {
    val versionResources = project.file("src/example/resources")
    if (versionResources.isDirectory) {
        val replaced = fileTree(versionResources).files
            .map { it.relativeTo(versionResources).invariantSeparatorsPath }.toSet()
        exclude { it.relativePath.pathString in replaced && !it.file.startsWith(versionResources) }
    }
    if (sc.current.parsed < "26.1") {
        exclude("assets/*/items/**")
    }
}

tasks.jar {
    from(rootProject.file("LICENSE"))
    from(rootProject.file("THIRD_PARTY_NOTICES.md"))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.javadoc {
    // Public API only; the internals are not documented for users.
    exclude("steelframe/impl/**")
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        addStringOption("Xmaxwarns", "10000")
    }
}
