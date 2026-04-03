import {canInteractWithParentFrame, isInIframe} from "../indicators-hub/utils.js";

const {fromEvent, merge} = rxjs;
const {debounceTime, filter} = rxjs.operators;

(function scrollToTopOnLoadWhenInIframe() {
    if (isInIframe() && !location.hash) {
        if (canInteractWithParentFrame()) {
            window.parent.postMessage({
                type: 'scrollTo',
                y: 0
            }, '*');
        } else {
            document.querySelector(".header").scrollIntoView({behavior: "smooth"});
        }
    }
})();

(function configureBackToTopButtonFunctionality() {
    //back to top button
    const scrollThreshold = 500;
    const backToTopButton = document.querySelector('#back-to-top');
    if (!backToTopButton) {
        return;
    }
    backToTopButton.addEventListener('click', (evt) => {
        evt.preventDefault();

        if (isInIframe()) {
            const iframePosition = JSON.parse(sessionStorage.getItem('iframePosition'));
            if (canInteractWithParentFrame() && iframePosition) {
                window.parent.postMessage({
                    type: 'scrollTo',
                    y: 0
                }, '*');
            } else {
                document.querySelector(".header").scrollIntoView({behavior: "smooth"});
            }
        } else {
            window.scrollTo({top: 0, behavior: 'smooth'});
        }
    });
    const iframePositionMessageFromParent$ = fromEvent(window, "message").pipe(filter(event => event.data && event.data.type === "iframePosition"));

    merge(fromEvent(window, "scroll", {passive: true}), fromEvent(window, "resize"), fromEvent(document, "DOMContentLoaded"), fromEvent(window, "load"), iframePositionMessageFromParent$)
        .pipe(debounceTime(250))
        .subscribe(() => {
            if (isInIframe() && canInteractWithParentFrame()) {
                const iframePosition = JSON.parse(sessionStorage.getItem('iframePosition'));
                if (iframePosition && (-iframePosition.iframeClientTop) > scrollThreshold) {
                    backToTopButton.classList.remove('is-hidden');
                    const buttonTop = iframePosition.parentInnerHeight - iframePosition.iframeClientTop - 100;
                    backToTopButton.style.top = `${buttonTop}px`;
                    backToTopButton.style.bottom = 'auto';
                } else {
                    backToTopButton.classList.add('is-hidden');
                }
            } else {
                if (window.scrollY > scrollThreshold) {
                    backToTopButton.classList.remove('is-hidden');
                } else {
                    backToTopButton.classList.add('is-hidden');
                }
            }
        });
}());

(function configureSendAndReceiveMessagesWhenInIframe() {
    if (isInIframe()) {
        document.documentElement.classList.add('in-iframe');
        if (canInteractWithParentFrame()) {
            fromEvent(window, "message")
                .pipe(debounceTime(100))
                .subscribe(handleMessageFromParent);

            merge(fromEvent(window, "scroll", {passive: true}), fromEvent(window, "resize"), fromEvent(document, "DOMContentLoaded"), fromEvent(window, "load"))
                .pipe(debounceTime(100))
                .subscribe(sendHeight);
        }
    } else {
        document.querySelector("#in-iframe-styles")?.remove();
    }
}());


(function configureMobileMenuOpeningAndClosing() {
    const mobileMenu = document.querySelector('#mobile-toggle-button');
    const mobileMenuClose = document.querySelector('#mobile-menu-close');
    const mobileMenuContent = document.querySelector('#mobile-menu-content');

    if (!mobileMenu || !mobileMenuClose || !mobileMenuContent) {
        return;
    }
    mobileMenu.addEventListener('click', (evt) => {
        evt.preventDefault();
        mobileMenuContent.classList.remove('is-hidden');
    });
    mobileMenuClose.addEventListener('click', (evt) => {
        evt.preventDefault();
        mobileMenuContent.classList.add('is-hidden');
    });
})();

(function addTargetToLinks() {
    const linksWithAbsoluteUrl = document.querySelectorAll('a[href^="http"]');
    const inIframe = isInIframe();
    const hostsToOpenInSameTab = ['www.oecd.org', 'preview.oecd.org'];

    linksWithAbsoluteUrl.forEach(link => {
        try {
            const absoluteUrl = new URL(link.href);
            const shouldOpenInNewTab = !hostsToOpenInSameTab.includes(absoluteUrl.hostname);
            if (shouldOpenInNewTab) {
                link.setAttribute('target', '_blank');
            } else {
                if (inIframe) {
                    link.setAttribute('target', '_parent');
                }
            }
        } catch (e) {
            console.info(`Failed to parse URL: ${link.href}`);
        }
    });
})();

(function addSessionIdToInternalLinks() {
    const internalLinks = document.querySelectorAll('a[href^="/"]');
    if (!window.sessionId) {
        return;
    }

    internalLinks.forEach(link => {
        try {
            const url = new URL(link.href, window.location.origin);
            url.searchParams.append('sessionId', sessionId);
            link.href = url.pathname + url.search + url.hash;
        } catch (e) {
            console.info(`Failed to parse URL: ${link.href}`);
        }
    });
})();

(function handleFullscreenToggle() {
    return false;
    const fullscreenButton = document.querySelector('#toggle-fullscreen');
    if (!fullscreenButton) {
        return;
    }

    if (!document.fullscreenEnabled) {
        fullscreenButton.style.display = 'none';
        return;
    }

    fullscreenButton.addEventListener('click', toggleFullscreen);

    if (sessionStorage.getItem('fullscreen') === 'true') {
        document.documentElement.requestFullscreen({navigationUI: 'show'}).catch(e => {
            console.error(e);
        });
    }

    function toggleFullscreen(evt) {
        evt.preventDefault();
        if (document.fullscreenElement) {
            document.exitFullscreen().then(() => {
                sessionStorage.setItem('fullscreen', 'false');
            }).catch((e) => {
                console.error(e);
            });
        } else {
            document.documentElement.requestFullscreen({navigationUI: 'show'}).then(() => {
                sessionStorage.setItem('fullscreen', 'true');
            }).catch(e => {
                console.error(e);
            });
        }
    }
})();

function sendHeight() {
    const height = document.body.scrollHeight + 40;//adding extra pixels to avoid scrollbars
    window.parent.postMessage({type: 'setHeight', height: height}, '*');
}

function handleMessageFromParent(event) {
    const data = event.data;
    if (!data || !data.type) {
        return;
    }
    if (data.type === 'iframePosition') {
        const dataToStore = {
            iframeClientTop: data.iframeClientTop,
            parentInnerHeight: data.windowInnerHeight,
            parentScrollY: data.windowScrollY
        };
        sessionStorage.setItem('iframePosition', JSON.stringify(dataToStore));
    }
}
