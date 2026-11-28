plugins {
    id("net.neoforged.moddev") version "2.0.148"
}

base.archivesName = "reelsedition-neoforge-26.2"

dependencies {
    compileOnly("com.hbm:ntm-next-neoforge:${property("ntm_version")}")
}

neoForge {
    version = property("neo_version") as String

    mods {
        register(property("mod_id") as String) {
            sourceSet(sourceSets.main.get())
        }
    }
}

tasks.named<Jar>("jar") {
    archiveFileName.set("reelsedition-neoforge-26.2.jar")
}
