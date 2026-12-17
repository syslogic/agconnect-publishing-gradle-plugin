// :build-logic
plugins {
    alias(buildSrc.plugins.gradle.plugin)
    alias(buildSrc.plugins.gradle.publish)
    alias(buildSrc.plugins.maven.publish)
}
val pluginId: String = buildSrc.versions.plugin.id.get()

val pluginCls: String = buildSrc.versions.plugin.cls.get()
val pluginName: String = buildSrc.versions.plugin.name.get()
val pluginDesc: String = buildSrc.versions.plugin.desc.get()
val pluginGroup: String = buildSrc.versions.plugin.group.get()
val pluginVersion: String = buildSrc.versions.plugin.version.get()
val pluginIdentifier: String = buildSrc.versions.plugin.identifier.get()
val githubHandle: String = buildSrc.versions.github.handle.get()
val githubEmail: String = buildSrc.versions.github.email.get()
val githubDev: String = buildSrc.versions.github.dev.get()

gradlePlugin {
    plugins {
        create("PublishingPlugin") {
            id = pluginId
            implementationClass = pluginCls
            displayName = pluginName
            description = pluginDesc
        }
    }
}

dependencies {

    api(dependencyNotation = gradleApi())
    api(dependencyNotation = buildSrc.android.gradle)

    implementation(dependencyNotation = buildSrc.annotations)
    implementation(dependencyNotation = buildSrc.bundles.http.components)
    implementation(dependencyNotation = buildSrc.gson)

    testImplementation(dependencyNotation = buildSrc.junit)
    testImplementation(dependencyNotation = gradleTestKit())
    // testImplementation(dependencyNotation = buildSrc.annotations)
    testImplementation(dependencyNotation = project)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

tasks.withType<Jar>().configureEach {
    archiveBaseName.set(pluginIdentifier)
    archiveVersion.set(pluginVersion)
}

// Gradle 9.0 deprecation fix
val implCls: Configuration = configurations.create("implCls") {
    extendsFrom(configurations.getByName("implementation"))
    isCanBeResolved = true
}

val javadocs = tasks.register("javadocs", Javadoc::class) {
    title = "$pluginName $pluginVersion API"
    description = "It generates Javadoc"
    group = "documentation"
    destinationDir = project.file("build/outputs/javadoc")

    classpath += implCls.asFileTree.filter {it.extension == "jar" }
    source = sourceSets.main.get().allJava
    isFailOnError = false
    options {
        this as StandardJavadocDocletOptions
        links = mutableListOf("https://docs.oracle.com/en/java/javase/17/docs/api/")
        isLinkSource = true
        isAuthor = true
    }
}

val javadocJar = tasks.register("javadocJar", Jar::class) {
    description = ""
    archiveClassifier.set("javadoc")
    from(rootProject.file("build/javadoc"))
    dependsOn(javadocs)
}

val sourcesJar = tasks.register("sourcesJar", Jar::class) {
    description = ""
    archiveClassifier.set("sources")
    from(sourceSets.main.get().java.srcDirs)
}

// Gradle 9.1 deprecation fix
configurations {
    @Suppress("UnstableApiUsage")
    consumable("jars") {
        outgoing.artifact(javadocJar)
        outgoing.artifact(sourcesJar)
    }
}

tasks.named("assemble") {
    dependsOn(javadocJar)
    dependsOn(sourcesJar)
}

group = pluginGroup
version = pluginVersion

afterEvaluate {
    configure<PublishingExtension> {
        repositories {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/${githubHandle}/${pluginIdentifier}")
                credentials {
                    username = System.getenv("GITHUB_ACTOR")
                    password = System.getenv("GITHUB_TOKEN")
                }
            }
        }

        publications {
            register<MavenPublication>("Plugin") {
                from(components.getByName("java"))
                groupId = pluginGroup
                artifactId = pluginIdentifier
                version = pluginVersion
                pom {
                    name = pluginName
                    description = pluginDesc
                    url = "https://github.com/${githubHandle}/${pluginIdentifier}"
                    scm {
                        connection = "scm:git:git://github.com/${githubHandle}/${pluginIdentifier}.git"
                        developerConnection = "scm:git:ssh://github.com/${githubHandle}/${pluginIdentifier}.git"
                        url = "https://github.com/${githubHandle}/${pluginIdentifier}/"
                    }
                    developers {
                        developer {
                            name = githubDev
                            email = githubEmail
                            id = githubHandle
                        }
                    }
                    licenses {
                        license {
                            name = "MIT License"
                            url = "http://www.opensource.org/licenses/mit-license.php"
                        }
                    }
                }
            }
        }
    }
}
