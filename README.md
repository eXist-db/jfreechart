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

### Chart types

| Data | Contents of an `<Item>` | Chart types |
| --- | --- | --- |
| `CategoryDataset` | `Key` `Value` | AreaChart, BarChart, CategoryStepChart, GroupedStackedBarChart (needs `<Series name="..." group="...">`), LayeredBarChart, LevelChart, LineChart, MinMaxChart, MultiplePieChart, MultiplePieChart3D, SpiderWebChart, StackedAreaChart, StackedBarChart, WaterfallChart |
| `PieDataset` ¹ | `Key` `Value` | PieChart, PieChart3D, RingChart |
| `XYDataset` | `X` `Y` | ClusteredXYBarChart, CyclicXYLineChart, FastScatterPlot, PolarChart, SamplingXYLineChart, ScatterPlot, StackedXYAreaChart, StackedXYBarChart, XYAreaChart, XYBarChart, XYBezierChart, XYDifferenceChart, XYLineChart, XYSplineChart, XYStepAreaChart, XYStepChart |
| `XYDataset` | `X` (date ²) `Y` | TimeSeriesBarChart, TimeSeriesChart |
| `XYZDataset` | `X` `Y` `Z` | BubbleChart, ColorScatterPlot, HeatMapChart, WaferMapChart |
| `YIntervalDataset` | `X` `Y` `YLow` `YHigh` | DeviationChart, DeviationStepChart, XYErrorChart, XYIntervalBarChart |
| `StatisticalDataset` | `Key` `Value` `Deviation` | StatisticalBarChart, StatisticalLineChart |
| `IntervalDataset` | `Key` `Low` `High` | IntervalBarChart |
| `OHLCDataset` | `X` (date ²) `Open` `High` `Low` `Close` `Volume` (optional) | CandlestickChart, HighLowChart |
| `WindDataset` | `X` (date ²) `Direction` (hour of the clock) `Force` | WindPlot |
| `TaskDataset` | `Key` `Start` (date ²) `End` (date ²) `PercentComplete` (optional) | GanttChart |
| `BoxAndWhiskerDataset` | `Key` and one or more `Value` | BoxAndWhiskerChart, CategoryScatterPlot |
| `BoxAndWhiskerXYDataset` | `X` (date ²) and one or more `Value` | XYBoxAndWhiskerChart |
| `VectorDataset` | `X` `Y` `DeltaX` `DeltaY` | VectorPlot |
| `HistogramDataset` | no items, the `Series` have one or more `Value` | Histogram |
| `FlowDataset` ¹ | `Stage` (default 0) `Source` `Destination` `Value` | FlowChart |
| `ValueDataset` | no series and items, only one `Value` | CompassChart, DialChart, MeterChart, ThermometerChart |
| `CombinedDataset` | contains the other datasets | CombinedDomainChart, CombinedRangeChart, OverlayChart, PieComparisonChart |

The items are grouped in `<Series name="...">` elements, except where noted.

¹ The items are not in a `Series`.<br/>
² A `xs:dateTime` or `xs:date`.

A `CombinedDataset` has a dataset for each of the charts. For these charts, except the PieComparisonChart, the
configuration has a `<chart>` for each of the datasets, in the same order:

```xml
<configuration>
    <title>Price and volume</title>
    <chart type="CandlestickChart" weight="3">
        <valueAxisLabel>Price</valueAxisLabel>
    </chart>
    <chart type="TimeSeriesBarChart">
        <valueAxisLabel>Volume</valueAxisLabel>
    </chart>
</configuration>
```

- CombinedDomainChart: the charts are above each other, `weight` is the relative size.
- CombinedRangeChart: the charts are next to each other, `weight` is the relative size.
- OverlayChart: the charts are on top of each other. Each one has its own range axis, unless it has
  `sharedRangeAxis="true"`.

The [example application](src/main/xar-resources/examples) has queries and data for all of the chart types, except the 3D variants.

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
