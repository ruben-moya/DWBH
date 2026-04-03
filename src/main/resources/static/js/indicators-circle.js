const indicatorsCircle = document.querySelector('#indicators-circle');
const indicatorsList = document.querySelector('#indicators-list');

const {fromEvent, merge, Subject, NEVER} = rxjs;
const {
    debounceTime,
    filter,
    map,
    tap,
    takeUntil,
    startWith,
    switchMap,
    take,
    throttleTime,
} = rxjs.operators;

if (indicatorsCircle) {

    const indicatorPaths = indicatorsCircle.querySelectorAll('path[data-indicator]');
    merge(fromEvent(window, "resize"), fromEvent(document, "DOMContentLoaded"), fromEvent(window, "load"))
        .pipe(debounceTime(250))
        .subscribe(() => {
            indicatorPaths.forEach(path => {
                processPathElement(path, indicatorsCircle)
            });
        });

    const indicatorInfos = document.querySelectorAll('.info');
    const hideIndicatorInfos = () => {
        indicatorsCircle.classList.remove('has-selected');
        document.body.removeAttribute("data-selected-indicator");
        document.body.classList.remove('modal-open');
        indicatorInfos.forEach(info => {
            info.classList.remove('selected');
        });
        const indicatorInfoDetails = document.querySelectorAll('.info-details');
        indicatorInfoDetails.forEach(infoDetails => {
            const animation = infoDetails.querySelector('dotlottie-wc');
            if (!animation || !animation.dotLottie) return;

            animation.dotLottie.pause();
            animation.dotLottie.setFrame(0);
        });
    }
    const showIndicatorInfo = (indicator) => {
        const indicatorInfo = document.querySelector(`.info[data-indicator="${indicator}"]`);
        const indicatorInfoDetails = document.querySelector(`.info-details[data-indicator="${indicator}"]`);
        if (!indicatorInfo) {
            return;
        }
        document.body.setAttribute("data-selected-indicator", indicator);
        document.body.classList.add('modal-open');
        indicatorsCircle.classList.add('has-selected');
        indicatorInfo.classList.add('selected');

        if (indicatorInfoDetails) {
            const animation = indicatorInfoDetails.querySelector('dotlottie-wc');
            if (!animation || !animation.dotLottie) return;
            const src = animation.getAttribute('data-src');
            animation.dotLottie.load({src, autoplay: true});
        }
    }
    const initiatingStream$ = merge(
        fromEvent(document, 'mousemove'),
        fromEvent(document, 'click'),
        fromEvent(document, 'keydown')
    ).pipe(
        throttleTime(500),
    );

    const open$ = createOpeningStream(indicatorsCircle, indicatorsList);
    const pause$ = new Subject();
    const pausableOpen$ = pause$.pipe(
        startWith(false),
        switchMap((shouldPause) => shouldPause ? NEVER : open$),
    );

    const clickClosingStream$ = fromEvent(document, 'click').pipe(
        filter(evt => {
            const target = evt.target;
            const clickedOnCloseButton = target.classList.contains('close') || target.closest('.close');
            const clickOutsideInfo = !(target.classList.contains('.info') || target.closest('.info'));
            const clickOutsideInfoDetails = !(target.classList.contains('.info-details') || target.closest('.info-details'));
            const clickedOutsideIndicatorArcs = !target.closest('path[data-indicator]');
            return clickedOnCloseButton || (clickOutsideInfo && clickOutsideInfoDetails && clickedOutsideIndicatorArcs);
        }),
        takeUntil(pausableOpen$)
    );
    const escapeKeyClosingStream$ = fromEvent(document, 'keydown').pipe(
        filter(evt => evt.keyCode === 27),
        takeUntil(pausableOpen$)
    );

    pausableOpen$.subscribe((indicator) => {
        pause$.next(true);
        hideIndicatorInfos();
        showIndicatorInfo(indicator);
        initiatingStream$.pipe(
            take(1)
        ).subscribe(() => {
            pause$.next(false);
        });
        merge(clickClosingStream$, escapeKeyClosingStream$).subscribe(hideIndicatorInfos);
    });

    const indicatorCircleAnimation = document.querySelector('#indicator-circle-animation');
    if (indicatorCircleAnimation) {
        indicatorCircleAnimation.play().catch((error) => {
            log('Error playing indicator circle animation', error);
        });
    }
}

