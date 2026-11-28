plugins {
    id("net.neoforged.moddev") version "2.0.148"
}

base.archivesName = "reelsedition-neoforge-26.3"

dependencies {
    compileOnly("com.hbm:ntm-next-neoforge:1.0.5+mc26.3")
}

neoForge {
    version = property("neo_version_26_3") as String

    mods {
        register(property("mod_id") as String) {
            sourceSet(sourceSets.main.get())
        }
    }
}

tasks.named<Jar>("jar") {
    archiveFileName.set("reelsedition-neoforge-26.3.jar")
}
