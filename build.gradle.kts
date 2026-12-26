import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("net.fabricmc.fabric-loom")
    id("com.gradleup.shadow") version "9.2.2"
    `maven-publish`
    id("org.jetbrains.kotlin.jvm") version "2.4.0"
    base
}

version = "${project.property("mod_version")}+${project.property("minecraft_version")}"
group = "com.presencecraft"

repositories {
    mavenCentral()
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

    implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
    implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
    implementation("net.fabricmc:fabric-language-kotlin:${providers.gradleProperty("fabric_kotlin_version").get()}")

    implementation("net.java.dev.jna:jna:5.14.0")
    include("net.java.dev.jna:jna:5.14.0")

    implementation("dev.isxander:yet-another-config-lib:${providers.gradleProperty("yacl_version").get()}")

    implementation("com.terraformersmc:modmenu:${providers.gradleProperty("modmenu_version").get()}")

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
    options.release = 25
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_25
    }
    jvmToolchain(25)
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

    // take the Loom jar task output so the nested JNA jar is kept
    from(zipTree(tasks.jar.flatMap { it.archiveFile }))

    exclude("hunggisagoner/discordipc/social/**")
    exclude("hunggisagoner/discordipc/JoinSecret.class")

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    dependencies {
        exclude(dependency("net.fabricmc:.*"))
        exclude(dependency("org.jetbrains.kotlin:.*"))
    }

    archiveClassifier.set("")
}

tasks.assemble {
    dependsOn(tasks.shadowJar)
}

publishing {
    publications {
        register<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }
}