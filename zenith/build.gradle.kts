import java.io.File

// Stock ZenithProxy build. This project has no source of its own: generateZenithSources copies
// ../src/main/java and rewrites the AquariusProxy package prefix and the one renamed type back to
// their ZenithProxy names. Any AquariusProxy-only API would fail to compile here, which is the point.
val mc = providers.gradleProperty("mc").get()
val pluginId = providers.gradleProperty("plugin_id").get()

val proxyJarPath: String = providers.gradleProperty("zenith_jar")
    .orElse(rootProject.layout.projectDirectory.file("libs/ZenithProxy.jar").asFile.absolutePath)
    .get()
val proxyJar = files(proxyJarPath)

dependencies {
    "compileOnly"(proxyJar)
    "annotationProcessor"(proxyJar)
}

val checkProxyJar = tasks.register("checkProxyJar") {
    val path = proxyJarPath
    doFirst {
        if (!File(path).exists()) throw GradleException(
            "ZenithProxy jar not found at $path. Put it at libs/ZenithProxy.jar or pass -Pzenith_jar=...")
    }
}

val sharedSrc = rootProject.layout.projectDirectory.dir("src/main/java")
val generatedJava = layout.buildDirectory.dir("generated/sources/zenith-port/java/main")

val generateZenithSources = tasks.register("generateZenithSources") {
    inputs.dir(sharedSrc)
    outputs.dir(generatedJava)
    doLast {
        val src = sharedSrc.asFile
        val out = generatedJava.get().asFile
        out.deleteRecursively()
        var n = 0
        src.walkTopDown().filter { it.isFile && it.extension == "java" }.forEach { f ->
            val dest = File(out, f.relativeTo(src).path)
            dest.parentFile.mkdirs()
            // Order matters: the package prefix first ("com.aquarius." with the dot, so the plugin's
            // own package com.aquariusnetwork.* is untouched), then the renamed plugin interface.
            dest.writeText(f.readText(Charsets.UTF_8)
                .replace("com.aquarius.", "com.zenith.")
                .replace("AquariusProxyPlugin", "ZenithProxyPlugin"), Charsets.UTF_8)
            n++
        }
        if (n == 0) throw GradleException("No sources found under $src")
        logger.lifecycle("generateZenithSources: rewrote $n file(s)")
    }
}

val templateProps = mapOf(
    "version" to project.version.toString(), "mc_version" to mc,
    "plugin_id" to pluginId, "maven_group" to project.group.toString(), "brand" to "ZenithProxy")
val generateTemplates = tasks.register<Copy>("generateTemplates") {
    inputs.properties(templateProps)
    from(rootProject.layout.projectDirectory.dir("src/main/templates"))
    into(layout.buildDirectory.dir("generated/sources/templates/java/main"))
    expand(templateProps)
    filteringCharset = "UTF-8"
}

extensions.configure<SourceSetContainer> {
    named("main") {
        java.srcDir(generateZenithSources.map { generatedJava.get() })
        java.srcDir(generateTemplates.map { it.destinationDir })
    }
}

tasks.withType<JavaCompile>().configureEach { dependsOn(checkProxyJar) }

tasks.named<Jar>("jar") {
    archiveBaseName.set("AquariusSentry-Zenith")
}
