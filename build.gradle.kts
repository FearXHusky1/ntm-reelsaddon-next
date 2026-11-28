subprojects {
    if (project.path == ":platforms") return@subprojects

    apply(plugin = "java")

    group = property("mod_group_id") as String

    val mcVersion = project.name.substringAfterLast('-')
    val isFabric = project.name.startsWith("fabric-")
    val nextMcVersion = if (mcVersion == "26.2") "26.3" else "26.4"
    val neoVersion =
            if (mcVersion == "26.2")
                    property("neo_version") as String
            else property("neo_version_26_3") as String
    val nextNeoVersion = if (mcVersion == "26.2") "26.3" else "26.4"

    version = "${property("mod_version")}+mc${mcVersion}"

    repositories {
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.fabricmc.net/")
        maven("https://repo.warfactory.co/releases") {
            content { includeGroup("com.hbm") }
        }
        mavenCentral()
    }

    extensions.configure<org.gradle.api.plugins.JavaPluginExtension>("java") {
        toolchain.languageVersion.set(JavaLanguageVersion.of(25))
    }

    extensions.configure<org.gradle.api.tasks.SourceSetContainer>("sourceSets") {
        named("main") {
            java.srcDir(rootProject.file("common/src/main/java"))
            resources.srcDir(rootProject.file("common/src/main/resources"))
            if (isFabric) resources.exclude("data/reelsedition/neoforge/**")
            val versionSource = rootProject.file("versions/${mcVersion}/src/main/java")
            if (versionSource.exists()) java.srcDir(versionSource)
            val versionResources = rootProject.file("versions/${mcVersion}/src/main/resources")
            if (versionResources.exists()) resources.srcDir(versionResources)
        }
    }

    val modMetadata =
            mapOf(
                    "mod_id" to property("mod_id") as String,
                    "mod_name" to property("mod_name") as String,
                    "mod_version" to property("mod_version") as String,
                    "mod_authors" to property("mod_authors") as String,
                    "mod_description" to property("mod_description") as String,
                    "minecraft_version" to mcVersion,
                    "minecraft_next_version" to nextMcVersion,
                    "neoforge_version" to neoVersion,
                    "neoforge_next_version" to nextNeoVersion)

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = 25
    }

    tasks.withType<ProcessResources>().configureEach {
        inputs.properties(modMetadata)
        filesMatching("META-INF/neoforge.mods.toml") { expand(modMetadata) }
        filesMatching("fabric.mod.json") { expand(modMetadata) }
    }

    tasks.withType<Jar>().configureEach {
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
        manifest.attributes("Implementation-Version" to project.version)
    }
}

tasks.register("buildAll") {
    dependsOn(subprojects.filter { it.path != ":platforms" }.map { it.tasks.named("build") })
}
