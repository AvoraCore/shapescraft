plugins {
    id("dev.kikugie.stonecutter")
    id("net.neoforged.moddev") version "2.0.150" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.150" apply false
    id("net.fabricmc.fabric-loom") version "1.20.2" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.20.2" apply false
}

stonecutter active "26.3-neoforge"

stonecutter parameters {
    // `//? if fabric {`, `//? if neoforge {`, `//? if forge {`
    constants.match(current.project.substringAfterLast('-'), "fabric", "neoforge", "forge")
}
