import {fetchChartData} from "../data/charts-utils.js";
import {stylesheet} from "../utils.js";
import {getCountryName} from "../data/locations.js";

export class IndicatorVisualizationElement extends HTMLElement {
    constructor() {
        super();
        this.attachShadow({mode: "open"});
        this.numberFormat = new Intl.NumberFormat("en-US", {maximumFractionDigits: 2});
        this.primaryLocationValue = null;
        this.hasError = false;
        this.errorMessage = null;
        this.referenceLocationsValue = [];
        this.indicator = null;
        this.dataQuery = null;
        this.stylesheetUrl = null;
        this.cssClasses = null;
        this.isInitialized = false;
        this.domNodes = {
            primaryLocation: null,
            referenceLocations: null,
            indicator: null,
            indicatorVisualization: null,
            median: null,
            mean: null,
            min: null,
            max: null,
        };
        this.data = [];
        this.stats = {
            median: null,
            mean: null,
            min: null,
            max: null,
            range: null,
        };
        this.translations = {
            median: window.translations?.median || "Median",
            mean: window.translations?.mean || "Mean",
            min: window.translations?.min || "Min",
            max: window.translations?.max || "Max",
            noData: window.translations?.noData || "No data available",
            errorLoadingData: window.translations?.errorLoadingData || "Error loading data, please reload the page",
        }
        this.locale = window.locale || "en";
        this.buildVersion = window.buildVersion || "unknown";
    }

    connectedCallback() {
        this.readAttributes();
        this.attachHandlers();
        this.render();
    }

    set primaryLocation(value) {
        this.primaryLocationValue = value;
        this.update();
    }

    set referenceLocations(value) {
        this.referenceLocationsValue = value;
        this.update();
    }

    get primaryLocation() {
        return this.primaryLocationValue;
    }

    get referenceLocations() {
        return this.referenceLocationsValue;
    }

    update() {
        this.updatePrimaryLocation();
        this.updateReferenceLocations();
        this.updateIndicator();
        this.updateMedian();
        this.updateMean();
        this.updateMin();
        this.updateMax();
        this.updateQueryInfo();
        this.updateErrorMessages();
    }

    updateErrorMessages() {
        if (this.hasError) {
            console.error(`Error when loading data: ${this.errorMessage}`);
        }
        this.domNodes.errorMessage.textContent = this.translations.errorLoadingData;
        this.domNodes.errorMessage.style.display = this.hasError ? "flex" : "none";
    }

    updatePrimaryLocation() {
        const observationValue = this.data.find((item) => item.locationId === this.primaryLocationValue)?.observationValue;
        const hasValue = observationValue !== undefined;
        this.domNodes.primaryLocation.setAttribute("data-has-value", hasValue);
        this.domNodes.primaryLocation.setAttribute("data-value", hasValue ? observationValue : "");
        this.domNodes.primaryLocation.style.width = hasValue ? `${this.normalizeValue(observationValue)}%` : undefined;

        this.domNodes.primaryLocation.setAttribute(
            "data-text",
            this.primaryLocationValue
                ? `${getCountryName(this.primaryLocationValue, this.locale)}: ${
                    observationValue ? this.numberFormat.format(observationValue) : this.translations.noData
                }`
                : ""
        );
    }

    updateReferenceLocations() {
        this.domNodes.referenceLocations.innerHTML = "";
        const referenceLocationElements = this.referenceLocationsValue.map((location) => {
            const observationValue = this.data.find((item) => item.locationId === location)?.observationValue;
            const element = document.createElement("div");
            element.classList.add("reference-location");
            const hasValue = observationValue !== undefined;
            element.setAttribute("data-has-value", hasValue);
            element.setAttribute("data-value", hasValue ? observationValue : "");
            element.style.left = hasValue ? `${this.normalizeValue(observationValue)}%` : undefined;
            element.setAttribute(
                "data-text",
                `${getCountryName(location, this.locale)}: ${observationValue ? this.numberFormat.format(observationValue) : this.translations.noData}`
            );
            return element;
        });

        this.domNodes.referenceLocations.append(...referenceLocationElements);
    }

    updateIndicator() {
        this.domNodes.indicator.setAttribute("data-value", this.indicator);
        this.domNodes.indicator.textContent = this.indicator ? `${this.indicator}` : "";
    }

    updateMedian() {
        this.domNodes.median.setAttribute("data-value", this.numberFormat.format(this.stats.median));
        this.domNodes.median.style.left = `${this.normalizeValue(this.stats.median)}%`;
        this.domNodes.median.setAttribute("data-range", this.numberFormat.format(this.stats.range));
        this.domNodes.median.setAttribute("data-text", `${this.translations.median}: ${this.numberFormat.format(this.stats.median)}`);
    }

