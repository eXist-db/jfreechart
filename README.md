# JFreeChart extension

[![Java CI with Gradle](https://github.com/eXist-db/jfreechart/actions/workflows/gradle.yml/badge.svg?branch=develop)](https://github.com/eXist-db/jfreechart/actions/workflows/gradle.yml)
[![Java 21](https://img.shields.io/badge/java-21-blue.svg)](http://java.oracle.com)
[![License](https://img.shields.io/badge/license-LGPL%202.1-blue.svg)](https://www.gnu.org/licenses/lgpl-2.1.html)
[![Codacy Badge](https://api.codacy.com/project/badge/Grade/23edb120de61468e8675acc868de5074)](https://app.codacy.com/app/dannes/jfreechart?utm_source=github.com&utm_medium=referral&utm_content=eXist-db/jfreechart&utm_campaign=Badge_Grade_Dashboard)

This XAR extension provides [JFreeChart](http://www.jfree.org/jfreechart/) functionality for eXist-db.

The XAR file is shipped with [JFreeChart](http://www.jfree.org/jfreechart/) version *1.5* and
Apache [Batik SVG Toolkit](https://xmlgraphics.apache.org/batik/) version *1.20*.

Installable XAR files are available on the [releases](../../releases) page or via the eXist-db public repository.

## Documentation
Some documentation can be found on the wiki of the [JFreeChart extension](https://github.com/eXist-db/jfreechart/wiki).

## Requirements
- Java 21 or newer (Gradle is provided by the included wrapper)
- Git.
- for XAR version 0.6 and newer: eXist-db v7.0 or newer (for XAR version 0.5: eXist-db v4.6).

## Contributions
Contributions are welcome via [Pull requests](../../pulls); bugreports, ideas and suggestions can be
filed using the [Issues](../../issues) page.


## Build
If you want to create an EXPath Package for the app, you can run:

```bash
./gradlew clean build
```

There will be a `.xar` file in the `build/libs/` sub-folder.

The package is assembled by the [Gradle XAR Plugin](https://github.com/eXist-db/gradle-xar-plugin), configured in
`build.gradle.kts`. The version is set in `gradle.properties`, the dependency versions in
`gradle/libs.versions.toml`, and the changelog is in `src/main/xar/changelog.xml`.

To check the example application of an installed package in a running eXist-db:

```bash
src/test/integration/check-app.sh http://localhost:8080/exist
```
