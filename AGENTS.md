# Instructions for coding agents

This project is an extension of eXist-db that creates charts with JFreeChart. It is a single XAR package, with a Java
module for XQuery and an example application. The package works with eXist-db 6.4 and newer, including 7. The
[documentation](README.md) describes the functions, options, chart types and data formats.

## Commands

The build needs Java 21 or newer.

```bash
# compile, run all tests with eXist-db 6 and 7, and create the XAR in build/libs/
./gradlew build

# one test class, with eXist-db 7 and with eXist-db 6
./gradlew test --tests '*ConfigurationTest'
./gradlew testExist6 --tests '*ConfigurationTest'

# update the lists of charts and options of the example application
java src/test/tools/UpdateExamples.java

# check the example application, in a running eXist-db that has the XAR installed
src/test/integration/check-app.sh http://localhost:8080/exist
```

`DatabaseNodesTest` runs with eXist-db 7 only. GitHub runs the build, the check of the example application with both
versions of eXist-db, and the linters.

## Structure

| Path | Contents |
| --- | --- |
| `src/main/java/.../jfreechart/JFreeCharting.java` | The XQuery functions `render` and `stream-render`, and their documentation |
| `src/main/java/.../jfreechart/config/` | `Configuration.java` reads and validates the options |
| `src/main/java/.../jfreechart/exist/` | Reads the maps and nodes of eXist-db; `ExistCompatibility.java` has the differences between the versions |
| `src/main/java/.../jfreechart/data/` | `DatasetBuilder.java` creates the datasets of JFreeChart |
| `src/main/java/.../jfreechart/chart/` | `JFreeChartFactory.java` creates the chart for a chart type, with a separate factory for some of the types |
| `src/main/java/.../jfreechart/style/` | Applies the options: `PlotStyle.java` for the plot and axes, `ChartStyle.java` for what many chart types have |
| `src/main/java/.../jfreechart/render/` | Writes a chart as PNG, JPG, SVG or compressed SVG |
| `src/main/xar-resources/` | The example application |
| `src/main/xar-resources/examples.xml` | The charts on the page of the example application: name, query, chart type and data |
| `src/main/xar-resources/options.xml` | The options of each chart type, with types and defaults, that the "Options" button of a chart shows |
| `src/main/xar/changelog.xml` | The changelog, which becomes a part of the package |
| `src/test/java/` | Unit tests |
| `src/test/integration/check-app.sh` | Test of the example application |
| `src/test/tools/UpdateExamples.java` | Updates `examples.xml` and `options.xml` |

## Rules

### Java

- The code in `src/main` must work with Java 8 and eXist-db 6.4; it is compiled against these. The tests use Java 21.
- eXist-db 6 and 7 are not binary compatible. Do not use the constants of `Type` or the methods of `DBBroker` directly,
  use `ExistCompatibility`.
- The packages depend on each other in one direction: `chart` uses `style` and `data`, `style` uses `data`, and these can
  use `config`. Only the XQuery functions use `exist` and `render`.
- Nothing is null, unless it is annotated with `@Nullable` of JSpecify.
- Read the nodes of eXist-db directly, do not serialize and parse these.
- Report wrong options and data as an XQuery error with a clear message. Limit everything that can use a lot of memory
  or time, see `RobustnessTest`.
- Never load a class, or open a file or URL, by a name from the configuration or data. Compare the name with a fixed list.
- Render the complete image before anything is written to the HTTP response.

### Tests

- The tests use JUnit 6: import `org.junit.jupiter`, never `org.junit.Test`. JUnit 4 is on the class path, because the
  database server for tests of eXist-db needs it, but its tests are not run and nothing reports this.
- Use a `@ParameterizedTest` instead of a loop, so that a failure has the name of the chart type, file or option.

### Dependencies

- All versions are in `gradle/libs.versions.toml`, the version of the package is in `gradle.properties`.
- Dependabot creates pull requests for new versions, see `.github/dependabot.yml`. It does not update Batik: after an update of
  `exist6` or `exist7`, set `batik-exist6` or `batik-exist7` to the version that this eXist-db ships with.
- Libraries that eXist-db provides, such as Batik, Commons IO and Log4j, are `compileOnly` and not in the XAR. Only the
  JAR of this project and the one of JFreeChart are bundled.

