import java.io.File

// AquariusProxy build: compiles ../src/main/java as-is (it is written against com.aquarius.*).
val mc = providers.gradleProperty("mc").get()
val pluginId = providers.gradleProperty("plugin_id").get()

val proxyJarPath: String = providers.gradleProperty("aquarius_jar")
    .orElse(rootProject.layout.projectDirectory.file("libs/AquariusProxy.jar").asFile.absolutePath)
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
            "AquariusProxy jar not found at $path. Put it at libs/AquariusProxy.jar or pass -Paquarius_jar=...")
    }
}

val templateProps = mapOf(
    "version" to project.version.toString(), "mc_version" to mc,
    "plugin_id" to pluginId, "maven_group" to project.group.toString(), "brand" to "AquariusProxy")
val generateTemplates = tasks.register<Copy>("generateTemplates") {
    inputs.properties(templateProps)
    from(rootProject.layout.projectDirectory.dir("src/main/templates"))
    into(layout.buildDirectory.dir("generated/sources/templates/java/main"))
    expand(templateProps)
    filteringCharset = "UTF-8"
}

extensions.configure<SourceSetContainer> {
    named("main") {
        java.srcDir(rootProject.layout.projectDirectory.dir("src/main/java"))
        java.srcDir(generateTemplates.map { it.destinationDir })
    }
}

tasks.withType<JavaCompile>().configureEach { dependsOn(checkProxyJar) }

tasks.named<Jar>("jar") {
    archiveBaseName.set("AquariusSentry")
}

// --- Offline self test (logic only, no server): ./gradlew :aquarius:selfTest ------------------
val sourceSets = extensions.getByType<SourceSetContainer>()
val selftest = sourceSets.create("selftest") {
    java.srcDir(rootProject.layout.projectDirectory.dir("src/selftest/java"))
    compileClasspath += sourceSets["main"].output + proxyJar
    runtimeClasspath += sourceSets["main"].output + proxyJar
}
tasks.register<JavaExec>("selfTest") {
    group = "verification"
    description = "Runs the offline logic checks against the AquariusProxy jar"
    classpath = selftest.runtimeClasspath
    mainClass.set("com.aquariusnetwork.sentry.watch.SelfTest")
    val dir = layout.buildDirectory.dir("selftest").get().asFile
    workingDir = dir
    doFirst { dir.deleteRecursively(); dir.mkdirs() }
    jvmArgs("-Xmx512m", "--enable-native-access=ALL-UNNAMED")
}
