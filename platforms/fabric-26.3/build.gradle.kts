plugins {
    id("net.fabricmc.fabric-loom") version "1.19.4"
}

base.archivesName = "reelsedition-fabric-26.3"

dependencies {
    minecraft("com.mojang:minecraft:26.3")
    implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:0.166.2+26.3")
    compileOnly("com.hbm:ntm-next-fabric:1.0.5+mc26.3")
}

tasks.named<Jar>("jar") {
    archiveFileName.set("reelsedition-fabric-26.3.jar")
}