### Example application

- `controller.xql` has a list of what is available; all other paths and request parameters are rejected. Keep it strict:
  it must not be possible to read other documents of the database. Add each new kind of URL to `check-app.sh`, with
  attempts to misuse it.
- The text of a query can only be shown when the query is in `examples.xml`, a browser has no access to this list.
- Do not put the name or path of a document in a request parameter.
- The page must work with both versions of eXist-db, and scripts may only insert text as text, not as HTML.

### Update examples.xml and options.xml

Run this after a change of an example, a chart type, an option, or the version of JFreeChart. It needs Java 21 or newer, and
no build:

```bash
java src/test/tools/UpdateExamples.java
```

| File | The program writes | Write by hand |
| --- | --- | --- |
| `examples.xml` | query, chart type and data, from the files `examples/*-advanced.xq` | the name; the program suggests one for a new example |
| `options.xml` | the `<charts>` with the defaults, measured by `ChartOptionsTest` | the `<option>` with its name, type, limits and example |

- Do not edit what the program writes. Review the differences with `git diff`: an unexpected one can be a bug in the code, or
  a probe in `ChartOptionsTest` that does not show the effect, for example because the option needs another option or other
  data.
- When the program fails, read `build/reports/tests/test/index.html`. It does not add or remove an `<option>` or a probe.

Prompts that start this work:

- "Update examples.xml and options.xml as described in AGENTS.md, and explain each difference."
- "Add the option NAME, that does ..., as described in AGENTS.md under *Add an option*."
- "Add an example for the chart type NAME, as described in AGENTS.md under *Add a chart type*."

### Options of a chart

- `options.xml` must agree with what JFreeChart does. Do not guess which options a chart type has, or what the default is:
  `ChartOptionsTest` renders each chart type with and without each option. An option belongs to a chart type when the image
  changes, and a value is the default when the image stays the same.
- The test also fails on unexpected exceptions: a chart may only reject an option with an `IllegalArgumentException` or
  `XPathException` of this project, that has a clear message.
- The 3D chart types are for tests only. `JFreeChartFactory.verifyAvailable` rejects these for users; do not add them to the
  documentation, `options.xml` or the example application.
- Edit the name, type, limits and example of an `<option>` by hand, and keep the options sorted by name. An example is
  XQuery, and is only for an option without limits or fixed values; the test verifies these with `Configuration.java`.
- `tooltips` and `urls` have no charts, because these have no effect on images.

### Files

- New source files start with an SPDX header, with the current year. Copy it from a file of the same type. The text that
  describes the file is in the same comment, after an empty line; xqDoc comments (`(:~`) stay separate.
- Text files have LF as line ending, except Windows scripts.
- GitHub Actions are pinned to a commit, with the version as comment.

## Common changes

### Add an option

1. Read and validate it in `Configuration.java`, and apply it in the package `style`, or in `JFreeChartFactory.java`.
2. Describe it in `JFreeCharting.java` and in `README.md`. `ConfigurationTest` fails when one of these is missing.
3. Add it to `options.xml`, and a probe to `ChartOptionsTest`: a value that changes the image, and the possible defaults.
   Then [update options.xml](#update-examplesxml-and-optionsxml).
4. Add a test, and a line to the changelog.

### Add a chart type

1. Add it to `JFreeChartFactory.java`, and add a new data format to `DatasetBuilder.java` if it needs one.
2. Add it to the documentation in `JFreeCharting.java` and to the table of chart types in `README.md`.
3. Add an example: `examples/NAME-advanced.xq` with an image of 700 x 500, and its data in `examples/NAME.xml`. Use only
   lowercase letters and hyphens in the names.
4. [Update examples.xml and options.xml](#update-examplesxml-and-optionsxml), and check the name of the example.
5. Run `ExamplesTest`, that compares the list with the queries.
6. Add tests, and a line to the changelog.

## Releases

`README.md` describes how to make a release. Never create or push a tag, and never publish a release, unless you are asked
to do so: a published release is uploaded to the public repository of eXist-db.

## Before you finish

- Run `./gradlew build`. After a change in the example application, also run `check-app.sh`, if possible with both
  versions of eXist-db.
- Update `README.md` and the changelog when users notice the change.
- Say which checks you did not run.
