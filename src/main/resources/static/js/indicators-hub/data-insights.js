import {ChartController} from "./data/ChartController.js";
import {Filters} from "./data/filters.js";
import {StickyNav} from "./sticky-nav.js";
import {isInView} from "./utils.js";

try {
    const {fromEvent, merge} = rxjs;
    const {debounceTime, filter} = rxjs.operators;
    const indicatorAnimations = document.querySelectorAll("dotlottie-wc.indicator-animation")

    const filters = new Filters();
    filters.init();
    const chartController = new ChartController("[data-chart-series-1]", filters);
    const stickyNav = new StickyNav(document.querySelector("#sticky-nav"), "section[data-dimension]");

    const iframePositionMessageFromParent$ = fromEvent(window, "message").pipe(filter(event => event.data && event.data.type === "iframePosition"));

    merge(fromEvent(window, "scroll", {passive: true}), fromEvent(window, "resize"), fromEvent(document, "DOMContentLoaded"), fromEvent(window, "load"), iframePositionMessageFromParent$)
        .pipe(debounceTime(500))
        .subscribe(async () => {
            playIndicatorAnimationsInView(indicatorAnimations);
            chartController.renderChartsInView(filters.primaryLocation, filters.dataSourceFilter);
        });

    fromEvent(window, "load").pipe(debounceTime(1000)).subscribe(() => {
        stickyNav.init();

        const dimensionHash = window.location.hash;
        if (dimensionHash) {
            const dimension = document.querySelector(dimensionHash);
            if (dimension) {
                dimension.scrollIntoView();
            }
        }
    })

    fromEvent(filters, "filters:change")
        .pipe(debounceTime(1000))
        .subscribe(() => {
            chartController.applyFilters(filters.primaryLocation, filters.dataSourceFilter);
        });
} catch (error) {
    console.error(error);
}

function playIndicatorAnimationsInView(indicatorAnimations) {
    indicatorAnimations.forEach((animation) => {
        if (isInView(animation) && animation.getAttribute("data-played") !== "true") {
            animation.dotLottie.play();
            animation.setAttribute("data-played", "true");
        }
    });
}
