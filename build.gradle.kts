import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("net.fabricmc.fabric-loom-remap")
    id("com.gradleup.shadow") version "8.3.0"
    `maven-publish`
    id("org.jetbrains.kotlin.jvm") version "2.4.0"
    base
}

version = "${project.property("mod_version")}+${project.property("minecraft_version")}"
group = "com.presencecraft"

repositories {
    mavenCentral()
    maven("https://maven.quiltmc.org/repository/release/")
    maven("https://api.modrinth.com/maven")
    maven("https://jitpack.io")
    maven("https://maven.fabricmc.net/")
    maven("https://maven.terraformersmc.com/releases/")
    maven("https://maven.isxander.dev/releases")
}

loom {
    splitEnvironmentSourceSets()

    mods {
        register("presencecraft") {
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets.getByName("client"))
        }
    }
}

fabricApi {
    configureDataGeneration {
        client = true
    }
}

val discordLib by configurations.creating

dependencies {
    minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
    mappings(loom.officialMojangMappings())

    modImplementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
    modImplementation("net.fabricmc:fabric-language-kotlin:${providers.gradleProperty("fabric_kotlin_version").get()}")

    implementation("net.java.dev.jna:jna:5.14.0")
    include("net.java.dev.jna:jna:5.14.0")

    modImplementation("maven.modrinth:yacl:${providers.gradleProperty("yacl_version").get()}")
    runtimeOnly("org.quiltmc.parsers:json:0.2.1")
    runtimeOnly("org.quiltmc.parsers:gson:0.2.1")

    modImplementation("com.terraformersmc:modmenu:${providers.gradleProperty("modmenu_version").get()}")

    val discordIpc = "com.github.hunggisagoner:DiscordIPC:v1.0"
    implementation(discordIpc)
    discordLib(discordIpc)
    implementation("com.google.code.gson:gson:2.10.1")
    testImplementation(kotlin("test"))
}

tasks.processResources {
    val version = version
    inputs.property("version", version)

    filesMatching("fabric.mod.json") {
        expand("version" to version)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
    jvmToolchain(21)
}

java {
    withSourcesJar()
}

tasks.jar {
    val projectName = project.name
    archiveClassifier.set("thin")

    from("LICENSE") {
        rename { "${it}_$projectName" }
    }
}

tasks.shadowJar {
    configurations = listOf(discordLib)

    from(sourceSets.main.get().output)
    from(sourceSets.getByName("client").output)

    exclude("hunggisagoner/discordipc/social/**")
    exclude("hunggisagoner/discordipc/JoinSecret.class")

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    dependencies {
        exclude(dependency("net.fabricmc:.*"))
        exclude(dependency("org.jetbrains.kotlin:.*"))
    }

    archiveClassifier.set("all-raw")
}

tasks.remapJar {
    dependsOn(tasks.shadowJar)

    inputFile.set(tasks.shadowJar.flatMap { it.archiveFile })

    archiveClassifier.set("")
}

publishing {
    publications {
        register<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }
}