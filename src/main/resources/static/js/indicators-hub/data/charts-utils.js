const {fromFetch} = rxjs.fetch;
const {switchMap, catchError, map} = rxjs.operators;
const {of} = rxjs;
const basePath = "/api/data";

const CONFIG = {count: 3, delay: 200};
const {retry, timer} = rxjs;

export function backoffRetry({count, delay} = CONFIG) {
    return (obs$) => obs$.pipe(
        retry({
            count,
            delay: (_, retryIndex) => {
                const d = Math.pow(2, retryIndex - 1) * delay;
                return timer(d);
            }
        })
    );
}

export const matchProperties = [
    "WBD",
    "IID",
    "SERIES",
    "SEX",
    "AGE",
    "EDUC",
    "P_EDUC",
    "EMP",
    "INCOME",
    "AREA",
    "INDUSTRY",
    "FIRM_SIZE",
    "TYPE",
    "UNIT",
    "MEASURE",
];
Object.freeze(matchProperties);

function validateMatch(match) {
    return Object.keys(match).every((key) => {
        const hasProperty = matchProperties.includes(key);
        if (!hasProperty) {
            console.error(`Invalid property: ${key}`);
        }
        return hasProperty;
    });
}

export function fetchChartData(match = {}) {
    if (!validateMatch(match)) {
        throw new Error("Invalid match object");
    }

    return fromFetch(basePath, {
        method: "POST",
        credentials: "same-origin",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify(match),
    }).pipe(
        switchMap((response) => {
            if (response.ok && response.redirected === false) {
                // it redirects is true it mean session expired and request got redirected to login page
                return response.json();
            } else {
                if (response.redirected === true) {
                    throw new Error(`Session expired.`);
                }

                throw new Error(`Error ${response.status}`);
            }
        }),
        switchMap(responseData => {
            if (responseData.data && responseData.data.items) {
                return of(responseData.data);
            } else {
                throw new Error(`Error: missing data items`);
            }
        }),
        backoffRetry({count: 3, delay: 500})).toPromise();
}

export function fillByLocationId(baseItems, itemsToFill) {
    return baseItems.map(
        (baseItem) =>
            itemsToFill.find((item) => item.locationId === baseItem.locationId) || {
                locationId: baseItem.locationId,
                observationValue: null,
            }
    );
}

export function getDataSeriesColor(index) {
    const colors = [
        "#00bceb",
        "#ff6c00",
        "#00274e",
        "#ffcc00",
        "#ff6c00",
        "#00bceb",
        "#00274e",
        "#ffcc00",
        "#ff6c00",
        "#00bceb",
    ];
    return colors[index % colors.length];
}

export function getStatsSeriesColor(index) {
    const colors = ["red", "blue", "green"];
    return colors[index % colors.length];
}

export function categoryLabelVisual(e, $chartElement) {
    const shouldHighlight = e.text === $chartElement.data("highlightCategory");
    if (shouldHighlight) {
        const defaultVisual = e.createVisual();
        defaultVisual.children[0].chartElement.visual.options.font = '600 14px "Times New Roman"';

        return defaultVisual;
    }

    return e.createVisual();
}

export function getNumberFormat(unit, precision = 0, showUnit = true) {
    if (["PC", "PC_P"].includes(unit)) {
        return `{0:n${precision}}${showUnit ? '%' : ''}`;
    } else if (["USD_P", "USD_C"].includes(unit)) {
        return `\${0:c${precision}}`;
    } else if (unit === "TNS") {
        return `{0:n${precision}}${showUnit ? 't' : ''}`;
    } else if (unit === "KG_CAP") {
        return `{0:n${precision}}${showUnit ? 'kg' : ''}`;
    } else if (unit === "HRS") {
        return `{0:n${precision}}${showUnit ? 'h' : ''}`;
    } else if (unit === "NB_CAP") {
        return `{0:n${precision}}`;
    }

    return `{0:n${precision}}`;
}

export function getUnitLabel(unit) {
    const unitLabels = {
        GNI_CAP: "GNI per capita",
        HRS: "Hours",
        HOURS: "Hours",
        KG_CAP: "Kilograms per capita",
        NB_CAP: "Number per capita",
        PC: "%",
        PC_P: "% point",
        RATIO: "Ratio",
        TNS: "Tonnes",
        USD_C: "Current USD",
        USD_P: "USD PPP",
    };
    return unitLabels[unit] || unit;
}