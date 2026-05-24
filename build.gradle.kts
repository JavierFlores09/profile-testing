import io.papermc.paperweight.userdev.ReobfArtifactConfiguration
import xyz.jpenilla.runpaper.task.RunServer

plugins {
    id("java-library")
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.21"
    id("xyz.jpenilla.run-paper") version "3.0.2"
    id("xyz.jpenilla.resource-factory-bukkit-convention") version "1.3.1"
}

repositories {
    mavenCentral()
}

dependencies {
    paperweight.paperDevBundle("1.21.4-R0.1-SNAPSHOT")
}

bukkitPluginYaml {
    main = "me.javierflores.profileTesting.ProfileTesting"
    apiVersion = "1.21.4"

    authors.addAll("JavierFlores09")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

paperweight.reobfArtifactConfiguration = ReobfArtifactConfiguration.MOJANG_PRODUCTION

registerServer("runPreFix",  "pre server-side selector arguments",  104)
registerServer("runPostFix", "post server-side selector arguments", 105)

fun registerServer(name: String, description: String, build: Int) {
    tasks.register<RunServer>(name) {
        this.description = description
        //this.debug = true
        this.javaLauncher = javaToolchains.launcherFor {
            languageVersion = JavaLanguageVersion.of(21)
            vendor = JvmVendorSpec.JETBRAINS
        }
        minecraftVersion("1.21.4")
        build(build)
        pluginJars(tasks.jar.get().archiveFile)
        jvmArgs("-XX:+AllowEnhancedClassRedefinition", "-Dcom.mojang.eula.agree=true")
    }
}