function createOpeningStream(indicatorsCircle, indicatorList) {
    const spaceKeyCodeFilter = evt => {
        return evt.keyCode === 32
    };
    const spaceKeyPressedOnList$ = fromEvent(indicatorList, 'keydown').pipe(
        filter(spaceKeyCodeFilter),
        tap(evt => evt.preventDefault())
    );

    const spaceKeyPressedOnCircle$ = fromEvent(indicatorsCircle, 'keydown').pipe(
        filter(spaceKeyCodeFilter),
        tap(evt => evt.preventDefault())
    );

    return merge(fromEvent(indicatorList, 'click'), fromEvent(indicatorsCircle, 'click'), spaceKeyPressedOnList$, spaceKeyPressedOnCircle$)
        .pipe(
            debounceTime(300),
            map(evt => {
                const {target} = evt;
                return target.getAttribute('data-indicator') || target.closest('[data-indicator]')?.getAttribute('data-indicator');
            }),
            filter(Boolean)
        );
}

function appendThemeStyle(info, indicator, fillColor) {
    if (info.querySelector(`#theme-${indicator}`)) {
        return;
    }

    const style = document.createElement('style');
    style.id = `theme-${indicator}`;
    style.innerHTML = `
        .info-details[data-indicator="${indicator}"] {
            box-shadow: 0 0 3px ${fillColor}80;
        }
        .info[data-indicator="${indicator}"] .info__text {
            border-color: ${fillColor};
        } 
        
        /*.info-details[data-indicator="${indicator}"] li::marker {
            color: ${fillColor};
        }*/
        
        body[data-selected-indicator="${indicator}"] .info-details[data-indicator="${indicator}"] {
            display: block;
        }
        
        path[data-indicator="${indicator}"] {
            stroke: ${fillColor};
        }
        
        [data-selected-indicator="${indicator}"] path[data-indicator="${indicator}"] {
            stroke-width: 10;
        }
        `;
    info.appendChild(style);
}

function processPathElement(path, indicatorsCircle) {
    const circleRect = indicatorsCircle.getBoundingClientRect();
    const {width: circleWidth, height: circleHeight} = circleRect;
    const centerOfCircle = {
        x: circleRect.width / 2,
        y: circleRect.height / 2
    };
    const rect = path.getBBox();
    const fillColor = path.getAttribute('fill');
    const indicator = path.getAttribute('data-indicator');
    const info = indicatorsCircle.querySelector(`.info[data-indicator="${indicator}"]`);
    if (!info) {
        return;
    }
    appendThemeStyle(info, indicator, fillColor);
    updateDot(info, rect, centerOfCircle, circleWidth, circleHeight, fillColor);
}

function updateDot(info, rect, centerOfCircle, circleWidth, circleHeight, fillColor) {
    const centerOfPath = {
        x: rect.x + rect.width / 2,
        y: rect.y + rect.height / 2
    };
    const isOnTheLeft = centerOfPath.x < centerOfCircle.x;
    const isOnTheTop = centerOfPath.y < centerOfCircle.y;
    if (!info.querySelector('.info__dot')) {
        const dot = document.createElement('div');
        dot.classList.add('info__dot');
        dot.innerHTML = `<svg width="7" height="13" viewBox="0 0 7 13" fill="none" xmlns="http://www.w3.org/2000/svg">
                            <path id="Rectangle 63" d="M7 0.5V12.5L1.13333 8.1C0.066667 7.3 0.0666667 5.7 1.13333 4.9L7 0.5Z" fill="white"/>
                         </svg>`;


        info.prepend(dot);
    }
    info.classList.remove('left', 'right', 'top', 'bottom');
    if (isOnTheLeft) {
        info.classList.add('left');
        info.style.right = `${circleWidth - centerOfPath.x}px`;
    } else {
        info.classList.add('right');
        info.style.left = `${centerOfPath.x}px`;
    }
    if (isOnTheTop) {
        info.classList.add('top');
        info.style.bottom = `${circleHeight - centerOfPath.y}px`;
    } else {
        info.classList.add('bottom');
        info.style.top = `${centerOfPath.y}px`;
    }
}

function log(...args) {
    console.log(...args);
}