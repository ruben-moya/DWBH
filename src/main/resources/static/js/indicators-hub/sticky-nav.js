import {getIframePosition, isInIframe, isInView, canInteractWithParentFrame} from "./utils.js";

const {fromEvent, merge} = rxjs;
const {debounceTime, filter} = rxjs.operators;
const hiddenClass = "is-hidden";
const notVisibleClass = "is-not-visible";

export class StickyNav extends EventTarget {
    constructor(navContainer, sectionSelector) {
        super();
        this.scrollOffset = 70;
        this.navContainer = navContainer;
        this.nav = navContainer.querySelector("nav");
        this.navClone = this.nav.cloneNode(true);
        this.toggleButton = this.createToggleButton();
        this.navClone.prepend(this.toggleButton);
        this.navClone.classList.add("sticky", hiddenClass);
        this.navContainer.appendChild(this.navClone);
        this.sectionElements = document.querySelectorAll(sectionSelector);
        this.isInIframe = isInIframe();
        this.canInteractWithParentFrame = canInteractWithParentFrame();
    }

    createToggleButton() {
        const button = document.createElement("button");
        button.classList.add("dimensions-nav__menu-button");
        button.setAttribute("aria-label", "Menu");
        button.setAttribute("aria-expanded", "false");
        button.setAttribute("aria-controls", "menu");
        button.innerHTML = `<img src="/images/icon-menu.svg" alt="Menu icon" width="24" height="24">`;
        button.id = "dimensions-nav-toggle-button";
        return button;
    }

    update() {
        if (this.hasScrolledPastStickyNav()) {
            this.navClone.classList.remove(hiddenClass);
            this.nav.classList.add(notVisibleClass);
        } else {
            this.navClone.classList.add(hiddenClass);
            this.nav.classList.remove(notVisibleClass);
        }

        this.updateNavClonePosition();

        for (const section of this.sectionElements) {
            if (isInView(section)) {
                const linkToActivate = this.navContainer.querySelectorAll(`a[href="#${section.id}"]`);
                const alreadyIsActive = Array.from(linkToActivate).every((link) =>
                    link.classList.contains("active")
                );
                if (alreadyIsActive) {
                    return;
                }

                this.navContainer.querySelectorAll("a").forEach((link) => {
                    link.classList.remove("active");
                });
                linkToActivate.forEach(link => link.classList.add("active"));

                this.dispatchEvent(new CustomEvent("section:change", {detail: {section: section.id}}));
                break;
            }
        }
    }

    updateNavClonePosition() {
        if (this.isInIframe && this.canInteractWithParentFrame) {
            const iframePosition = getIframePosition();
            this.navClone.style.top = `${-iframePosition.iframeClientTop}px`;
        }
    }

    hasScrolledPastStickyNav() {
        if (this.isInIframe && this.canInteractWithParentFrame) {
            const iframePosition = getIframePosition();
            if (!iframePosition) {
                return false;
            }
            return (-iframePosition.iframeClientTop) > this.initialStickyNavOffsetTop;
        } else {
            return window.scrollY > this.initialStickyNavOffsetTop;
        }
    }

    addClickListeners() {
        this.navContainer.addEventListener("click", event => this.menuClickHandler(event));
    }

    menuClickHandler(event) {
        const sectionId = event.target.getAttribute("href") || event.target.closest("a")?.getAttribute("href");
        if (!sectionId) {
            this.navClone.classList.add("is-open");
            return;
        }
        const section = document.querySelector(sectionId);
        if (!section) {
            return;
        }

        event.preventDefault();
        this.navClone.classList.remove("is-open");
        if (this.isInIframe && this.canInteractWithParentFrame) {
            const sectionBoundingRect = section.getBoundingClientRect();
            window.parent.postMessage({type: 'scrollTo', y: sectionBoundingRect.top - this.scrollOffset}, '*');
        } else {
            this.scrollTo(section);
        }
    }

    init() {
        this.addClickListeners();
        this.initialStickyNavOffsetTop = this.navContainer.offsetTop;
        const iframePositionMessageFromParent$ = fromEvent(window, "message").pipe(filter(event => event.data && event.data.type === "iframePosition"));
        merge(fromEvent(window, "scroll", {passive: true}), fromEvent(window, "resize"), fromEvent(document, "DOMContentLoaded"), fromEvent(window, "load"), iframePositionMessageFromParent$)
            .pipe(debounceTime(500))
            .subscribe(() => {
                this.update();
            });

        fromEvent(document, "click").subscribe((evt) => {
            if (!this.navContainer.contains(evt.target)) {
                this.navClone.classList.remove("is-open");
            }
        });

        this.update();
    }

    scrollTo(element) {
        const elementPosition = element.getBoundingClientRect().top + window.scrollY;
        window.scrollTo({
            top: elementPosition - this.scrollOffset,
            behavior: 'smooth'
        });
    }
}