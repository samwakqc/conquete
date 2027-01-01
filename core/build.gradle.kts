import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("buildlogic.java-conventions")
    `maven-publish`
    id("com.gradleup.shadow")
}

dependencies {
    compileOnly("dev.pgm.paper:paper-api:1.8_26.1.2-SNAPSHOT")
    // Tablist grade prefix, provided at runtime by LuckPerms' own plugin jar.
    compileOnly("net.luckperms:api:5.4")

    implementation(project(":util"))
    runtimeOnly(project(":platform-sportpaper")) { exclude("*") }

    // SportPaper bundles fastutil, but PandaSpigot does not, so shade our own copy in.
    implementation("it.unimi.dsi:fastutil:8.5.15")
}


tasks.named<ShadowJar>("shadowJar") {
    archiveFileName = "PGM.jar"
    archiveClassifier.set("")
    destinationDirectory = rootProject.projectDir.resolve("build/libs")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    minimize {
        // Exclude from minimization as they're required at runtime
        exclude(project(":platform-sportpaper"))
        exclude(dependency("it.unimi.dsi:fastutil"))
    }

    dependencies {
        exclude(dependency("com.mojang:brigadier")) // Added by commodore
        // Several compile-only annotation dependencies
        exclude(dependency("org.jetbrains:annotations"))
        exclude(dependency("org.checkerframework:checker-qual"))
        exclude(dependency("org.apiguardian:apiguardian-api"))
    }

    fun pgmRelocate(basePckg: String) = relocate(basePckg, "tc.oc.pgm.lib.$basePckg")

    pgmRelocate("org.incendo.cloud")
    pgmRelocate("io.leangen.geantyref")
    pgmRelocate("me.lucko.commodore")
    pgmRelocate("fr.mrmicky")
    pgmRelocate("org.jdom2")
    pgmRelocate("org.eclipse.jgit")
    pgmRelocate("org.slf4j")

    exclude("META-INF/**")
    exclude("OSGI-INF/")
    exclude("**/*.html")
    exclude("javax/**") // Unsure why this is even added

    // Trim unused parts of javassist
    exclude("javassist/bytecode/analysis/**")
    exclude("javassist/bytecode/stackmap/**")
    exclude("javassist/compiler/**")
}

publishing {
    publications.create<MavenPublication>("pgm") {
        groupId = project.group as String
        artifactId = project.name
        version = project.version as String

        artifact(tasks["shadowJar"])
    }
    repositories {
        maven {
            name = "ghPackages"
            url = uri("https://maven.pkg.github.com/PGMDev/PGM")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }
}

tasks {
    processResources {
        val name = project.name
        val description = project.description
        val version = project.version.toString()
        val commitHash = project.latestCommitHash()

        inputs.property("commitHash", commitHash)

        filesMatching(listOf("plugin.yml")) {
            expand(
                mapOf(
                    "name" to name,
                    "description" to description,
                    "mainClass" to "tc.oc.pgm.PGMPlugin",
                    "version" to version,
                    "commitHash" to commitHash.get(),
                    "url" to "https://pgm.dev/"
                )
            )
        }
    }

    named("build") {
        dependsOn(shadowJar)
    }
}