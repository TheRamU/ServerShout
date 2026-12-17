import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "1.9.21"
    kotlin("kapt") version "1.9.21"
    id("com.gradleup.shadow") version "8.3.3"
}

group = "io.github.theramu"
version = "2.2.0"

repositories {
    mavenCentral()
}

val defaultJavaVersion = 8
val moduleJavaVersions = mapOf("folia" to 17, "velocity" to 17)

subprojects {
    apply(plugin = "kotlin")
    apply(plugin = "com.gradleup.shadow")

    val targetJavaVersion = moduleJavaVersions[name] ?: defaultJavaVersion

    java {
        sourceCompatibility = JavaVersion.toVersion(targetJavaVersion)
        targetCompatibility = JavaVersion.toVersion(targetJavaVersion)
    }

    repositories {
        mavenCentral()
        maven("https://oss.sonatype.org/content/groups/public/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://jitpack.io")
    }

    dependencies {
        implementation("io.github.theramu:dependency-loader:1.0.2")
        implementation("org.bstats:bstats-bukkit:3.0.3")
        implementation("org.bstats:bstats-bungeecord:3.0.3")
        implementation("org.bstats:bstats-velocity:3.0.3")
        compileOnly("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
        compileOnly("org.slf4j:slf4j-api:2.0.16")
        compileOnly("net.kyori:adventure-api:4.17.0")
        compileOnly("net.kyori:adventure-text-logger-slf4j:4.17.0")
        compileOnly("net.kyori:adventure-text-serializer-json:4.17.0")
        compileOnly("net.kyori:adventure-text-serializer-gson:4.17.0")
        compileOnly("net.kyori:adventure-text-serializer-legacy:4.17.0")
        compileOnly("net.kyori:adventure-text-minimessage:4.17.0")
        compileOnly("com.gitlab.ruany:LiteBansAPI:0.6.1")
    }

    tasks {

        withType<JavaCompile>().configureEach {
            options.encoding = "UTF-8"
            options.release.set(targetJavaVersion)
        }

        withType<KotlinCompile>().configureEach {
            compilerOptions {
                jvmTarget.set(JvmTarget.fromTarget(if (targetJavaVersion == 8) "1.8" else "$targetJavaVersion"))
                freeCompilerArgs.add("-Xjdk-release=${jvmTarget.get().target}")
            }
        }

        processResources {
            filesMatching("*.yml") {
                expand("project_version" to project.parent?.version)
            }
        }

        shadowJar {
            relocate("io.github.theramu.dependencyloader", "io.github.theramu.servershout.dependencyloader")
            relocate("org.bstats", "io.github.theramu.servershout.metrics")
            dependencies {
                include(dependency("io.github.theramu:dependency-loader:.*"))
                include(dependency("org.bstats:.*:.*"))
            }
        }
    }
}

tasks {
    shadowJar {
        archiveClassifier.set("")
        from(subprojects.map {
            it.tasks.getByName<ShadowJar>("shadowJar").outputs
        })
        configurations = listOf()
    }

    jar {
        finalizedBy(shadowJar)
    }
}