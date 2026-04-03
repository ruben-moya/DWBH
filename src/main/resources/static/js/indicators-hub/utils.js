export function isInView(element) {
    if (isInIframe()) {
        if (canInteractWithParentFrame()) {
            return isInViewWhenInIframe(element);
        } else {
            return isInViewWhenInFixedHeightIframe(element);
        }
    } else {
        return isInViewWhenStandalone(element);
    }
}

function isInViewWhenInIframe(element) {
    const iframePosition = getIframePosition();
    if (!iframePosition) {
        return true;
    }
    const {top: elementTop, bottom: elementBottom} = element.getBoundingClientRect();
    const offsetTop = iframePosition.parentInnerHeight * 0.1;
    const offsetBottom = iframePosition.parentInnerHeight * 0.1;

    const isAboveViewport = elementBottom < -iframePosition.iframeClientTop + offsetTop;
    const isBelowViewport = elementTop > -iframePosition.iframeClientTop + iframePosition.parentInnerHeight - offsetBottom;

    const isAboveOrBelow = isAboveViewport || isBelowViewport;

    return !isAboveOrBelow;
}

function isInViewWhenInFixedHeightIframe(element) {
    const {top: elementTop, bottom: elementBottom} = element.getBoundingClientRect();
    const offsetTop = window.innerHeight * 0.1;
    const offsetBottom = window.innerHeight * 0.1;
    const isAboveViewport = elementBottom < offsetTop;
    const isBelowViewport = elementTop > window.innerHeight - offsetBottom;
    const isAboveOrBelow = isAboveViewport || isBelowViewport;

    return !isAboveOrBelow;
}

function isInViewWhenStandalone(element) {
    const {top: elementTop, bottom: elementBottom} = element.getBoundingClientRect();
    const offsetTop = window.innerHeight * 0.25;
    const offsetBottom = window.innerHeight * 0.1;
    const isAboveViewport = elementBottom < offsetTop;
    const isBelowViewport = elementTop > window.innerHeight - offsetBottom;
    const isAboveOrBelow = isAboveViewport || isBelowViewport;

    return !isAboveOrBelow;
}

export function stylesheet(href, buildVersion = "unknown") {
    const link = document.createElement("link");
    link.rel = "stylesheet";
    link.href = href ? `${href}?v=${buildVersion}` : "";
    link.type = "text/css";
    return link;
}

export function isInIframe() {
    try {
        return window.self !== window.parent;
    } catch (e) {
        return true;
    }
}

export function canInteractWithParentFrame() {
    return window.canInteractWithParentFrame;
}

export function getIframePosition() {
    try {
        return JSON.parse(sessionStorage.getItem('iframePosition'));
    } catch (e) {
        return null;
    }
}

export function calculatePopupPositionTop(fallbackTop, popupHeight) {
    const iframePosition = getIframePosition();
    if (!iframePosition) {
        return fallbackTop;
    }
    return iframePosition.parentInnerHeight / 2 - Math.min(iframePosition.iframeClientTop, 0) - popupHeight / 2;
}

export class SurveyLeaveConfirmation {
    constructor(form) {
        this.form = form;
        window.addEventListener('beforeunload', this.beforeUnload);
        this.form.addEventListener('submit', () => this.remove());
        window.addEventListener('click', (evt) => this.clickListener(evt));
    }

    clickListener(evt) {
        const target = evt.target;
        if (target.tagName === 'A' && target.href && target.target !== '_blank') {
            evt.preventDefault();
            document.body.setAttribute("data-show-leave-confirmation", "true");
            document.body.setAttribute("data-leave-confirmation-url", target.href);
            if (isInIframe()) {
                if (canInteractWithParentFrame()) {
                    const modal = document.querySelector('.modal');
                    const y = modal ? modal.getBoundingClientRect().top : 0;
                    window.parent.postMessage({type: 'scrollTo', y}, '*');
                } else {
                    document.querySelector('.modal')?.scrollIntoView({behavior: 'smooth'});
                }
            }
        } else if (target.getAttribute('data-action') || target.closest('[data-action]')) {
            const dataAction = target.getAttribute('data-action') || target.closest('[data-action]')?.getAttribute('data-action');
            if (dataAction === 'cancel' || dataAction === 'close') {
                document.body.removeAttribute("data-show-leave-confirmation");
            } else if (dataAction === 'confirm') {
                this.remove();
                window.location.href = document.body.getAttribute("data-leave-confirmation-url");
            }
        } else if (target.closest('.modal') === null) {
            document.body.removeAttribute("data-show-leave-confirmation");
        }
    }

    beforeUnload(evt) {
        evt.preventDefault();
    }

    remove() {
        window.removeEventListener('beforeunload', this.beforeUnload);
    }
}