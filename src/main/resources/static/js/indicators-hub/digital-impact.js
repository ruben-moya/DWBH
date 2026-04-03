import {IndicatorVisualizationElement} from "./components/indicator-visualization-element.js";
import {Filters} from "./data/filters.js";
import {calculatePopupPositionTop, canInteractWithParentFrame, isInIframe} from "./utils.js";

const {fromEvent, merge, map, filter, fromFetch} = rxjs;
const {debounceTime} = rxjs.operators;

try {

    document.addEventListener("indicator-visualization:load-start", (event) => {
        const indicatorWrapper = event.target.parentElement;
        kendo.ui.progress($(indicatorWrapper), true);
    });
    document.addEventListener("indicator-visualization:load-end", (event) => {
        const indicator = event.target.parentElement;
        kendo.ui.progress($(indicator), false);
    });
    document.addEventListener("indicator-visualization:load-error", (event) => {
        const indicator = event.target.parentElement;
        kendo.ui.progress($(indicator), false);
    });

    customElements.define("gc-indicator-visualization", IndicatorVisualizationElement);
    const indicators = document.querySelectorAll("gc-indicator-visualization");


    const filters = new Filters({maxSelectedItems: 1});
    filters.init();


    merge(fromEvent(window, "scroll"), fromEvent(window, "resize"), fromEvent(document, "DOMContentLoaded"), fromEvent(window, "load"))
        .pipe(debounceTime(250))
        .subscribe(async () => {
            indicators.forEach((indicator) => {
                indicator.primaryLocation = filters.primaryLocation;
                indicator.referenceLocations = filters.referenceLocations;
                indicator.update();
            });
        });

    fromEvent(filters, "filters:change")
        .pipe(debounceTime(1000))
        .subscribe(() => {
            const isNoCardFlipped = document.querySelector('.at-a-glance__item.flip') === null;

            if (isNoCardFlipped) {
                const card = document.querySelector(`.at-a-glance__item`);
                flipACard(card);
            }

            indicators.forEach((indicator) => {
                indicator.primaryLocation = filters.primaryLocation;
                indicator.referenceLocations = filters.referenceLocations;
                indicator.update();
            });
        });

    const escapeKeyClosingStream$ = fromEvent(document, 'keydown').pipe(
        filter(evt => evt.keyCode === 27)
    );

    const cardGrid = document.querySelector('#at-a-glance');
    const infoPopupOpen$ = createOpeningStream(cardGrid, 'data-dimension');
    infoPopupOpen$.subscribe(showIndicatorInfo);

    merge(
        fromEvent(document, 'click').pipe(
            filter(evt => {
                const {target} = evt;
                const clickedOnCloseButton = target.classList.contains('close') || target.closest('.close');
                return clickedOnCloseButton || !(target.classList.contains('.info-details--main-card') || target.closest('.info-details--main-card'))
            })
        ), escapeKeyClosingStream$
    ).subscribe(hideIndicatorInfos);


    const bookCardOpen$ = createOpeningStream(cardGrid, 'data-dimension-book-card');
    bookCardOpen$.subscribe(showIndicatorBookCard);

    merge(
        fromEvent(document, 'click').pipe(
            filter(evt => {
                const {target} = evt;
                const clickedOnCloseButton = target.classList.contains('close') || target.closest('.close');
                return clickedOnCloseButton || !(target.classList.contains('.info-details--book-card') || target.closest('.info-details--book-card'))
            })
        ), escapeKeyClosingStream$
    ).subscribe(hideIndicatorBookCards);

    const flipCardToggle$ = createOpeningStream(cardGrid, 'data-dimension-flip-card');
    flipCardToggle$.subscribe((indicator) => {
        const card = document.querySelector(`.at-a-glance__item.item-${indicator}`);
        flipACard(card);
    });

} catch (error) {
    console.error(error);
}

function flipACard(card) {
    if (!card) {
        return;
    }
    card.classList.toggle('flip');
    if (card.classList.contains('flip')) {
        card.querySelectorAll("gc-indicator-visualization").forEach((indicator) => {
            indicator.init().catch((error) => {
                console.error("Error initializing indicator", error);
            });
        });
    }
}

function createOpeningStream(element, dataAttribute) {
    return merge(fromEvent(element, 'click'))
        .pipe(
            debounceTime(300),
            map(evt => {
                const {target} = evt;
                return target.getAttribute(dataAttribute) || target.closest(`[${dataAttribute}]`)?.getAttribute(dataAttribute);
            }),
            filter(Boolean)
        );
}


function showIndicatorInfo(indicator) {
    const indicatorInfo = document.querySelector(`.footer-info[data-dimension="${indicator}"]`);
    const indicatorInfoDetails = document.querySelector(`.info-details--main-card[data-indicator="${indicator}"]`);
    if (!indicatorInfo) {
        return;
    }
    document.body.setAttribute("data-selected-indicator", indicator);
    document.body.classList.add("modal-open");
    indicatorInfo.classList.add('selected');
    if (isInIframe() && canInteractWithParentFrame()) {
        const popupTop = calculatePopupPositionTop(indicatorInfo.clientTop, indicatorInfoDetails.clientHeight);
        indicatorInfoDetails.style.top = `${popupTop}px`;
        indicatorInfoDetails.style.position = 'absolute';

    }

    if (indicatorInfoDetails) {
        const animation = indicatorInfoDetails.querySelector('dotlottie-wc');
        if (!animation || !animation.dotLottie) return;
        animation.dotLottie.load({
            autoplay: true,
            src: animation.getAttribute('data-src')
        });
    }
}

function hideIndicatorInfos() {
    document.body.removeAttribute("data-selected-indicator");
    document.body.classList.remove("modal-open");
    document.querySelectorAll(`.footer-info[data-dimension]`).forEach(info => {
        info.classList.remove('selected');
    });
    const indicatorInfoDetails = document.querySelectorAll('.info-details--main-card');
    indicatorInfoDetails.forEach(infoDetails => {
        const animation = infoDetails.querySelector('dotlottie-wc');
        if (!animation || !animation.dotLottie) return;

        animation.dotLottie.pause();
        animation.dotLottie.setFrame(0)
    });
}

function showIndicatorBookCard(indicator) {
    const indicatorInfo = document.querySelector(`.footer-book[data-dimension-book-card="${indicator}"]`);
    const indicatorInfoDetails = document.querySelector(`.info-details--book-card[data-indicator="${indicator}"]`);

    if (!indicatorInfo) {
        return;
    }
    document.body.setAttribute("data-selected-indicator-book-card", indicator)
    document.body.classList.add("modal-open");
    indicatorInfo.classList.add('selected');

    if (isInIframe() && canInteractWithParentFrame()) {
        const popupTop = calculatePopupPositionTop(indicatorInfo.clientTop, indicatorInfoDetails.clientHeight);
        indicatorInfoDetails.style.top = `${popupTop}px`;
        indicatorInfoDetails.style.position = 'absolute';
    }

}

function hideIndicatorBookCards() {
    document.body.removeAttribute("data-selected-indicator-book-card");
    document.body.classList.remove("modal-open");
    document.querySelectorAll(`.footer-book[data-dimension-book-card]`).forEach(info => {
        info.classList.remove('selected');
    });
}
