import org.existdb.plugin.PackageType.APPLICATION
import org.existdb.plugin.VersionedDependency
import org.existdb.plugin.existProcessor
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    java
    alias(libs.plugins.xar)
}

description = "JFreechart extension"

val projectUrl = "https://github.com/eXist-db/jfreechart"

repositories {
    mavenCentral()
    maven("https://repo.evolvedbinary.com/repository/exist-db/") {
        mavenContent { releasesOnly() }
    }
}

// for running the tests with eXist-db 6
val exist6TestRuntime = configurations.create("exist6TestRuntime") {
    extendsFrom(configurations.implementation.get())
}

// versions are defined in gradle/libs.versions.toml
dependencies {
    // provided by eXist-db
    compileOnly(libs.exist6.core)
    compileOnly(libs.commons.io)
    compileOnly(libs.log4j.api)
    compileOnly(libs.batik.exist6.svggen)
    compileOnly(libs.batik.exist6.dom)

    // annotations for null values, not needed at runtime. The compiler warns about ElementType.MODULE, as Java 8 has no modules
    compileOnly(libs.jspecify)

    // bundled in the XAR, see requiredJars below
    implementation(libs.jfreechart)

    testImplementation(libs.exist7.core)
    // for the embedded database server
    testImplementation(variantOf(libs.exist7.core) { classifier("tests") })
    testImplementation(libs.commons.io)
    testImplementation(libs.batik.exist7.svggen)
    testImplementation(libs.batik.exist7.dom)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

    exist6TestRuntime(libs.exist6.core)
    exist6TestRuntime(libs.batik.exist6.svggen)
    exist6TestRuntime(libs.batik.exist6.dom)
    exist6TestRuntime(libs.junit.jupiter)
    exist6TestRuntime(libs.junit.platform.launcher)
}

xar {
    namespace = "http://exist-db.org/xquery/jfreechart"
    javaClass = "org.exist.xquery.modules.jfreechart.JFreeChartModule"
    abbrev = "jfreechart"
    title = "JFreechart"
    description = "JFreechart extension"
    // the plugin has a single author property, whose value is written to repo.xml as is
    author = listOf("Dannes Wessels", "Leif-Jöran Olsson").joinToString("</author>\n   <author>")
    home = projectUrl
    status = "beta"
    license = "GNU Lesser General Public License, version 2.1"
    type = APPLICATION
    // collection inside /db/apps
    target = "jfreechart"
    prepare = "pre-install.xq"
    finish = "post-install.xq"

    // JARs to bundle, next to the JAR of this project; eXist-db provides the others, such as Apache Batik
    requiredJars = listOf("jfreechart-${libs.versions.jfreechart.get()}.jar")

    processorDependencies = listOf(VersionedDependency(existProcessor, "", libs.versions.exist.processor.min.get(), ""))
    packageDependencies = listOf(VersionedDependency("http://exist-db.org/html-templating", "", libs.versions.html.templating.min.get(), ""))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.compileJava {
    // eXist-db 6 supports Java 8
    options.release = 8
    // no warning that Java 8 is old
    options.compilerArgs.add("-Xlint:-options")
}

tasks.compileTestJava {
    // needed for eXist-db 7
    options.release = 21
}

tasks.jar {
    manifest {
        attributes(
            "Implementation-Title" to "JFreechart",
            "Implementation-Version" to project.version.toString(),
            "Implementation-Vendor" to "eXist-db",
            "Implementation-URL" to projectUrl,
            "Source-Repository" to "scm:git:$projectUrl.git"
        )
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // the tests verify that the options are documented, and read the source code
    inputs.file("README.md").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.dir("src/main/java").withPathSensitivity(PathSensitivity.RELATIVE)
    // the tests render the example datasets, and verify the options that the page shows
    inputs.dir("src/main/xar-resources/examples").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.files("src/main/xar-resources/examples.xml", "src/main/xar-resources/options.xml").withPathSensitivity(PathSensitivity.RELATIVE)
}

val testExist6 = tasks.register<Test>("testExist6") {
    description = "Runs the tests with eXist-db 6."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().output + sourceSets.main.get().output + exist6TestRuntime
    // needs the embedded database server, that has not been published for eXist-db 6
    exclude("**/DatabaseNodesTest.class")
}

tasks.check {
    dependsOn(testExist6)
}

tasks.copyXarResources {
    from("README.md", "LICENSE")
}

// the plugin does not support a changelog, so add it to the generated repo.xml
tasks.createRepoXml {
    val changelog = layout.projectDirectory.file("src/main/xar/changelog.xml").asFile
    inputs.file(changelog).withPathSensitivity(PathSensitivity.RELATIVE)
    doLast {
        val repoXml = outputs.files.singleFile
        val meta = repoXml.readText()
        check(meta.endsWith("</meta>")) { "Unexpected content in $repoXml" }
        repoXml.writeText(meta.removeSuffix("</meta>") + changelog.readText() + "</meta>\n")
    }
}

tasks.register("releaseNotes") {
    description = "Writes the changes of this version to a file, for a release on GitHub."
    group = "distribution"
    val changelog = layout.projectDirectory.file("src/main/xar/changelog.xml").asFile
    val notes = layout.buildDirectory.file("release-notes.html")
    // a prerelease like 0.6.0-beta.1 has the changes of 0.6.0
    val release = project.version.toString().substringBefore('-')
    inputs.file(changelog).withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.property("release", release)
    outputs.file(notes)
    doLast {
        val changes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(changelog).getElementsByTagName("change")
        val change = (0 until changes.length).map { changes.item(it) as Element }.find { it.getAttribute("version") == release }
        val items = change?.getElementsByTagName("li")
        check(items != null && items.length > 0) { "Version $release has no changes in $changelog" }
        val lines = (0 until items.length).map {
            val text = items.item(it).textContent.trim().replace(Regex("\\s+"), " ")
            "<li>" + text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") + "</li>"
        }
        notes.get().asFile.writeText(lines.joinToString("\n", "<ul>\n", "\n</ul>\n"))
    }
}

tasks.wrapper {
    gradleVersion = "9.9.4"
}
