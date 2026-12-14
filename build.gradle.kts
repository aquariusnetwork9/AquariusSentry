// Shared settings for both plugin builds. Each subproject only chooses which proxy jar
// it compiles against and how the shared source is fed in.
subprojects {
    apply(plugin = "java")

    group = providers.gradleProperty("maven_group").get()
    version = providers.gradleProperty("plugin_version").get()

    extensions.configure<JavaPluginExtension> {
        // Compile JDK must be >= the JDK the proxies were built with (25), because
        // compilation runs the proxy's bundled @Plugin annotation processor.
        toolchain { languageVersion.set(JavaLanguageVersion.of(25)) }
    }

    repositories { mavenCentral() }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        // Bytecode target: the proxies run on Java 21+.
        options.release.set(21)
    }
}