    updateMean() {
        this.domNodes.mean.setAttribute("data-value", this.stats.mean);
        this.domNodes.mean.style.left = `${this.normalizeValue(this.stats.mean)}%`;
        this.domNodes.mean.setAttribute("data-range", this.numberFormat.format(this.stats.range));
        this.domNodes.mean.setAttribute("data-text", `${this.translations.mean}: ${this.numberFormat.format(this.stats.mean)}`);
    }

    updateMin() {
        this.domNodes.min.setAttribute("data-value", this.numberFormat.format(this.stats.min));
        this.domNodes.min.setAttribute("data-text", `${this.translations.min}: ${this.numberFormat.format(this.stats.min)}`);
    }

    updateMax() {
        this.domNodes.max.setAttribute("data-value", this.numberFormat.format(this.stats.max));
        this.domNodes.max.setAttribute("data-text", `${this.translations.max}: ${this.numberFormat.format(this.stats.max)}`);
    }

    updateQueryInfo() {
        this.domNodes.queryInfo.textContent = this.dataQuery ? JSON.stringify(this.dataQuery) : "";
    }

    render() {
        this.shadowRoot.append(stylesheet(this.stylesheetUrl, this.buildVersion), this.getStyleElement(), this.createComponentStructure());
        this.domNodes.primaryLocation = this.shadowRoot.querySelector(".primary-location");
        this.domNodes.referenceLocations = this.shadowRoot.querySelector(".reference-locations");
        this.domNodes.indicator = this.shadowRoot.querySelector(".indicator");
        this.domNodes.indicatorVisualization = this.shadowRoot.querySelector(".indicator-visualization");
        this.domNodes.median = this.shadowRoot.querySelector(".median");
        this.domNodes.mean = this.shadowRoot.querySelector(".mean");
        this.domNodes.min = this.shadowRoot.querySelector(".min");
        this.domNodes.max = this.shadowRoot.querySelector(".max");
        this.domNodes.queryInfo = this.shadowRoot.querySelector(".query-info");
        this.domNodes.errorMessage = this.shadowRoot.querySelector(".error-message");
    }

    createComponentStructure() {
        const div = document.createElement("div");
        if (this.dimensionId) {
            div.classList.add(`dimension-${this.dimensionId}`);
        }
        div.innerHTML = `
      <div class="indicator"></div>
      <div class="indicator-visualization no-data">
        <div class="stats">
          <div class="primary-location"></div>
          <div class="reference-locations"></div>
          <div class="median"></div>
          <div class="mean"></div>
          <div class="min"></div>
          <div class="max"></div>
        </div>
      </div>
      <div class="query-info"></div>
      <dic class="error-message"></div>
    `;
        return div;
    }

    readAttributes() {
        this.primaryLocationValue = this.getAttribute("primary-location") || null;
        this.referenceLocationsValue = this.parseJson(this.getAttribute("reference-locations"), []);
        this.indicator = this.getAttribute("indicator") || null;
        this.dataQuery = this.parseJson(this.getAttribute("data-query"));
        this.stylesheetUrl = this.getAttribute("stylesheet-url");
        this.dimensionId = this.getAttribute("dimension-id") || null;
    }

    parseJson(jsonString, defaultValue = null) {
        try {
            if (!jsonString) return defaultValue;

            return JSON.parse(jsonString);
        } catch (error) {
            console.error("Error parsing match", error, jsonString);
            return defaultValue;
        }
    }

    attachHandlers() {
    }

    getStyleElement() {
        const style = document.createElement("style");
        style.textContent = `
      :host {
        display: block;
        margin-bottom: 1em;
      }
    `;
        return style;
    }

    async loadData() {
        if (!this.dataQuery) {
            return;
        }
        this.dispatchEvent(new CustomEvent("indicator-visualization:load-start", {bubbles: true, detail: this}));
        const response = await fetchChartData(this.dataQuery);

        this.data = response.items;
        this.stats = response.stats;
        this.stats.min = this.data.reduce(
            (min, item) => (item.observationValue < min ? item.observationValue : min),
            Infinity
        );
        this.stats.max = this.data.reduce(
            (max, item) => (item.observationValue > max ? item.observationValue : max),
            -Infinity
        );
        this.stats.range = this.stats.max - this.stats.min;
        this.dispatchEvent(new CustomEvent("indicator-visualization:load-end", {bubbles: true, detail: this}));
    }

    normalizeValue(value) {
        return ((value - this.stats.min) / this.stats.range) * 100;
    }

    init() {
        if (this.isInitialized) {
            return;
        }
        this.isInitialized = true;
        return this.loadData().then(() => {
            this.domNodes.indicatorVisualization.classList.remove("no-data");
            this.update();
        }).catch((error) => {
            this.hasError = true;
            this.errorMessage = error.message;
            this.update();
            this.dispatchEvent(new CustomEvent("indicator-visualization:load-error", {bubbles: true, detail: this}));
        });
    }
}
