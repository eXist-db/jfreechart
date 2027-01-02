# JFreeChart extension

[![Java CI with Gradle](https://github.com/eXist-db/jfreechart/actions/workflows/gradle.yml/badge.svg?branch=develop)](https://github.com/eXist-db/jfreechart/actions/workflows/gradle.yml)
[![Java 8+](https://img.shields.io/badge/java-8%2B-blue.svg)](http://java.oracle.com)
[![License](https://img.shields.io/badge/license-LGPL%202.1-blue.svg)](https://www.gnu.org/licenses/lgpl-2.1.html)
[![Codacy Badge](https://api.codacy.com/project/badge/Grade/23edb120de61468e8675acc868de5074)](https://app.codacy.com/app/dannes/jfreechart?utm_source=github.com&utm_medium=referral&utm_content=eXist-db/jfreechart&utm_campaign=Badge_Grade_Dashboard)

This XAR extension provides [JFreeChart](http://www.jfree.org/jfreechart/) functionality for eXist-db.

The XAR file is shipped with [JFreeChart](http://www.jfree.org/jfreechart/) version *1.5*. For SVG
images it uses the Apache [Batik SVG Toolkit](https://xmlgraphics.apache.org/batik/) that is part of eXist-db.

Installable XAR files are available on the [releases](../../releases) page or via the eXist-db public repository.

## Documentation
Some documentation can be found on the wiki of the [JFreeChart extension](https://github.com/eXist-db/jfreechart/wiki).

### Configuration
The functions `jfreechart:render` and `jfreechart:stream-render` have three parameters: the chart type, a map with the
configuration, and the data.

```xquery
import module namespace jfreechart = "http://exist-db.org/xquery/jfreechart";

let $config := map {
    "title": "Sales",
    "width": 700,
    "height": 500,
    "legend": true(),
    "seriesColors": ("orange", "blue")
}
return
    jfreechart:stream-render("BarChart", $config, doc("salesdata.xml"))
```

- An option without a value, `()`, has its default value. An option that a chart type does not use is ignored.
- The `sectionColors` of a pie are a map: `"sectionColors": map { "Java": "orange", "Python": "blue" }`.
- The default `imageType` is `svgz`, the others are `svg`, `png` and `jpg`.
- The configuration can also be read from a JSON document: `json-doc("/db/config.json")`.

#### SVG document

The function `jfreechart:convert` has the same parameters, and returns the chart as an SVG document instead of an image. A
query can change this document, store it, or use it in an HTML page:

```xquery
<div>{ jfreechart:convert("BarChart", $config, doc("salesdata.xml")) }</div>
```

It can be used without an HTTP request too, for example in a scheduled job. The option `imageType` has no effect.

The ids in the document have a prefix, because several charts in one HTML page must not have the same ids. The option
`svgIdPrefix` sets how this prefix is created:

| `svgIdPrefix` | Example of an id | Description |
| --- | --- | --- |
| `content` (default) | `chart-3f9a2c1b-clipPath1` | calculated from the chart: the same data and options give the same document |
| `random` | `chart-9d04e7f2-clipPath1` | different each time |
| another text, such as `myImage` | `myImage-clipPath1` | at most 50 letters (a-z), digits, hyphens and underscores, that start with a letter; use another one for each chart in a page |

#### XML configuration of older versions

Before version 0.6 the configuration was an XML structure. To convert an existing one, that has no combined charts:

```xquery
map:merge($xml/* ! map:entry(local-name(.), string(.)))
```

#### Options

The example application has a button for each chart that shows which of these options the chart type uses, with their type,
an example or the possible values, and the default.

**Image and texts**

| Option | Description |
| --- | --- |
| `imageType` | `svgz` (default), `svg`, `png` or `jpg` |
| `svgIdPrefix` | prefix for the ids of an [SVG document](#svg-document): `content` (default), `random`, or your own text such as `myImage`; no effect on images |
| `width` `height` | size of the image in pixels, default 400 x 300; at most 10000 each, and 25 million pixels for `png` and `jpg` |
| `title` `subtitle` | texts above the chart |
| `fontFamily` | font for all texts, for example `Serif` |
| `titleFontSize` `labelFontSize` `tickLabelFontSize` `legendFontSize` `itemLabelFontSize` | font sizes; `labelFontSize` is for the labels of the axes and of a pie |
| `titleColor` `textColor` | color of the title, and of all texts |

**Chart**

| Option | Description |
| --- | --- |
| `orientation` | `Horizontal` (default) or `Vertical` |
| `legend` `legendPosition` | show a legend; `top`, `bottom` (default), `left` or `right` |
| `chartBackgroundColor` `plotBackgroundColor` | `plotBackgroundColor` can be `"null"` |
| `padding` | space around the chart in pixels |
| `borderVisible` `borderColor` | line around the image |
| `outlineVisible` `outlineColor` | line around the plot |
| `foregroundAlpha` | 0 (transparent) to 1 |
| `charts` | see [combined charts](#combined-charts) |
| `tooltips` `urls` | no effect on images |

**Labels of the axes**

| Option | Description |
| --- | --- |
| `categoryAxisLabel` `valueAxisLabel` | charts with categories |
| `timeAxisLabel` `valueAxisLabel` | charts with dates |
| `domainAxisLabel` `rangeAxisLabel` | charts with X and Y values |

**Axes: *domain* is the axis with the categories, dates or X values, *range* is the axis with the values**

| Option | Description |
| --- | --- |
| `categoryAxisColor` `timeAxisColor` `valueAxisColor` `domainAxisColor` `rangeAxisColor` | color of the label |
| `domainAxisVisible` `rangeAxisVisible` | hide an axis |
| `domainInverted` `rangeInverted` | from high to low |
| `domainLogarithmic` `rangeLogarithmic` | logarithmic scale |
| `domainLowerBound` `domainUpperBound` `rangeLowerBound` `rangeUpperBound` | first and last number of the axis |
| `timeLowerBound` `timeUpperBound` | first and last `xs:date` or `xs:dateTime` of the axis |
| `domainLowerMargin` `domainUpperMargin` `rangeLowerMargin` `rangeUpperMargin` | space before and after the values, 0.05 is 5% |
| `domainAutoRangeIncludesZero` `rangeAutoRangeIncludesZero` | start at zero, default `true()` |
| `domainTickUnit` `rangeTickUnit` | distance between the numbers on the axis |
| `domainIntegerTickUnits` `rangeIntegerTickUnits` | only whole numbers |
| `domainNumberFormat` `rangeNumberFormat` | for example `#,##0.00`, `0%` or `€ 0` |
| `dateFormat` `timeZone` | for example `d MMM yyyy`; default `UTC` |
| `domainVerticalTickLabels` | rotate the numbers or dates |
| `categoryLabelPositions` | rotate the categories: `UP_45`, `UP_90`, `DOWN_45` or `DOWN_90` |
| `domainGridlinesVisible` `rangeGridlinesVisible` `gridlineColor` | |
| `domainZeroBaselineVisible` `rangeZeroBaselineVisible` | line at zero |
| `domainMarkers` `rangeMarkers` | lines and areas for special values, see below |
| `useDomainNumberAxis` `useDomainSymbolAxis` `useRangeSymbolAxis` `domainGridbandsVisible` `rangeGridbandsVisible` | axis with the names of the series, with bands |
| `domainCyclePeriod` | for the CyclicXYLineChart |

**Series**

| Option | Description |
| --- | --- |
| `seriesColors` | names or hexadecimal values, for example `("orange", "1E90FF")` |
| `lineWidth` `lineStyles` | `lineStyles` has a value for each series: `solid`, `dashed` or `dotted` |
| `linesVisible` `shapesVisible` | show the lines and the points of line charts |
| `onlyShape` | points instead of lines or bars, for charts with categories |
| `itemLabelsVisible` `itemLabelFormat` `itemLabelNumberFormat` | show the values; the default format is `{2}`, with `{0}` for the series, `{1}` for the category or X, and `{2}` for the value |
| `categoryItemLabelGeneratorClass` `categoryItemLabelGeneratorParameter` `categoryItemLabelGeneratorNumberFormat` | the same, with a label generator of JFreeChart; the class must be `StandardCategoryItemLabelGenerator` or `IntervalCategoryItemLabelGenerator`, the package name is optional |
| `barWidth` | width of the bars for X values, as part of the distance between these: 0.01 to 1 |
| `barMargin` `categoryMargin` `maximumBarWidth` | space between the bars, space between the categories, and largest width: 0 to 1 |
| `barOutlinesVisible` | |
| `stackedAsPercentages` | for the StackedBarChart, StackedAreaChart and StackedXYBarChart |
| `useYInterval` | bars from the low to the high value |
| `dotWidth` `dotHeight` | size of the points of a ScatterPlot, 1 to 1000 |
| `histogramBins` | number of bars of a Histogram, 1 to 10000, default 10 |

**Pies**

| Option | Description |
| --- | --- |
| `sectionColors` | `map { "Java": "orange" }`, for a MultiplePieChart a list of colors |
| `sectionColorsDelimiter` | for `sectionColors` as one text, default `,` |
| `pieLabelsVisible` `pieSectionLabel` | `{0}` is the name, `{1}` the value and `{2}` the percentage |
| `pieSectionNumberFormat` `pieSectionPercentFormat` | formats for the label |
| `pieExplodedSections` | `map { "Java": 0.2 }`, moves a section away from the center |
| `pieStartAngle` | default 90, the top |
| `pieSectionOutlinesVisible` `pieShadowColor` | `pieShadowColor` can be `"null"` |
| `ringSectionDepth` | width of the ring: 0 to 1, default 0.2 |
| `tableOrder` | a pie for each `Column` (default) or `Row` of a MultiplePieChart |

Markers are a line for a value, or an area between two values:

```xquery
"rangeMarkers": (
    map { "value": 60, "label": "Target", "color": "red" },
    map { "from": 20, "to": 40, "label": "Normal", "color": "green" }
)
```

### Chart types

| Data | Contents of an `<Item>` | Chart types |
| --- | --- | --- |
| `CategoryDataset` | `Key` `Value` | AreaChart, BarChart, CategoryStepChart, GroupedStackedBarChart (needs `<Series name="..." group="...">`), LayeredBarChart, LevelChart, LineChart, MinMaxChart, MultiplePieChart, SpiderWebChart, StackedAreaChart, StackedBarChart, WaterfallChart |
| `PieDataset` ¹ | `Key` `Value` | PieChart, RingChart |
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

### Combined charts
A `CombinedDataset` has a dataset for each of the charts. For these charts, except the PieComparisonChart, the
configuration has `"charts"` with a map for each of the datasets, in the same order:

```xquery
map {
    "title": "Price and volume",
    "charts": (
        map { "type": "CandlestickChart", "weight": 3, "valueAxisLabel": "Price" },
        map { "type": "TimeSeriesBarChart", "valueAxisLabel": "Volume" }
    )
}
```

- CombinedDomainChart: the charts are above each other, `weight` is the relative size.
- CombinedRangeChart: the charts are next to each other, `weight` is the relative size.
- The combined chart itself has the options for the image, the texts and the legend. The other options are for each of the charts.
- OverlayChart: the charts are on top of each other. Each one has its own range axis, unless it has
  `"sharedRangeAxis": true()`.

The [example application](src/main/xar-resources/examples) has queries and data for all of the chart types.

## Requirements
- To build: Java 21 or newer (Gradle is provided by the included wrapper).
- Git.
- for XAR version 0.6 and newer: eXist-db v6.4 or newer, including v7, with the Java version that eXist-db needs (for XAR
  version 0.5: eXist-db v4.6).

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

The code is compiled for Java 8 and eXist-db 6.4, and tested with eXist-db 6.4 and 7. `ExistCompatibility.java` has the
differences between these: do not use the constants of `Type`, or methods of `DBBroker`, directly.

To update the lists of charts and options of the example application, after a change of an example, chart type or option:

```bash
java src/test/tools/UpdateExamples.java
```

To check the example application of an installed package in a running eXist-db:

```bash
src/test/integration/check-app.sh http://localhost:8080/exist
```
