const {fromEvent, merge} = rxjs;
const {debounceTime, filter} = rxjs.operators;
const iframePositionMessageFromParent$ = fromEvent(window, "message").pipe(filter(event => event.data && event.data.type === "iframePosition"));
const indicatorAnimations = document.querySelectorAll("dotlottie-wc.icons-row-animation");

merge(fromEvent(window, "scroll", {passive: true}), fromEvent(window, "resize"), fromEvent(document, "DOMContentLoaded"), fromEvent(window, "load"), iframePositionMessageFromParent$)
    .pipe(debounceTime(500))
    .subscribe(async () => {
        playAnimations(indicatorAnimations);
    });

function playAnimations(indicatorAnimations) {
    indicatorAnimations.forEach((animation) => {
        if (animation.getAttribute("data-played") !== "true") {
            animation.dotLottie.play();
            animation.setAttribute("data-played", "true");
        }
    });
}