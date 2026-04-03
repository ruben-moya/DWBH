import {isInView} from "../utils.js";
import {
    categoryLabelVisual,
    getDataSeriesColor,
    getNumberFormat,
    getStatsSeriesColor
} from "./charts-utils.js";
import {fetchChartData} from "./charts-utils.js";
import {getCountryName} from "./locations.js";

export class ChartController {
    constructor(chartSelector) {
        this.chartSelector = chartSelector;
        this.mobileBreakpoint = 768;
        this.translations = {
            mean: window.translations?.mean || "Mean",
            median: window.translations?.median || "Median",
            percentile90: window.translations?.percentile90 || "90th Percentile",
            iconDownload: window.translations?.iconDownload || "Download icon",
            errorLoadingData: window.translations?.errorLoadingData || "Error loading data, please reload the page",
            sourceLabel: window.translations?.sourceLabel || "Source:",
            notesLabel: window.translations?.notesLabel || "Notes:",
        };
        this.locale = window.locale || "en";
        this.measure = this.createMeasurementElement();
    }

    get charts() {
        return Array.from(document.querySelectorAll(this.chartSelector));
    }

    applyFilters(primaryLocation, dataSourceFilter) {
        for (const chart of this.charts) {
            this.apply(chart, primaryLocation, dataSourceFilter);
        }
    }

    resetAll() {
        for (const chart of this.charts) {
            this.reset(chart);
        }
    }

    apply(chartElement, primaryLocation, dataSourceFilter) {
        const $chartElement = $(chartElement.querySelector('.chart-visual'));
        $chartElement.data("highlightCategory", primaryLocation);
        const chart = $chartElement.data("kendoChart");
        if (!chart) {
            return;
        }

        chart.dataSource.filter({
            logic: "or",
            filters: dataSourceFilter,
        });

        chart.refresh();
    }

    reset(chartElement) {
        const $chartElement = $(chartElement.querySelector('.chart-visual'));
        $chartElement.data("highlightCategory", null);
        const chart = $chartElement.data("kendoChart");
        if (!chart) {
            return;
        }

        chart.dataSource.filter([]);
        chart.refresh();
    }

    renderChartsInView(primaryLocation, dataSourceFilters = []) {
        for (const chartElement of this.charts) {
            if (isInView(chartElement)) {
                this.renderChart(chartElement, primaryLocation, dataSourceFilters);
            }
        }
    }

    renderChart(gcChartContainer, primaryLocation, dataSourceFilters = []) {
        if (this.getChartElement(gcChartContainer)) {
            return;
        }
        const $chartElement = $(gcChartContainer.appendChild(this.createChartElement()));
        $chartElement.data("highlightCategory", primaryLocation);
        const seriesMatchList = this.getSeriesMatchList(gcChartContainer);
        const chartType = gcChartContainer.getAttribute("data-chart-type") || "column";
        const chartTitle = gcChartContainer.getAttribute("data-chart-title");
        const chartSubtitle = gcChartContainer.getAttribute("data-chart-subtitle");
        const chartSource = gcChartContainer.getAttribute("data-chart-source");
        const chartNotes = gcChartContainer.getAttribute("data-chart-notes");
        const stackName = gcChartContainer.getAttribute("data-chart-stack");
        const minValue = this.parseAttributeValueAsFloat(gcChartContainer.getAttribute("data-chart-min-value"));
        const maxValue = this.parseAttributeValueAsFloat(gcChartContainer.getAttribute("data-chart-max-value"));
        const precision = this.parseAttributeValueAsInt(gcChartContainer.getAttribute("data-chart-precision"));
        const valueAxisCrossingValue = this.parseAttributeValueAsFloat(gcChartContainer.getAttribute("data-chart-y-axis-crossing-value"));

        if (seriesMatchList.length === 0) {
            return;
        }
        const showStats = seriesMatchList.length === 1;
        const chartHeader = this.createChartHeader(chartTitle, chartSubtitle);
        chartHeader.append(this.createChartDataDownloadButton(gcChartContainer, chartTitle, chartSubtitle));
        gcChartContainer.prepend(chartHeader);
        gcChartContainer.append(this.createChartFooter(chartSource, chartNotes));
        const config = this.chartConfig(gcChartContainer, $chartElement, seriesMatchList, dataSourceFilters, chartType, showStats, stackName, minValue, maxValue, precision, valueAxisCrossingValue);
        $chartElement.kendoChart(
            this.isMobile() ? this.adaptConfigForMobile(config) : config
        );
        gcChartContainer.classList.add("gc-chart--initialized");
    }

    isMobile() {
        return window.innerWidth < this.mobileBreakpoint;
    }

    getChartElement(element) {
        return element.querySelector(".chart-visual");
    }

    createChartHeader(title, subtitle) {
        const header = document.createElement("div");
        header.classList.add("chart-header");
        header.innerHTML = `<div class="chart-header-left"><p class="chart__title">${title}</p><p class="chart__subtitle">${subtitle}</p><div class="chart__error"></div></div>`;

        return header;
    }

