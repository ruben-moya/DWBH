import {getCountries} from "./meta.js";
import {getCountriesSortedByName} from "./locations.js";

export class Filters extends EventTarget {
    constructor(options = {}) {
        super();
        this.options = options;
        this.$primary = null;
        this.$reference = null;
        this.translations = {
            selectACountry: window.translations?.selectACountry || "Select a country...",
            selectReferenceCountries: window.translations?.selectReferenceCountries || "Select reference countries...",
        }
        this.locale = window.locale || "en";
        this.countries = getCountriesSortedByName(this.locale);
    }

    get dataSourceFilter() {
        if (!this.primaryLocation) {
            return [];
        }
        const filters = [{field: "locationId", operator: "eq", value: this.primaryLocation}];
        for (const referenceLocation of this.referenceLocations) {
            filters.push({field: "locationId", operator: "eq", value: referenceLocation});
        }
        return filters;
    }

    get primaryLocation() {
        return this.$primary.data("kendoDropDownList").value() || null;
    }

    get referenceLocations() {
        return this.$reference.data("kendoMultiSelect").value();
    }

    set primaryLocation(value) {
        this.$primary.data("kendoDropDownList").value(value);
        this.$primary.trigger("change");
    }

    set referenceLocations(value) {
        this.$reference.data("kendoMultiSelect").value(value);
        this.$reference.trigger("change");
    }

    async init() {
        this.$primary = this.initPrimaryCountryDropdown();
        this.$reference = this.initReferenceCountryMultiselect();

        const resetButton = document.getElementById("reset");
        if (resetButton) {
            resetButton.addEventListener("click", () => this.onReset());
        }
    }

    onApply() {
        this.dispatchEvent(new CustomEvent("filters:apply", {detail: this}));
        this.dispatchEvent(new CustomEvent("filters:change", {detail: this}));
    }

    onReset() {
        this.primaryLocation = "";
        this.referenceLocations = [];
        this.dispatchEvent(new CustomEvent("filters:reset", {detail: this}));
        this.dispatchEvent(new CustomEvent("filters:change", {detail: this}));
    }

    initPrimaryCountryDropdown() {
        const dataSource = new kendo.data.DataSource({
            data: this.countries,
        });
        return $("#select-location").kendoDropDownList({
            filter: "contains",
            optionLabel: this.translations.selectACountry,
            dataTextField: this.locale,
            dataValueField: "code",
            dataSource: dataSource,
            adaptiveMode: "auto",
            size: "large",
            change: this.onChange.bind(this),
        });
    }

    initReferenceCountryMultiselect() {
        const dataSource = new kendo.data.DataSource({
            data: this.countries,
        });
        return $("#select-reference").kendoMultiSelect({
            filter: "contains",
            dataValueField: "code",
            dataTextField: this.locale,
            dataSource: dataSource,
            adaptiveMode: "auto",
            size: "large",
            placeholder: this.translations.selectReferenceCountries,
            downArrow: true,
            maxSelectedItems: this.options.maxSelectedItems || null,
            change: this.onChange.bind(this),
        });
    }

    onChange() {
        this.dispatchEvent(new CustomEvent("filters:change", {detail: this}));
    }
}
