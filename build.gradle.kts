import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.tasks.PrepareSandboxTask
import java.security.MessageDigest
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

// Security alignment of build-only dependencies; plugin runtime libraries are unchanged.
buildscript {
    dependencies {
        classpath(platform("com.fasterxml.jackson:jackson-bom:2.23.0"))
        classpath("org.jsoup:jsoup:1.24.1")
    }
}

plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.20.1"
    id("org.jetbrains.kotlin.jvm") version "2.4.20"
}

group = "net.gmmhub"
version = project.findProperty("pluginVersion")?.toString() ?: "0.1.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdea("2026.1.4")
        bundledPlugin("org.jetbrains.plugins.textmate")
        testFramework(TestFrameworkType.Platform)
    }

    testImplementation("junit:junit:4.13.2")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

// The private gmm-caddy-vscode 0.1.0 repository is the source of these pinned build artifacts.
// They live in this repository so CI and plugin users never need credentials for the source repository.
val caddyServerVersion = providers.gradleProperty("caddyServerVersion").get()
val caddyServerSha256 = providers.gradleProperty("caddyServerSha256").get()
val caddyServerSourceCommit = providers.gradleProperty("caddyServerSourceCommit").get()
val caddyServerFile = layout.projectDirectory.file("src/main/language-server/server.js")

val verifyLanguageServer = tasks.register("verifyLanguageServer") {
    group = "verification"
    description = "Checks the bundled Caddyfile language server against its pinned SHA-256."
    val expectedSha256 = caddyServerSha256
    inputs.property("version", caddyServerVersion)
    inputs.property("sourceCommit", caddyServerSourceCommit)
    inputs.property("sha256", expectedSha256)
    inputs.file(caddyServerFile)

    doLast {
        val target = caddyServerFile.asFile
        val actual = MessageDigest.getInstance("SHA-256").digest(target.readBytes()).joinToString("") { "%02x".format(it) }
        if (actual != expectedSha256) {
            throw GradleException("Bundled language server SHA-256 mismatch: expected $expectedSha256, got $actual")
        }
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }

    withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
            apiVersion.set(KotlinVersion.KOTLIN_2_3)
            languageVersion.set(KotlinVersion.KOTLIN_2_3)
        }
    }

    withType<PrepareSandboxTask>().configureEach {
        dependsOn(verifyLanguageServer)
        val pluginDir = intellijPlatform.projectName.get()
        from(caddyServerFile) {
            into("$pluginDir/language-server")
        }
        from(layout.projectDirectory.dir("src/main/textmate/caddy")) {
            into("$pluginDir/textmate/caddy")
        }
    }

    runIde {
        argumentProviders += CommandLineArgumentProvider {
            listOf(layout.projectDirectory.dir("demo").asFile.absolutePath)
        }
        jvmArgumentProviders += CommandLineArgumentProvider {
            buildList {
                addAll(listOf(
                "-Didea.trust.all.projects=true",
                "-Djb.consents.confirmation.enabled=false",
                "-Djb.privacy.policy.text=<!--999.999-->",
                "-Dide.show.tips.on.startup.default.value=false",
                ))
                if (providers.gradleProperty("forceX11").orNull == "true") add("-Dawt.toolkit.name=XToolkit")
            }
        }
    }
}

intellijPlatform {
    buildSearchableOptions = false

    pluginConfiguration {
        ideaVersion {
            sinceBuild = "261.26222"
            untilBuild = provider { null }
        }
    }

    pluginVerification {
        ides {
            // -PverifierLocalIdes=/path/a,/path/b reuses already extracted IDEs (saves several GB per IDE).
            val localIdes = providers.gradleProperty("verifierLocalIdes").orNull
            if (localIdes != null) {
                localIdes.split(",").forEach { local(file(it.trim())) }
            } else {
                // Earliest supported platform plus the current IntelliJ/PyCharm platform line.
                create(IntelliJPlatformType.IntellijIdea, "2026.1.4")
                create(IntelliJPlatformType.IntellijIdea, "263.7307.44")
                create(IntelliJPlatformType.PyCharm, "263.7307.50")
            }
        }
    }

    signing {
        certificateChain = System.getenv("CERTIFICATE_CHAIN")
        privateKey = System.getenv("PRIVATE_KEY")
        password = System.getenv("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = System.getenv("PUBLISH_TOKEN")
    }
}

intellijPlatformTesting.runIde.register("runPyCharm") {
    type = IntelliJPlatformType.PyCharm
    version = "2026.1.4"
    task {
        argumentProviders += CommandLineArgumentProvider {
            listOf(layout.projectDirectory.dir("demo").asFile.absolutePath)
        }
        jvmArgumentProviders += CommandLineArgumentProvider {
            listOf(
                "-Didea.trust.all.projects=true",
                "-Djb.consents.confirmation.enabled=false",
                "-Djb.privacy.policy.text=<!--999.999-->",
            )
        }
    }
}