    createChartFooter(source, notes) {
        const footer = document.createElement("div");
        footer.classList.add("chart-footer");
        footer.innerHTML = `<div class="chart__source"><span class="source-label">${this.translations.sourceLabel}</span> ${source || ''}</div><div class="chart__notes"><span class="notes-label">${this.translations.notesLabel}</span> ${notes || ''}</div>`;

        return footer
    }

    createChartDataDownloadButton(gcChartContainer, title, subtitle) {
        const downloadButton = document.createElement("button");
        downloadButton.classList.add("chart__download-button");
        downloadButton.innerHTML = `<img src="/images/icon-download.svg" alt="${this.translations.iconDownload}" width="24" height="24">`;
        downloadButton.tabIndex = 0;
        downloadButton.addEventListener("click", this.downloadHandler.bind(this, gcChartContainer, title, subtitle));
        return downloadButton;
    }

    async downloadHandler(gcChartContainer, title, subtitle) {
        const seriesMatchList = this.getSeriesMatchList(gcChartContainer);
        try {
            const data = await this.getDataForSeries(seriesMatchList);
            const csv = this.jsonToCsv(data);
            const blob = new Blob([csv], {type: "text/csv"});
            const url = URL.createObjectURL(blob);
            const a = document.createElement("a");
            a.href = url;
            a.download = `${title} - ${subtitle} Data.csv`;
            a.click();
            URL.revokeObjectURL(url);
        } catch (error) {
            this.dataSourceError(gcChartContainer, error);
        }
    }

    createChartElement() {
        const chartElement = document.createElement("div");
        chartElement.classList.add("chart-visual");
        return chartElement;
    }

    getSeriesMatchList(element) {
        const maxSeriesCount = 6;
        const seriesMatchList = [];
        for (let i = 1; i <= maxSeriesCount; i++) {
            const seriesMatch = element.getAttribute(`data-chart-series-${i}`);
            const seriesName = element.getAttribute(`data-chart-series-${i}-name`);
            if (seriesMatch) {
                seriesMatchList.push({match: JSON.parse(seriesMatch), name: seriesName});
            }
        }
        return seriesMatchList;
    }

    adaptConfigForMobile(config) {
        config.chartArea.height = "800";
        config.seriesDefaults.type = "bar";
        config.categoryAxis.labels.rotation = 0;
        config.valueAxis.labels.rotation = 0;
        return config;
    }

    chartConfig(
        chartContainer,
        $chartElement,
        seriesMatchList = [],
        dataSourceFilters,
        type = "column",
        stats = false,
        stackName,
        minValue,
        maxValue,
        precision,
        valueAxisCrossingValue
    ) {
        if (seriesMatchList.length === 0) {
            return {};
        }

        const valueAxisFormat = getNumberFormat(seriesMatchList[0].match.UNIT, precision, false);
        const tooltipFormat = getNumberFormat(seriesMatchList[0].match.UNIT, precision, true);
        const chartAreaWidth = $chartElement.width();
        const config = {
            paneDefaults: {
                margin: {
                    top: 0
                }
            },
            chartArea: {
                width: chartAreaWidth,
                height: type === "column" ? 400 : 800,
                margin: {
                    top: 0
                }
            },
            legend: {
                visible: true,
                position: "top",
                orientation: "vertical",
                align: "start",
                labels: {
                    template: (e) => {
                        return this.splitText(e.text, chartAreaWidth - 60);
                    }
                }
            },
            plotArea: {
                margin: {
                    top: 0,
                },
            },
            seriesDefaults: {
                type,
            },
            valueAxis: {
                min: minValue,
                max: maxValue,
                narrowRange: true,
                line: {
                    visible: false,
                },
                labels: {
                    format: valueAxisFormat,
                },
            },
            categoryAxis: {
                line: {
                    visible: true,
                    color: '#101D40',
                },
                labels: {
                    rotation: type === 'column' ? -45 : 0,
                    visual: (e) => categoryLabelVisual(e, $chartElement),
                    template: (e) => {
                        return getCountryName(e.value, this.locale);
                    },
                },
                majorGridLines: {
                    visible: false,
                },
            },
            tooltip: {
                visible: true,
                format: tooltipFormat,
                template: (e) => {
                    return `${getCountryName(e.category, this.locale)}: ${kendo.format(tooltipFormat, e.value)}`;
                }
            },
            dataSource: this.createSeriesDataSource(
                seriesMatchList,
                dataSourceFilters,
                () => kendo.ui.progress($chartElement, true),
                () => kendo.ui.progress($chartElement, false),
                (error) => {
                    kendo.ui.progress($chartElement, false);
                    this.dataSourceError(chartContainer, error);
                }
            ),
            series: seriesMatchList.map((series, index) => {
                return {
                    stack: stackName,
                    color: getDataSeriesColor(index),
                    name: series.name,
                    field: `observationValue_${index}`,
                    categoryField: "locationId",
                    visual: this.seriesVisual,
                };
            }),
        };
        if (["PC", "PC_P"].includes(seriesMatchList[0].match.UNIT) && maxValue === undefined) {
            config.valueAxis.max = 100;
        }

        if (valueAxisCrossingValue !== undefined) {
            config.valueAxis.axisCrossingValue = [valueAxisCrossingValue];
            config.categoryAxis.labels.position = "start";
        }

        if (stats) {
            config.series.push(
                {
                    name: this.translations.mean,
                    color: getStatsSeriesColor(0),
                    markers: {
                        size: 0,
                    },
                    dashType: "dash",
                    type: "line",
                    field: `mean_0`,
                    categoryField: "locationId",
                },
                {
                    name: this.translations.median,
                    color: getStatsSeriesColor(1),
                    markers: {
                        size: 0,
                    },
                    dashType: "dot",
                    type: "line",
                    field: `median_0`,
                    categoryField: "locationId",
                }
            );
        }

        return config;
    }

