import org.existdb.plugin.PackageType.APPLICATION
import org.existdb.plugin.VersionedDependency
import org.existdb.plugin.existProcessor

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

// versions are defined in gradle/libs.versions.toml
dependencies {
    // provided by eXist-db
    compileOnly(libs.exist.core)
    compileOnly(libs.log4j.api)

    // when changing these, also check requiredJars below
    implementation(libs.jfreechart)
    implementation(libs.batik.svggen)
    implementation(libs.batik.dom)

    testImplementation(libs.exist.core)
    // for the embedded database server
    testImplementation(variantOf(libs.exist.core) { classifier("tests") })
    testImplementation(libs.junit)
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

    // JARs to bundle, next to the JAR of this project; other transitive dependencies are provided by eXist-db
    val batikVersion = libs.versions.batik.get()
    requiredJars = listOf(
        "jfreechart-${libs.versions.jfreechart.get()}.jar",
        "batik-svggen-$batikVersion.jar",
        "batik-dom-$batikVersion.jar",
        "batik-util-$batikVersion.jar",
        "batik-awt-util-$batikVersion.jar"
    )

    processorDependencies = listOf(VersionedDependency(existProcessor, "", libs.versions.exist.processor.min.get(), ""))
    packageDependencies = listOf(VersionedDependency("http://exist-db.org/html-templating", "", libs.versions.html.templating.min.get(), ""))
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
    options.encoding = "UTF-8"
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

tasks.test {
    // the tests render the example datasets
    inputs.dir("src/main/xar-resources/examples").withPathSensitivity(PathSensitivity.RELATIVE)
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

tasks.wrapper {
    gradleVersion = "9.9.4"
}
