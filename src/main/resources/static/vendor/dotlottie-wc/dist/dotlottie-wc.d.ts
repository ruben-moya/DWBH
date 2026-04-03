import * as lit from 'lit';
import { LitElement, TemplateResult } from 'lit';
import { Config, DotLottie } from '@lottiefiles/dotlottie-web';

declare class DotLottieWC extends LitElement {
    src: Config['src'];
    data: Config['data'];
    loop: Config['loop'];
    autoplay: Config['autoplay'];
    speed: Config['speed'];
    segment: Config['segment'];
    mode: Config['mode'];
    backgroundColor: Config['backgroundColor'];
    renderConfig: Config['renderConfig'];
    useFrameInterpolation: Config['useFrameInterpolation'];
    dotLottie: DotLottie | null;
    static styles: lit.CSSResult;
    constructor();
    connectedCallback(): void;
    disconnectedCallback(): void;
    private _initializeCanvas;
    private _createDotLottieInstance;
    render(): TemplateResult;
}
declare const setWasmUrl: (url: string) => void;

export { DotLottieWC, setWasmUrl };