    dataSourceError(chartContainer, error) {
        console.error(`Error when loading data: ${error.xhr?.message || error.message}`);
        chartContainer.querySelector(".chart__error").textContent = this.translations.errorLoadingData;
        chartContainer.setAttribute("data-has-error", true);
    }

    seriesVisual(e) {
        const color = e.options.color;
        const highlightColor = "#10ff50";
        const $chartElement = $(e.sender.element);
        const shouldHighlight = e.category === $chartElement.data("highlightCategory");

        return new kendo.drawing.Path({
            fill: {
                color: color,
            },
            stroke: shouldHighlight
                ? {
                    color: highlightColor,
                    width: 3,
                }
                : null,
        })
            .moveTo(e.rect.origin.x, e.rect.origin.y)
            .lineTo(e.rect.origin.x + e.rect.size.width, e.rect.origin.y)
            .lineTo(e.rect.origin.x + e.rect.size.width, e.rect.origin.y + e.rect.size.height)
            .lineTo(e.rect.origin.x, e.rect.origin.y + e.rect.size.height)
            .close();
    }

    createSeriesDataSource(seriesMatchList, dataSourceFilters, onRequestStart, onRequestEnd, onRequestError) {
        const dataSouce = new kendo.data.DataSource({
            transport: {
                read: (options) => {
                    this.getDataForSeries(seriesMatchList).then((data) => {
                        options.success(data);
                    }).catch((error) => {
                        options.error(error);
                    });
                },
            },
            requestStart: onRequestStart,
            requestEnd: onRequestEnd,
            error: onRequestError,
            filter: {logic: "or", filters: dataSourceFilters},
        });
        return dataSouce;
    }

    async getDataForSeries(seriesMatchList) {
        const seriesList = [];
        for (const seriesMatch of seriesMatchList) {
            const series = await fetchChartData(seriesMatch.match);
            series.name = seriesMatch.name;
            seriesList.push(series);
            if (series.items.length === 0) {
                console.warn(`No data for ${series.name}`, seriesMatch.match);
            }
        }
        const firstSeries = seriesList[0];
        const dataSourceItems = firstSeries.items.map((baseItem) => {
            const item = {locationId: baseItem.locationId};
            seriesList.forEach((series, index) => {
                const seriesItem = series.items.find((item) => item.locationId === baseItem.locationId);
                item[`observationValue_${index}`] = seriesItem ? seriesItem.observationValue : null;
                item[`mean_${index}`] = series.stats.mean;
                item[`median_${index}`] = series.stats.median;
                item[`percentile90_${index}`] = series.stats.percentile90;
            });
            return item;
        });
        return dataSourceItems;
    }

    jsonToCsv(jsonArray) {
        const keys = Object.keys(jsonArray[0]);
        const csvRows = [];

        // Add header row
        csvRows.push(keys.join(','));

        // Add data rows
        for (const obj of jsonArray) {
            const values = keys.map(key => obj[key]);
            csvRows.push(values.join(','));
        }

        return csvRows.join('\n');
    }

    splitText(text, maxWidth) {
        const words = text.split(' ');
        const lines = [];
        let currentLine = words[0];

        for (let i = 1; i < words.length; i++) {
            const word = words[i];
            this.measure.innerText = currentLine + ' ' + word;
            if (this.measure.offsetWidth <= maxWidth) {
                currentLine += ' ' + word;
            } else {
                lines.push(currentLine);
                currentLine = word;
            }
        }
        lines.push(currentLine);
        return lines.join('\n');
    }

    createMeasurementElement() {
        const measure = document.createElement('div');
        measure.id = 'measure';
        measure.style.visibility = 'hidden';
        measure.style.whiteSpace = 'nowrap';
        measure.style.position = 'absolute';
        measure.style.top = '-9999px';
        measure.style.left = '-9999px';
        measure.style.font = '400 14px "Noto Sans", sans-serif';
        document.body.appendChild(measure);
        return measure
    }

    parseAttributeValueAsFloat(attributeValue) {
        if (!attributeValue) {
            return undefined;
        }
        const parsedValue = parseFloat(attributeValue);

        return isNaN(parsedValue) ? undefined : parsedValue;
    }

    parseAttributeValueAsInt(attributeValue) {
        if (!attributeValue) {
            return undefined;
        }
        const parsedValue = parseInt(attributeValue);

        return isNaN(parsedValue) ? undefined : parsedValue;
    }
}

