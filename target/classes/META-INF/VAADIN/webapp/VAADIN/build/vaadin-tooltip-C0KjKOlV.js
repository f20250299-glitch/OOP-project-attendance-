const __vite__mapDeps=(i,m=__vite__mapDeps,d=(m.f||(m.f=["./markdown-helpers-BoZnNayV.js","./rolldown-runtime-CNOWq4Kh.js"])))=>i.map(i=>d[i]);
import{n as e}from"./rolldown-runtime-CNOWq4Kh.js";import{E as t,O as n,b as r,g as i,i as a,m as o,p as s,r as c,y as l}from"./generated-DRPBS0FL.js";import{A as u,C as d,E as f,M as ee,N as p,S as te,a as ne,b as re,c as m,f as ie,i as ae,k as oe,o as se,p as ce,r as le,s as ue,t as de,x as fe,y as pe}from"./style-props-QmluT10N.js";import{n as me,t as he}from"./lumo-injection-mixin-BPly4TDa.js";import{n as ge,t as _e}from"./slot-observer-BdQVqqjF.js";import{a as ve,n as ye,o as be,r as h,s as g,t as _}from"./focus-utils-C5y0Ld0m.js";var v;function y(){return(y=e((()=>{r(),v=e=>e??i})))()}function b(){return(b=e((()=>{y()})))()}function xe(e){let t=[];for(;e;){if(e.nodeType===Node.DOCUMENT_NODE){t.push(e);break}e.nodeType===Node.DOCUMENT_FRAGMENT_NODE?(t.push(e),e=e.host):e=e.assignedSlot?e.assignedSlot:e.parentNode}return t}function Se(e){let t=[],n;return e.localName===`slot`?n=e.assignedElements():(t.push(e),n=[...e.children]),n.forEach(e=>t.push(...Se(e))),t}function Ce(e,t){return t?t.closest?.(e)||Ce(e,t.getRootNode().host):null}function x(e){return new Set(e?e.split(` `).filter(Boolean):[])}function we(e){return e?[...e].join(` `):``}function S(e,t,n){n?e.setAttribute(t,n):e.removeAttribute(t)}function Te(e){return x(Array.isArray(e)?e.join(` `):e)}function Ee(e,t,n){n=Te(n);let r=x(e.getAttribute(t));n.forEach(e=>r.add(e)),S(e,t,we(r))}function De(e,t,n){n=Te(n);let r=x(e.getAttribute(t));n.forEach(e=>r.delete(e)),S(e,t,we(r))}function Oe(e){return e.nodeType===Node.TEXT_NODE&&e.textContent.trim()===``}function ke(e){return e?!!(e.nodeType===Node.ELEMENT_NODE&&(customElements.get(e.localName)||e.children.length>0)||e.textContent?.trim()):!1}function Ae(){return(Ae=e((()=>{})))()}function C(){return je++}var je;function w(){return(w=e((()=>{je=0})))()}var T;function E(){return(E=e((()=>{ge(),w(),T=class extends EventTarget{static generateId(e,t=`default`){return`${t}-${e.localName}-${C()}`}constructor(e,t,n,r={}){super();let{initializer:i,multiple:a,observe:o,useUniqueId:s,uniqueIdPrefix:c}=r;this.host=e,this.slotName=t,this.tagName=n,this.observe=typeof o!=`boolean`||o,this.multiple=typeof a==`boolean`&&a,this.slotInitializer=i,a&&(this.nodes=[]),s&&(this.defaultId=this.constructor.generateId(e,c||t))}hostConnected(){this.initialized||=(this.multiple?this.initMultiple():this.initSingle(),this.observe&&this.observeSlot(),!0)}initSingle(){let e=this.getSlotChild();e?(this.node=e,this.initAddedNode(e)):(e=this.attachDefaultNode(),this.initNode(e))}initMultiple(){let e=this.getSlotChildren();if(e.length===0){let e=this.attachDefaultNode();e&&(this.nodes=[e],this.initNode(e))}else this.nodes=e,e.forEach(e=>{this.initAddedNode(e)})}attachDefaultNode(){let{host:e,slotName:t,tagName:n}=this,r=this.defaultNode;return!r&&n&&(r=document.createElement(n),r instanceof Element&&(t!==``&&r.setAttribute(`slot`,t),this.defaultNode=r)),r&&(this.node=r,e.appendChild(r)),r}getSlotChildren(){let{slotName:e}=this;return Array.from(this.host.childNodes).filter(t=>t.nodeType===Node.ELEMENT_NODE&&t.hasAttribute(`data-slot-ignore`)?!1:t.nodeType===Node.ELEMENT_NODE&&t.slot===e||t.nodeType===Node.TEXT_NODE&&t.textContent.trim()&&e===``)}getSlotChild(){return this.getSlotChildren()[0]}initNode(e){let{slotInitializer:t}=this;t&&t(e,this.host)}initCustomNode(e){}teardownNode(e){}initAddedNode(e){e!==this.defaultNode&&(this.initCustomNode(e),this.initNode(e))}observeSlot(){let{slotName:e}=this,t=e===``?`slot:not([name])`:`slot[name=${e}]`,n=this.host.shadowRoot.querySelector(t);new _e(n,({addedNodes:e,removedNodes:t})=>{let n=this.multiple?this.nodes:[this.node],r=e.filter(e=>!Oe(e)&&!n.includes(e)&&!(e.nodeType===Node.ELEMENT_NODE&&e.hasAttribute(`data-slot-ignore`)));t.length&&(this.multiple?this.nodes=n.filter(e=>!t.includes(e)):t.includes(this.node)&&(this.node=null),t.forEach(e=>{this.teardownNode(e)})),r?.length>0&&(this.multiple?(this.defaultNode&&this.defaultNode.remove(),this.nodes=[...n,...r].filter(e=>e!==this.defaultNode),r.forEach(e=>{this.initAddedNode(e)})):(this.node&&this.node.remove(),this.node=r[0],this.initAddedNode(this.node)))})}}})))()}var Me;function Ne(){return(Ne=e((()=>{E(),Me=class extends T{constructor(e){super(e,`tooltip`),this.setTarget(e)}initCustomNode(e){e.target=this.target,this.ariaTarget!==void 0&&(e.ariaTarget=this.ariaTarget),this.context!==void 0&&(e.context=this.context),this.manual!==void 0&&(e.manual=this.manual),this.position!==void 0&&(e._position=this.position),this.shouldShow!==void 0&&(e.shouldShow=this.shouldShow),this.manual||this.host.setAttribute(`has-tooltip`,``),this.#t(e),e.addEventListener(`content-changed`,this.#e)}teardownNode(e){this.manual||this.host.removeAttribute(`has-tooltip`),e.removeEventListener(`content-changed`,this.#e),this.#t(null)}setAriaTarget(e){this.ariaTarget=e;let t=this.node;t&&(t.ariaTarget=e)}setContext(e){this.context=e;let t=this.node;t&&(t.context=e)}setManual(e){this.manual=e;let t=this.node;t&&(t.manual=e)}setPosition(e){this.position=e;let t=this.node;t&&(t._position=e)}setShouldShow(e){this.shouldShow=e;let t=this.node;t&&(t.shouldShow=e)}setTarget(e){this.target=e;let t=this.node;t&&(t.target=e)}open(e){let t=this.node;t?.isConnected&&t._stateController.open(e)}close(e){let t=this.node;t&&t._stateController.close(e)}#e=e=>{this.#t(e.target)};#t(e){this.dispatchEvent(new CustomEvent(`tooltip-changed`,{detail:{node:e}}))}}})))()}var D,O,Pe,Fe,Ie,Le,Re,ze,k,Be,Ve;function A(){return(A=e((()=>{D=e=>e.test(navigator.userAgent),O=e=>e.test(navigator.platform),Pe=e=>e.test(navigator.vendor),Fe=D(/Android/u),Ie=D(/Chrome/u)&&Pe(/Google Inc/u),Le=D(/Firefox/u),Re=O(/^iPad/u)||O(/^Mac/u)&&navigator.maxTouchPoints>1,ze=O(/^iPhone/u),k=ze||Re,Be=D(/^((?!chrome|android).)*safari/iu),Ve=(()=>{try{return document.createEvent(`TouchEvent`),!0}catch{return!1}})()})))()}var j,M,N;function P(){return(P=e((()=>{s(),le(),j=[{name:`--vaadin-overlay-animation-duration`,syntax:`<time>`,initialValue:`0s`},{name:`--vaadin-overlay-animation-delay`,syntax:`<time>`,initialValue:`0s`},{name:`--vaadin-overlay-animation-timing-function`,syntax:`*`,initialValue:`ease`},{name:`--vaadin-overlay-opacity-closed`,syntax:`<number>`,initialValue:`0`},{name:`--vaadin-overlay-translate-closed`,syntax:`<length>+ | <percentage>+`,initialValue:`0px`},{name:`--vaadin-overlay-scale-closed`,syntax:`<number> | <percentage>`,initialValue:`1`},{name:`--vaadin-overlay-transform-closed`,syntax:`*`}],j.forEach(e=>{ae({inherits:!1,...e})}),M=n(j.map(({name:e})=>`${e}: inherit;`).join(`
`)),N=t`
  :host,
  [part='overlay'],
  [part='backdrop'] {
    ${M}
  }

  :host(:where([opening], [closing])) {
    /* This empty animation only reports the state, the parts run the visible animation */
    animation-name: --no-op;
    animation-duration: var(--vaadin-overlay-animation-duration);
    animation-delay: var(--vaadin-overlay-animation-delay);
  }

  :host(:where([closing])) [part='overlay'],
  :host(:where([closing])) ::slotted(*) {
    pointer-events: none !important;
  }

  :host(:where([opening], [closing])) :is([part='overlay'], [part='backdrop']) {
    animation-name: --fade, --transform;
    animation-duration: var(--vaadin-overlay-animation-duration);
    animation-timing-function: var(--vaadin-overlay-animation-timing-function);
    animation-delay: var(--vaadin-overlay-animation-delay);
    /* Fill backwards only, so the closed value applies during the delay without overriding theme styles */
    animation-fill-mode: backwards;

    @media (prefers-reduced-motion) {
      animation-name: --fade;
    }
  }

  :host(:where([opening], [closing])) [part='backdrop'] {
    animation-name: --fade;
    animation-timing-function: linear;
    --vaadin-overlay-opacity-closed: 0;
  }

  :host(:where([closing])) :is([part='overlay'], [part='backdrop']) {
    animation-direction: reverse;
    animation-fill-mode: both;
  }

  @keyframes --no-op {
  }

  /* Only the closed state is declared, so the animations end at the value the part already has */
  @keyframes --transform {
    0% {
      transform: var(--vaadin-overlay-transform-closed);
      translate: var(--vaadin-overlay-translate-closed);
      scale: var(--vaadin-overlay-scale-closed);
    }
  }

  @keyframes --fade {
    0% {
      opacity: var(--vaadin-overlay-opacity-closed);
    }
  }
`})))()}var He,F;function I(){return(I=e((()=>{de(),s(),P(),He=t`
  :host {
    z-index: 200;
    position: fixed;

    /* Despite of what the names say, <vaadin-overlay> is just a container
          for position/sizing/alignment. The actual overlay is the overlay part. */

    /* Default position constraints. Themes can
          override this to adjust the gap between the overlay and the viewport. */
    inset: max(env(safe-area-inset-top, 0px), var(--vaadin-overlay-viewport-inset, 8px))
      max(env(safe-area-inset-right, 0px), var(--vaadin-overlay-viewport-inset, 8px))
      max(env(safe-area-inset-bottom, 0px), var(--vaadin-overlay-viewport-bottom))
      max(env(safe-area-inset-left, 0px), var(--vaadin-overlay-viewport-inset, 8px));

    /* Override native [popover] user agent styles */
    width: auto;
    height: auto;
    border: none;
    padding: 0;
    background-color: transparent;
    overflow: visible;

    /* Use flexbox alignment for the overlay part. */
    display: flex;
    flex-direction: column; /* makes dropdowns sizing easier */
    /* Align to center by default. */
    align-items: center;
    justify-content: center;

    /* Allow centering when max-width/max-height applies. */
    margin: auto;

    /* The host is not clickable, only the overlay part is. */
    pointer-events: none;

    /* Remove tap highlight on touch devices. */
    -webkit-tap-highlight-color: transparent;

    /* CSS API for host */
    --vaadin-overlay-viewport-bottom: 8px;
  }

  :host([hidden]),
  :host(:not([opened]):not([closing])),
  :host(:not([opened]):not([closing])) [part='overlay'] {
    display: none !important;
  }

  :host([suppressed]) [part='overlay'],
  :host([suppressed]) ::slotted(*) {
    pointer-events: none !important;
  }

  [part='overlay'] {
    color: var(--vaadin-overlay-text-color, var(--vaadin-text-color));
    background: var(--vaadin-overlay-background, var(--vaadin-background-color));
    border: var(--vaadin-overlay-border-width, 1px) solid
      var(--vaadin-overlay-border-color, var(--vaadin-border-color-secondary));
    border-radius: var(--vaadin-overlay-border-radius, var(--vaadin-radius-m));
    box-shadow: var(--vaadin-overlay-shadow, 0 8px 24px -4px rgba(0, 0, 0, 0.3));
    box-sizing: border-box;
    max-width: 100%;
    overflow: auto;
    overscroll-behavior: contain;
    pointer-events: auto;
    -webkit-tap-highlight-color: initial;

    /* CSS reset for font styles */
    font: initial;
    letter-spacing: initial;
    text-align: initial;
    text-decoration: initial;
    text-indent: initial;
    text-transform: initial;
    user-select: text;
    white-space: initial;
    word-spacing: initial;

    /* Inherit font-family */
    font-family: inherit;
  }

  [part='backdrop'] {
    background: var(--vaadin-overlay-backdrop-background, rgba(0, 0, 0, 0.2));
    content: '';
    inset: 0;
    pointer-events: auto;
    position: fixed;
    z-index: -1;
  }

  [part='overlay']:focus-visible {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
  }

  @media (forced-colors: active) {
    [part='overlay'] {
      border: 3px solid !important;
    }
  }
`,F=[He,N]})))()}function Ue(e){L.add(e)}function We(e){return L.has(e)}var L;function R(){return(R=e((()=>{L=new WeakSet})))()}var Ge;function Ke(){return(Ke=e((()=>{h(),Ge=class{saveFocus(e){this.focusNode=e||_()}restoreFocus(e){let t=this.focusNode;if(!t)return;let n={preventScroll:e?e.preventScroll:!1,focusVisible:e?e.focusVisible:!1};_()===document.body?setTimeout(()=>t.focus(n)):t.focus(n),this.focusNode=null}}})))()}function qe(e){for(let t=z.length-1;t>=0;t--)if(z[t].trapNode?.contains(e))return z[t].trapNode;return null}var z,Je;function Ye(){return(Ye=e((()=>{h(),z=[],Je=class{trapNode=null;constructor(e){this.host=e}get#e(){return ye(this.trapNode)}get#t(){let e=this.#e;return e.indexOf(e.filter(ve).pop())}hostConnected(){document.addEventListener(`keydown`,this.#n)}hostDisconnected(){document.removeEventListener(`keydown`,this.#n)}trapFocus(e){if(this.trapNode=e,this.#e.length===0)throw this.trapNode=null,Error(`The trap node should have at least one focusable descendant or be focusable itself.`);z.push(this),this.#t===-1&&this.#e[0].focus({focusVisible:g()})}releaseFocus(){this.trapNode=null,z.pop()}#n=e=>{if(this.trapNode&&this===Array.from(z).pop()&&e.key===`Tab`){if(e.defaultPrevented)return;e.preventDefault();let t=e.shiftKey;this.#r(t)}};#r(e=!1){let t=this.#e,n=e?-1:1,r=this.#t,i=t[(t.length+r+n)%t.length];i.focus({focusVisible:!0}),i.localName===`input`&&i.select()}}})))()}var Xe;function Ze(){return(Ze=e((()=>{Ke(),Ye(),h(),Xe=e=>class extends e{static get properties(){return{focusTrap:{type:Boolean,value:!1},autofocus:{type:Boolean,value:!1},restoreFocusOnClose:{type:Boolean,value:!1},restoreFocusNode:{type:HTMLElement}}}static get manageFocus(){return!0}constructor(){super(),this.__manageFocus=this.constructor.manageFocus,this.__manageFocus&&(this.__focusTrapController=new Je(this),this.__focusRestorationController=new Ge)}get _contentRoot(){return this}ready(){super.ready(),this.__manageFocus&&(this.addController(this.__focusTrapController),this.addController(this.__focusRestorationController))}get _focusRoot(){return this.$.overlay}_resetFocus(){if(this.__manageFocus&&(this.focusTrap&&this.__focusTrapController.releaseFocus(),this.restoreFocusOnClose&&this._shouldRestoreFocus())){let e=g(),t=!e;this.__focusRestorationController.restoreFocus({preventScroll:t,focusVisible:e})}}_saveFocus(){this.__manageFocus&&this.restoreFocusOnClose&&this.__focusRestorationController.saveFocus(this.restoreFocusNode)}_initFocus(){if(!this.__manageFocus||be(this._focusRoot))return;let e=ye(this._focusRoot);e.some(ve)||(e.find(e=>this.#e(e))??(this.autofocus?e[0]:null))?.focus({focusVisible:g()}),this.focusTrap&&this.__focusTrapController.trapFocus(this._focusRoot)}_shouldRestoreFocus(){let e=_();return e===document.body||this._deepContains(e)}_deepContains(e){if(this._contentRoot.contains(e))return!0;let t=e,n=e.ownerDocument;for(;t&&t!==n&&t!==this._contentRoot;)t=t.parentNode||t.host;return t===this._contentRoot}#e(e){let t=this._focusRoot,n=e;for(;n&&n!==t&&n!==this;){if(n.autofocus&&(n===e||customElements.get(n.localName)))return!0;n=n.assignedSlot||n.parentNode||n.host}return!1}}})))()}var B,V,Qe,$e,H,et;function tt(){return(tt=e((()=>{B=new Set,V=()=>[...B].filter(e=>!e.hasAttribute(`closing`)),Qe=e=>{let t=V(),n=t.indexOf(e);return n===-1?[]:t.slice(n+1)},$e=(e,t)=>e._deepContains(t),H=(e,t=e=>!0)=>e===V().filter(t).pop(),et=e=>class extends e{get _last(){return H(this)}get _isAttached(){return B.has(this)}bringToFront(){if(H(this))return;let e=Qe(this),t=e.filter(e=>e._hasOverlayPositionMixin&&$e(this,e));t.length!==e.length&&[this,...t].forEach(e=>{e.matches(`:popover-open`)&&(e.hidePopover(),e.showPopover()),e._removeAttachedInstance(),e._appendAttachedInstance()})}_enterModalState(){document.body.style.pointerEvents!==`none`&&(this._previousDocumentPointerEvents=document.body.style.pointerEvents,document.body.style.pointerEvents=`none`),V().forEach(e=>{e!==this&&e.toggleAttribute(`suppressed`,!0)})}_exitModalState(){this._previousDocumentPointerEvents!==void 0&&(document.body.style.pointerEvents=this._previousDocumentPointerEvents,delete this._previousDocumentPointerEvents);let e=V(),t;for(;(t=e.pop())&&!(t!==this&&(t.toggleAttribute(`suppressed`,!1),!t.modeless)););}_appendAttachedInstance(){B.add(this)}_removeAttachedInstance(){this._isAttached&&B.delete(this)}}})))()}function nt(e,t){let n=null,r,i=document.documentElement;function a(){r&&clearTimeout(r),n?.disconnect(),n=null}function o(s=!1,c=1){a();let{left:l,top:u,width:d,height:f}=e.getBoundingClientRect();if(s||t(),!d||!f)return;let ee=Math.floor(u),p=Math.floor(i.clientWidth-(l+d)),te=Math.floor(i.clientHeight-(u+f)),ne=Math.floor(l),re={rootMargin:`${-ee}px ${-p}px ${-te}px ${-ne}px`,threshold:Math.max(0,Math.min(1,c))||1},m=!0;function ie(e){let t=e[0].intersectionRatio;if(t!==c){if(!m)return o();t?o(!1,t):r=setTimeout(()=>{o(!1,1e-7)},1e3)}m=!1}n=new IntersectionObserver(ie,re),n.observe(e)}return o(!0),a}function rt(e){return e.getAnimations().filter(e=>e instanceof CSSAnimation&&e.effect.getComputedTiming().activeDuration>0)}function U(e,t,n){let r=[e];e.owner&&r.push(e.owner),typeof n==`string`?r.forEach(e=>{e.setAttribute(t,n)}):n?r.forEach(e=>{e.setAttribute(t,``)}):r.forEach(e=>{e.removeAttribute(t)})}function it(){return(it=e((()=>{})))()}var at;function ot(){return(ot=e((()=>{A(),R(),Ze(),tt(),at=e=>class extends Xe(et(e)){static get properties(){return{opened:{type:Boolean,notify:!0,observer:`_openedChanged`,reflectToAttribute:!0,sync:!0},owner:{type:Object,sync:!0},model:{type:Object,sync:!0},renderer:{type:Object,sync:!0},modeless:{type:Boolean,value:!1,reflectToAttribute:!0,observer:`_modelessChanged`,sync:!0},hidden:{type:Boolean,reflectToAttribute:!0,observer:`_hiddenChanged`,sync:!0},withBackdrop:{type:Boolean,value:!1,reflectToAttribute:!0,observer:`_withBackdropChanged`,sync:!0}}}static get observers(){return[`_rendererOrDataChanged(renderer, owner, model, opened)`]}get _rendererRoot(){return this}constructor(){super(),this._boundMouseDownListener=this._mouseDownListener.bind(this),this._boundMouseUpListener=this._mouseUpListener.bind(this),this._boundOutsideClickListener=this._outsideClickListener.bind(this),this._boundKeydownListener=this._keydownListener.bind(this),k&&(this._boundIosResizeListener=()=>this._detectIosNavbar())}firstUpdated(){super.firstUpdated(),this.popover=`manual`,this.addEventListener(`click`,()=>{}),this.$.backdrop&&this.$.backdrop.addEventListener(`click`,()=>{})}connectedCallback(){super.connectedCallback(),this._boundIosResizeListener&&(this._detectIosNavbar(),window.addEventListener(`resize`,this._boundIosResizeListener)),this.opened&&this._attachOverlay()}disconnectedCallback(){super.disconnectedCallback(),this.__scheduledOpen&&=(cancelAnimationFrame(this.__scheduledOpen),null),this._boundIosResizeListener&&window.removeEventListener(`resize`,this._boundIosResizeListener)}requestContentUpdate(){this.renderer&&this.renderer.call(this.owner,this._rendererRoot,this.owner,this.model)}close(e){let t=new CustomEvent(`vaadin-overlay-close`,{bubbles:!0,cancelable:!0,detail:{overlay:this,sourceEvent:e}});this.dispatchEvent(t),document.body.dispatchEvent(t),t.defaultPrevented||(this.opened=!1)}setBounds(e,t=!0){let n=this.$.overlay,r={...e};t&&n.style.position!==`absolute`&&(n.style.position=`absolute`),Object.keys(r).forEach(e=>{r[e]!==null&&!isNaN(r[e])&&(r[e]=`${r[e]}px`)}),Object.assign(n.style,r)}_detectIosNavbar(){if(!this.opened)return;let e=window.innerHeight,t=window.innerWidth>e,n=document.documentElement.clientHeight;t&&n>e?this.style.setProperty(`--vaadin-overlay-viewport-bottom`,`${n-e}px`):this.style.setProperty(`--vaadin-overlay-viewport-bottom`,`0px`)}_shouldAddGlobalListeners(){return!this.modeless}_addGlobalListeners(){this.__hasGlobalListeners||(this.__hasGlobalListeners=!0,document.addEventListener(`mousedown`,this._boundMouseDownListener),document.addEventListener(`mouseup`,this._boundMouseUpListener),document.documentElement.addEventListener(`click`,this._boundOutsideClickListener,!0))}_removeGlobalListeners(){this.__hasGlobalListeners&&(this.__hasGlobalListeners=!1,document.removeEventListener(`mousedown`,this._boundMouseDownListener),document.removeEventListener(`mouseup`,this._boundMouseUpListener),document.documentElement.removeEventListener(`click`,this._boundOutsideClickListener,!0))}_rendererOrDataChanged(e,t,n,r){let i=this._oldOwner!==t||this._oldModel!==n;this._oldModel=n,this._oldOwner=t;let a=this._oldRenderer!==e,o=this._oldRenderer!==void 0;this._oldRenderer=e;let s=this._oldOpened!==r;this._oldOpened=r,a&&o&&(this._rendererRoot.innerHTML=``,delete this._rendererRoot._$litPart$),r&&e&&(a||s||i)&&this.requestContentUpdate()}_modelessChanged(e){this.opened&&(this._shouldAddGlobalListeners()?this._addGlobalListeners():this._removeGlobalListeners()),e?this._exitModalState():this.opened&&this._enterModalState(),U(this,`modeless`,e)}_withBackdropChanged(e){U(this,`with-backdrop`,e)}_openedChanged(e,t){if(e){if(!this.isConnected){this.opened=!1;return}this._saveFocus(),this._animatedOpening(),this.__scheduledOpen=requestAnimationFrame(()=>{setTimeout(()=>{this._initFocus();let e=new CustomEvent(`vaadin-overlay-open`,{detail:{overlay:this},bubbles:!0});this.dispatchEvent(e),document.body.dispatchEvent(e)})}),document.addEventListener(`keydown`,this._boundKeydownListener),this._shouldAddGlobalListeners()&&this._addGlobalListeners()}else t&&(this.__scheduledOpen&&=(cancelAnimationFrame(this.__scheduledOpen),null),this._resetFocus(),this._animatedClosing(),document.removeEventListener(`keydown`,this._boundKeydownListener),this._shouldAddGlobalListeners()&&this._removeGlobalListeners())}_hiddenChanged(e){e&&this.hasAttribute(`closing`)&&this._flushAnimation(`closing`)}_enqueueAnimation(e,t){let n=rt(this);if(n.length===0){t();return}let r=`__${e}Handler`,i=()=>{this[r]===i&&(delete this[r],t())};this[r]=i,Promise.all(n.map(e=>e.finished)).then(i,i)}_flushAnimation(e){let t=`__${e}Handler`;typeof this[t]==`function`&&this[t]()}_animatedOpening(){this._isAttached&&this.hasAttribute(`closing`)&&this._flushAnimation(`closing`),this._attachOverlay(),this._appendAttachedInstance(),this.modeless||this._enterModalState(),U(this,`opening`,!0),this._enqueueAnimation(`opening`,()=>{this._finishOpening()})}_attachOverlay(){this.matches(`:popover-open`)||this.showPopover()}_finishOpening(){U(this,`opening`,!1)}_finishClosing(){this._detachOverlay(),this._removeAttachedInstance(),this.toggleAttribute(`suppressed`,!1),U(this,`closing`,!1),this.dispatchEvent(new CustomEvent(`vaadin-overlay-closed`))}_animatedClosing(){this.hasAttribute(`opening`)&&this._flushAnimation(`opening`),this._isAttached&&(this._exitModalState(),U(this,`closing`,!0),this.dispatchEvent(new CustomEvent(`vaadin-overlay-closing`)),this._enqueueAnimation(`closing`,()=>{this._finishClosing()}))}_detachOverlay(){this.hidePopover()}_mouseDownListener(e){this._mouseDownInside=e.composedPath().indexOf(this.$.overlay)>=0}_mouseUpListener(e){this._mouseUpInside=e.composedPath().indexOf(this.$.overlay)>=0}_shouldCloseOnOutsideClick(e){return this._last}_outsideClickListener(e){if(e.composedPath().includes(this.$.overlay)||this._mouseDownInside||this._mouseUpInside){this._mouseDownInside=!1,this._mouseUpInside=!1;return}if(!this._shouldCloseOnOutsideClick(e))return;let t=new CustomEvent(`vaadin-overlay-outside-click`,{cancelable:!0,detail:{sourceEvent:e}});this.dispatchEvent(t),this.opened&&!t.defaultPrevented&&(this.close(e),!this.opened&&!this.modeless&&Ue(e))}_keydownListener(e){if(this._last&&!e.defaultPrevented&&(this._shouldAddGlobalListeners()||e.composedPath().includes(this._focusRoot))&&e.key===`Escape`){let t=new CustomEvent(`vaadin-overlay-escape-press`,{cancelable:!0,detail:{sourceEvent:e}});this.dispatchEvent(t),this.opened&&!t.defaultPrevented&&this.close(e)}}}})))()}var W,G,st,ct;function lt(){return(lt=e((()=>{W={start:`top`,end:`bottom`},G={start:`left`,end:`right`},st=new ResizeObserver(e=>{setTimeout(()=>{e.forEach(e=>{e.target.__overlay&&e.target.__overlay._updatePosition()})})}),ct=e=>class extends e{static get properties(){return{positionTarget:{type:Object,value:null,sync:!0},horizontalAlign:{type:String,value:`start`,sync:!0},verticalAlign:{type:String,value:`top`,sync:!0},noHorizontalOverlap:{type:Boolean,value:!1,sync:!0},noVerticalOverlap:{type:Boolean,value:!1,sync:!0},requiredVerticalSpace:{type:Number,value:0,sync:!0}}}constructor(){super(),this._hasOverlayPositionMixin=!0,this.__onScroll=this.__onScroll.bind(this),this._updatePosition=this._updatePosition.bind(this)}connectedCallback(){super.connectedCallback(),this.opened&&this.__addUpdatePositionEventListeners()}disconnectedCallback(){super.disconnectedCallback(),this.__removeUpdatePositionEventListeners()}updated(e){if(super.updated(e),e.has(`positionTarget`)){let t=e.get(`positionTarget`);this.__oldContentWidth=void 0,this.__oldContentHeight=void 0,(!this.positionTarget&&t||this.positionTarget&&!t&&this.__margins)&&this.__resetPosition()}(e.has(`opened`)||e.has(`positionTarget`))&&this.__updatePositionSettings(this.opened,this.positionTarget),[`horizontalAlign`,`verticalAlign`,`noHorizontalOverlap`,`noVerticalOverlap`,`requiredVerticalSpace`].some(t=>e.has(t))&&this._updatePosition()}__addUpdatePositionEventListeners(){window.visualViewport.addEventListener(`resize`,this._updatePosition),window.visualViewport.addEventListener(`scroll`,this.__onScroll,!0),this.__positionTargetAncestorRootNodes=xe(this.positionTarget),this.__positionTargetAncestorRootNodes.forEach(e=>{e.addEventListener(`scroll`,this.__onScroll,!0)}),this.positionTarget&&(this.__observePositionTargetMove=nt(this.positionTarget,()=>{this._updatePosition()}))}__removeUpdatePositionEventListeners(){window.visualViewport.removeEventListener(`resize`,this._updatePosition),window.visualViewport.removeEventListener(`scroll`,this.__onScroll,!0),this.__positionTargetAncestorRootNodes&&=(this.__positionTargetAncestorRootNodes.forEach(e=>{e.removeEventListener(`scroll`,this.__onScroll,!0)}),null),this.__observePositionTargetMove&&=(this.__observePositionTargetMove(),null)}__updatePositionSettings(e,t){if(this.__removeUpdatePositionEventListeners(),t&&(t.__overlay=null,st.unobserve(t),e&&(this.__addUpdatePositionEventListeners(),t.__overlay=this,st.observe(t))),e){let e=getComputedStyle(this);this.__margins||(this.__margins={},[`top`,`bottom`,`left`,`right`].forEach(t=>{this.__margins[t]=parseInt(e[t],10)})),this._updatePosition(),requestAnimationFrame(()=>this._updatePosition())}}__onScroll(e){e.target instanceof Node&&this._deepContains(e.target)||this._updatePosition()}__resetPosition(){this.__margins=null,Object.assign(this.style,{justifyContent:``,alignItems:``,top:``,bottom:``,left:``,right:``}),U(this,`bottom-aligned`,!1),U(this,`top-aligned`,!1),U(this,`end-aligned`,!1),U(this,`start-aligned`,!1)}_updatePosition(){if(!this.positionTarget||!this.opened||!this.__margins)return;let e=this.positionTarget.getBoundingClientRect();if(e.width===0&&e.height===0&&this.opened){this.opened=!1;return}let t=this.__shouldAlignStartVertically(e);this.style.justifyContent=t?`flex-start`:`flex-end`;let n=this.__isRTL,r=this.__shouldAlignStartHorizontally(e,n),i=!n&&r||n&&!r;this.style.alignItems=i?`flex-start`:`flex-end`;let a=this.getBoundingClientRect(),o=this.__calculatePositionInOneDimension(e,a,this.noVerticalOverlap,W,this,t),s=this.__calculatePositionInOneDimension(e,a,this.noHorizontalOverlap,G,this,r);Object.assign(this.style,o,s),U(this,`bottom-aligned`,!t),U(this,`top-aligned`,t),U(this,`end-aligned`,!i),U(this,`start-aligned`,i)}__shouldAlignStartHorizontally(e,t){let n=Math.max(this.__oldContentWidth||0,this.$.overlay.offsetWidth);this.__oldContentWidth=this.$.overlay.offsetWidth;let r=Math.min(window.innerWidth,document.documentElement.clientWidth),i=!t&&this.horizontalAlign===`start`||t&&this.horizontalAlign===`end`;return this.__shouldAlignStart(e,n,r,this.__margins,i,this.noHorizontalOverlap,G)}__shouldAlignStartVertically(e){let t=this.requiredVerticalSpace||Math.max(this.__oldContentHeight||0,this.$.overlay.offsetHeight);this.__oldContentHeight=this.$.overlay.offsetHeight;let n=Math.min(window.innerHeight,document.documentElement.clientHeight),r=this.verticalAlign===`top`;return this.__shouldAlignStart(e,t,n,this.__margins,r,this.noVerticalOverlap,W)}__shouldAlignStart(e,t,n,r,i,a,o){let s=n-e[a?o.end:o.start]-r[o.end],c=e[a?o.start:o.end]-r[o.start],l=i?s:c;return i===(l>(i?c:s)||l>t)}__adjustBottomProperty(e,t,n){let r;if(e===t.end){if(t.end===W.end){let e=Math.min(window.innerHeight,document.documentElement.clientHeight);n>e&&this.__oldViewportHeight&&(r=n-(this.__oldViewportHeight-e)),this.__oldViewportHeight=e}if(t.end===G.end){let e=Math.min(window.innerWidth,document.documentElement.clientWidth);n>e&&this.__oldViewportWidth&&(r=n-(this.__oldViewportWidth-e)),this.__oldViewportWidth=e}}return r}__calculatePositionInOneDimension(e,t,n,r,i,a){let o=a?r.start:r.end,s=a?r.end:r.start,c=parseFloat(i.style[o]||getComputedStyle(i)[o]),l=this.__adjustBottomProperty(o,r,c),u=t[a?r.start:r.end]-e[n===a?r.end:r.start],d=l?`${l}px`:`${c+u*(a?-1:1)}px`;return{[o]:d,[s]:``}}}})))()}var ut;function dt(){return(dt=e((()=>{ot(),lt(),ut=e=>class extends ct(at(e)){static get properties(){return{position:{type:String,reflectToAttribute:!0}}}_updatePosition(){if(super._updatePosition(),!this.positionTarget||!this.opened)return;this.removeAttribute(`arrow-centered`);let e=this.positionTarget.getBoundingClientRect(),t=this.$.overlay.getBoundingClientRect(),n=Math.min(window.innerWidth,document.documentElement.clientWidth),r=!1;if(t.left<0?(this.style.left=`0px`,this.style.right=``,r=!0):t.right>n&&(this.style.right=`0px`,this.style.left=``,r=!0),!r&&(this.position===`bottom`||this.position===`top`)){let n=e.width/2-t.width/2;if(this.style.left){let e=t.left+n;e>0&&(this.style.left=`${e}px`,this.setAttribute(`arrow-centered`,``))}if(this.style.right){let e=parseFloat(this.style.right)+n;e>0&&(this.style.right=`${e}px`,this.setAttribute(`arrow-centered`,``))}}if(this.position===`start`||this.position===`end`){let n=e.height/2-t.height/2;this.style.top=`${t.top+n}px`}}}})))()}var ft;function pt(){return(pt=e((()=>{de(),s(),ft=t`
  :host {
    --_vaadin-tooltip-default-offset: 4px;
    line-height: normal;
  }

  [part='overlay'] {
    overscroll-behavior: auto;
    overflow-wrap: break-word;
    max-width: var(--vaadin-tooltip-max-width, 40ch);
    padding: var(
      --vaadin-tooltip-padding,
      var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container)
    );
    border: var(--vaadin-tooltip-border-width, var(--vaadin-overlay-border-width, 1px)) solid
      var(--vaadin-tooltip-border-color, var(--vaadin-overlay-border-color, var(--vaadin-border-color-secondary)));
    border-radius: var(--vaadin-tooltip-border-radius, var(--vaadin-radius-m));
    background: var(--vaadin-tooltip-background, var(--vaadin-background-color));
    color: var(--vaadin-tooltip-text-color, inherit);
    font-size: var(--vaadin-tooltip-font-size, 0.9em);
    font-weight: var(--vaadin-tooltip-font-weight, inherit);
    line-height: var(--vaadin-tooltip-line-height, inherit);
    box-shadow: var(--vaadin-tooltip-shadow, 0 3px 8px -1px rgba(0, 0, 0, 0.2));
  }

  :host(:not([markdown])) [part='content'] {
    white-space: pre-wrap;
  }

  :host([position^='top'][top-aligned]) [part='overlay'],
  :host([position^='bottom'][top-aligned]) [part='overlay'] {
    margin-top: var(--vaadin-tooltip-offset-top, var(--_vaadin-tooltip-default-offset));
  }

  :host([position^='top'][bottom-aligned]) [part='overlay'],
  :host([position^='bottom'][bottom-aligned]) [part='overlay'] {
    margin-bottom: var(--vaadin-tooltip-offset-bottom, var(--_vaadin-tooltip-default-offset));
  }

  :host([position^='start'][start-aligned]) [part='overlay'],
  :host([position^='end'][start-aligned]) [part='overlay'] {
    margin-inline-start: var(--vaadin-tooltip-offset-start, var(--_vaadin-tooltip-default-offset));
  }

  :host([position^='start'][end-aligned]) [part='overlay'],
  :host([position^='end'][end-aligned]) [part='overlay'] {
    margin-inline-end: var(--vaadin-tooltip-offset-end, var(--_vaadin-tooltip-default-offset));
  }

  @media (forced-colors: active) {
    [part='overlay'] {
      border: 1px dashed !important;
    }
  }
`})))()}var mt;function ht(){return(ht=e((()=>{s(),p(),te(),ce(),I(),dt(),me(),se(),pt(),mt=class extends ut(fe(ne(ie(he(o))))){static get is(){return`vaadin-tooltip-overlay`}static get styles(){return[F,ft]}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}static get manageFocus(){return!1}render(){return l`
      <div part="overlay" id="overlay">
        <div part="content" id="content"><slot></slot></div>
      </div>
    `}},ee(mt)})))()}var gt;function _t(){return(_t=e((()=>{gt=e=>class extends e{static get properties(){return{position:{type:String},_position:{type:String,value:`bottom`},__effectivePosition:{type:String,computed:`__computePosition(position, _position)`}}}__computeHorizontalAlign(e){return[`top-end`,`bottom-end`,`start-top`,`start`,`start-bottom`].includes(e)?`end`:`start`}__computeNoHorizontalOverlap(e){return[`start-top`,`start`,`start-bottom`,`end-top`,`end`,`end-bottom`].includes(e)}__computeNoVerticalOverlap(e){return[`top-start`,`top-end`,`top`,`bottom-start`,`bottom`,`bottom-end`].includes(e)}__computeVerticalAlign(e){return[`top-start`,`top-end`,`top`,`start-bottom`,`end-bottom`].includes(e)?`bottom`:`top`}__computePosition(e,t){return e||t}}})))()}var vt;function yt(){return(yt=e((()=>{oe(),f(),vt=e=>class extends e{static get properties(){return{for:{type:String,observer:`__forChanged`},target:{type:Object,sync:!0},__isConnected:{type:Boolean,sync:!0}}}static get observers(){return[`__targetOrConnectedChanged(target, __isConnected)`]}connectedCallback(){super.connectedCallback(),this.__isConnected=!0}disconnectedCallback(){super.disconnectedCallback(),this.__isConnected=!1}__forChanged(e){e&&(this.__setTargetByIdDebouncer=d.debounce(this.__setTargetByIdDebouncer,u,()=>this.__setTargetById(e)))}__setTargetById(e){if(!this.isConnected)return;let t=this.getRootNode().getElementById(e);t?this.target=t:console.warn(`No element with id="${e}" set via "for" property found on the page.`)}__targetOrConnectedChanged(e,t){this.__previousTarget&&(this.__previousTarget!==e||!t)&&this._removeTargetListeners(this.__previousTarget),e&&t&&this._addTargetListeners(e),this.__previousTarget=e}_addTargetListeners(e){}_removeTargetListeners(e){}}})))()}function bt(e,t,n){let r=St[t],i=new Set(e[r]);i.add(n),e[r]=[...i]}function xt(e,t,n){let r=St[t],i=new Set(e[r]);i.delete(n),e[r]=i.size>0?[...i]:null}var St;function Ct(){return(Ct=e((()=>{St={"aria-describedby":`ariaDescribedByElements`,"aria-labelledby":`ariaLabelledByElements`}})))()}var wt;function Tt(){return(Tt=e((()=>{Ct(),wt=e=>class extends e{#e=[];static get properties(){return{ariaTarget:{type:Object},ariaLinkMode:{type:String,value:`aria-describedby`},_effectiveAriaTarget:{type:Object,computed:`__computeAriaTarget(ariaTarget, target)`}}}connectedCallback(){super.connectedCallback(),this.#t()}disconnectedCallback(){super.disconnectedCallback(),this.#n()}updated(e){super.updated(e),(e.has(`_effectiveAriaTarget`)||e.has(`ariaLinkMode`))&&this.#r()}#t(){let e=this.ariaLinkMode,t=this._effectiveAriaTarget,n=this.__contentNode;n&&t&&e&&e!==`none`&&[t].flat().forEach(t=>{let r=t.getRootNode()!==this.getRootNode();r?bt(t,e,n):Ee(t,e,n.id),this.#e.push({target:t,mode:e,byReference:r})})}#n(){let e=this.__contentNode;this.#e.forEach(({target:t,mode:n,byReference:r})=>{r?xt(t,n,e):De(t,n,e.id)}),this.#e=[]}#r(){this.#n(),this.#t()}__computeAriaTarget(e,t){let n=Array.isArray(e)?e.some(e=>e?.nodeType===Node.ELEMENT_NODE):e;return e===null||n?e:t}}})))()}var K,q,Et,Dt,J,Y,X,Z,Q,Ot,kt;function At(){return(At=e((()=>{h(),E(),w(),_t(),yt(),Tt(),a(),K=500,q=K,Et=K,Dt=K,J=new Set,Y=!1,X=null,Z=null,Q=null,Ot=class{constructor(e){this.host=e}get focusDelay(){let e=this.host;return e.focusDelay!=null&&e.focusDelay>=0?e.focusDelay:q}get hoverDelay(){let e=this.host;return e.hoverDelay!=null&&e.hoverDelay>=0?e.hoverDelay:Et}get hideDelay(){let e=this.host;return e.hideDelay!=null&&e.hideDelay>=0?e.hideDelay:Dt}get isClosing(){return J.has(this.host)}open(e={immediate:!1}){let{immediate:t,hover:n,focus:r}=e,i=n&&this.hoverDelay>0,a=r&&this.focusDelay>0;!t&&(i||a)&&!this.__closeTimeout?this.__warmupTooltip(a):this.__showTooltip()}close(e){!e&&this.hideDelay>0?this.__scheduleClose():(this.__abortClose(),this._setOpened(!1)),this.__abortWarmUp(),Y&&(this.__abortCooldown(),this.__scheduleCooldown())}_isOpened(){return this.host.opened}_setOpened(e){this.host.opened=e}__flushClosingTooltips(){J.forEach(e=>{e._stateController.close(!0),J.delete(e)})}__showTooltip(){this.__abortClose(),this.__flushClosingTooltips(),this._setOpened(!0),Y=!0,this.__abortWarmUp(),this.__abortCooldown()}__warmupTooltip(e){this._isOpened()||(Y?this.__showTooltip():X!=null&&Z.isConnected||(this.__abortWarmUp(),this.__scheduleWarmUp(e)))}__abortClose(){this.__closeTimeout&&=(clearTimeout(this.__closeTimeout),null),this.isClosing&&J.delete(this.host)}__abortCooldown(){Q&&=(clearTimeout(Q),null)}__abortWarmUp(){X&&(clearTimeout(X),X=null,Z=null)}__scheduleClose(){this._isOpened()&&!this.isClosing&&(J.add(this.host),this.__closeTimeout=setTimeout(()=>{J.delete(this.host),this.__closeTimeout=null,this._setOpened(!1)},this.hideDelay))}__scheduleCooldown(){Q=setTimeout(()=>{Q=null,Y=!1},this.hideDelay)}__scheduleWarmUp(e){let t=e?this.focusDelay:this.hoverDelay;Z=this.host,X=setTimeout(()=>{X=null,Z=null,this.host.isConnected&&this.__showTooltip()},t)}},kt=e=>class extends wt(gt(vt(e))){static get properties(){return{context:{type:Object,sync:!0,value:()=>({})},focusDelay:{type:Number},generator:{type:Object},hideDelay:{type:Number},hoverDelay:{type:Number},manual:{type:Boolean,value:!1,sync:!0},opened:{type:Boolean,value:!1,reflectToAttribute:!0,observer:`__openedChanged`,sync:!0},shouldShow:{type:Object,value:()=>(e,t)=>!0},text:{type:String},markdown:{type:Boolean,value:!1,reflectToAttribute:!0},__isTargetHidden:{type:Boolean,value:!1},_isConnected:{type:Boolean,sync:!0}}}static setDefaultFocusDelay(e){q=e!=null&&e>=0?e:K}static setDefaultHideDelay(e){Dt=e!=null&&e>=0?e:K}static setDefaultHoverDelay(e){Et=e!=null&&e>=0?e:K}constructor(){super(),this._uniqueId=`vaadin-tooltip-${C()}`,this.__onFocusin=this.__onFocusin.bind(this),this.__onFocusout=this.__onFocusout.bind(this),this.__onMouseDown=this.__onMouseDown.bind(this),this.__onMouseEnter=this.__onMouseEnter.bind(this),this.__onMouseLeave=this.__onMouseLeave.bind(this),this.__onKeyDown=this.__onKeyDown.bind(this),this.__onOverlayOpen=this.__onOverlayOpen.bind(this),this.__targetVisibilityObserver=new IntersectionObserver(e=>{e.forEach(e=>this.__onTargetVisibilityChange(e.isIntersecting))},{threshold:0}),this._stateController=new Ot(this)}connectedCallback(){super.connectedCallback(),this._isConnected=!0,document.body.addEventListener(`vaadin-overlay-open`,this.__onOverlayOpen)}disconnectedCallback(){super.disconnectedCallback(),this.opened&&!this.manual&&this._stateController.close(!0),this._isConnected=!1,document.body.removeEventListener(`vaadin-overlay-open`,this.__onOverlayOpen)}ready(){super.ready(),this._overlayElement=this.$.overlay,this.__contentController=new T(this,`overlay`,`div`,{initializer:e=>{e.id=this._uniqueId,e.setAttribute(`role`,`tooltip`),this.__contentNode=e}}),this.addController(this.__contentController)}updated(e){super.updated(e),(e.has(`text`)||e.has(`generator`)||e.has(`context`)||e.has(`markdown`))&&this.__updateContent()}__openedChanged(e,t){e?document.addEventListener(`keydown`,this.__onKeyDown,!0):t&&document.removeEventListener(`keydown`,this.__onKeyDown,!0)}_addTargetListeners(e){e.addEventListener(`mouseenter`,this.__onMouseEnter),e.addEventListener(`mouseleave`,this.__onMouseLeave),e.addEventListener(`focusin`,this.__onFocusin),e.addEventListener(`focusout`,this.__onFocusout),e.addEventListener(`mousedown`,this.__onMouseDown),requestAnimationFrame(()=>{this.__targetVisibilityObserver.observe(e)})}_removeTargetListeners(e){e.removeEventListener(`mouseenter`,this.__onMouseEnter),e.removeEventListener(`mouseleave`,this.__onMouseLeave),e.removeEventListener(`focusin`,this.__onFocusin),e.removeEventListener(`focusout`,this.__onFocusout),e.removeEventListener(`mousedown`,this.__onMouseDown),this.__targetVisibilityObserver.unobserve(e)}__onFocusin(e){this.manual||g()&&(this.target.contains(e.relatedTarget)||this.__isShouldShow()&&(this._overlayElement.hasAttribute(`hidden`)||(this.__focusInside=!0,this.__isTargetHidden||this.__hoverInside&&this.opened||this._stateController.open({focus:!0}))))}__onFocusout(e){this.manual||this.target.contains(e.relatedTarget)||(this.__focusInside=!1,this.__hoverInside||this._stateController.close(!0))}__onKeyDown(e){this.manual||e.key===`Escape`&&(e.stopPropagation(),this._stateController.close(!0))}__onMouseDown(){this.manual||this._stateController.close(!0)}__onMouseEnter(){this.manual||this.__isShouldShow()&&(this._overlayElement.hasAttribute(`hidden`)||this.__hoverInside||(this.__hoverInside=!0,this.__isTargetHidden||this.__focusInside&&this.opened||this._stateController.open({hover:!0})))}__onMouseLeave(e){e.relatedTarget!==this._overlayElement&&this.__handleMouseLeave()}__onOverlayMouseEnter(){this.manual||this._stateController.isClosing&&this._stateController.open({immediate:!0})}__onOverlayMouseLeave(e){e.relatedTarget!==this.target&&this.__handleMouseLeave()}__onOverlayMouseDown(e){e.stopPropagation()}__onOverlayClick(e){e.stopPropagation()}__handleMouseLeave(){this.manual||(this.__hoverInside=!1,this.__focusInside||this._stateController.close())}__onOverlayOpen(){this.manual||this._overlayElement.opened&&!this._overlayElement._last&&this._stateController.close(!0)}__onTargetVisibilityChange(e){if(this.manual)return;let t=this.__isTargetHidden;this.__isTargetHidden=!e,t&&e&&(this.__focusInside||this.__hoverInside)?this._stateController.open({immediate:!0}):!e&&this.opened&&this._stateController.close(!0)}__isShouldShow(){return typeof this.shouldShow!=`function`||this.shouldShow(this.target,this.context)===!0}async __updateContent(){let e=typeof this.generator==`function`?this.generator(this.context):this.text,t=this.__contentNode.textContent;this.markdown&&e?(await this.constructor.__importMarkdownHelpers()).renderMarkdownToElement(this.__contentNode,e):this.__contentNode.textContent=e||``,this.$.overlay.toggleAttribute(`hidden`,this.__contentNode.textContent.trim()===``);let n=this.__contentNode.textContent;n!==t&&this.dispatchEvent(new CustomEvent(`content-changed`,{detail:{content:n}}))}static __importMarkdownHelpers(){return this.__markdownHelpers||=c(()=>import(`./markdown-helpers-BoZnNayV.js`).then(e=>(e.t(),e.n)),__vite__mapDeps([0,1]),import.meta.url),this.__markdownHelpers}}})))()}var $;function jt(){return(jt=e((()=>{ht(),s(),b(),p(),re(),ce(),m(),At(),$=class extends kt(ue(pe(ie(o)))){static get is(){return`vaadin-tooltip`}static get styles(){return t`
      :host {
        display: contents;
      }
    `}render(){let e=this.__effectivePosition;return l`
      <vaadin-tooltip-overlay
        id="overlay"
        .owner="${this}"
        theme="${v(this._theme)}"
        .opened="${this._isConnected&&this.opened}"
        .positionTarget="${this.target}"
        .position="${e}"
        ?no-horizontal-overlap="${this.__computeNoHorizontalOverlap(e)}"
        ?no-vertical-overlap="${this.__computeNoVerticalOverlap(e)}"
        .horizontalAlign="${this.__computeHorizontalAlign(e)}"
        .verticalAlign="${this.__computeVerticalAlign(e)}"
        @click="${this.__onOverlayClick}"
        @mousedown="${this.__onOverlayMouseDown}"
        @mouseenter="${this.__onOverlayMouseEnter}"
        @mouseleave="${this.__onOverlayMouseLeave}"
        modeless
        ?markdown="${this.markdown}"
        exportparts="overlay, content"
        ><slot name="overlay"></slot
      ></vaadin-tooltip-overlay>
    `}},ee($)})))()}export{S as $,P as A,Me as B,Ye as C,We as D,R as E,Ie as F,w as G,T as H,Le as I,Se as J,Ee as K,k as L,N as M,A as N,I as O,Fe as P,De as Q,Be as R,qe as S,Ke as T,E as U,Ne as V,C as W,Ae as X,ke as Y,Oe as Z,H as _,gt as a,Ze as b,dt as c,at as d,b as et,ot as f,tt as g,Qe as h,yt as i,M as j,F as k,ct as l,U as m,jt as n,v as nt,_t as o,it as p,Ce as q,vt as r,ut as s,$ as t,y as tt,lt as u,$e as v,Ge as w,Je as x,Xe as y,Ve as z};