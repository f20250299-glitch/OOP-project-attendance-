import{n as e}from"./rolldown-runtime-CNOWq4Kh.js";import{E as t,m as n,p as r,y as i}from"./generated-DRPBS0FL.js";import{A as a,C as o,D as s,E as c,M as ee,N as te,_ as l,a as ne,b as re,f as ie,k as ae,o as oe,p as se,t as ce,v as u,y as le}from"./style-props-QmluT10N.js";import{n as ue,t as de}from"./lumo-injection-mixin-BPly4TDa.js";import{$ as d,B as fe,H as pe,K as me,Q as he,U as ge,V as _e,Y as ve}from"./vaadin-tooltip-C0KjKOlV.js";import{a as ye,r as be}from"./focus-utils-C5y0Ld0m.js";import{n as xe,t as Se}from"./focus-mixin-Cpp0c0G8.js";var f;function p(){return(p=e((()=>{ce(),r(),f=t`
  :host {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    text-align: center;
    gap: var(--vaadin-button-gap, 0 var(--vaadin-gap-s));
    white-space: var(--vaadin-button-label-wrap, normal);
    -webkit-tap-highlight-color: transparent;
    -webkit-user-select: none;
    user-select: none;
    cursor: var(--vaadin-clickable-cursor);
    box-sizing: border-box;
    flex-shrink: 0;
    height: var(--vaadin-button-height, fit-content);
    margin: var(--vaadin-button-margin, 0);
    padding: var(--vaadin-button-padding, var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container));
    font-family: var(--vaadin-button-font-family, inherit);
    font-size: var(--vaadin-button-font-size, inherit);
    line-height: var(--vaadin-button-line-height, inherit);
    font-weight: var(--vaadin-button-font-weight, 500);
    color: var(--vaadin-button-text-color, var(--vaadin-text-color));
    background: var(--vaadin-button-background, var(--vaadin-background-container));
    background-origin: border-box;
    border: var(--vaadin-button-border-width, 1px) solid
      var(--vaadin-button-border-color, var(--vaadin-border-color-secondary));
    border-radius: var(--vaadin-button-border-radius, var(--vaadin-radius-m));
    touch-action: manipulation;
  }

  :host([hidden]) {
    display: none !important;
  }

  .vaadin-button-container,
  [part='prefix'],
  [part='suffix'] {
    display: contents;
  }

  [part='label'] {
    overflow: hidden;
    text-overflow: ellipsis;
  }

  :host(:is([focus-ring], :focus-visible)) {
    outline: var(--vaadin-focus-ring-width) solid var(--vaadin-focus-ring-color);
    outline-offset: 1px;
  }

  :host([theme~='primary']) {
    --vaadin-button-background: var(--vaadin-text-color);
    --vaadin-button-text-color: var(--vaadin-background-color);
    --vaadin-button-border-color: transparent;
  }

  :host([theme~='tertiary']) {
    background: transparent;
    border-color: transparent;
  }

  :host([disabled]) {
    pointer-events: var(--_vaadin-button-disabled-pointer-events, none);
    cursor: var(--vaadin-disabled-cursor);
    opacity: 0.5;
  }

  :host([disabled][theme~='primary']) {
    --vaadin-button-text-color: var(--vaadin-background-container-strong);
    --vaadin-button-background: var(--vaadin-text-color-disabled);
  }

  @media (forced-colors: active) {
    :host {
      --vaadin-button-border-width: 1px;
      --vaadin-button-background: ButtonFace;
      --vaadin-button-text-color: ButtonText;
    }

    :host([theme~='primary']) {
      forced-color-adjust: none;
      --vaadin-button-background: CanvasText;
      --vaadin-button-text-color: Canvas;
      --vaadin-icon-color: Canvas;
    }

    ::slotted(*) {
      forced-color-adjust: auto;
    }

    :host([disabled]) {
      --vaadin-button-background: transparent !important;
      --vaadin-button-border-color: GrayText !important;
      --vaadin-button-text-color: GrayText !important;
      opacity: 1;
    }
  }
`})))()}function m(e){return ze.indexOf(e)>-1}function Ce(e){m(e)}function h(e){let t=e.type;if(!m(t))return!1;if(t===`mousemove`){let t=e.buttons??1;return e instanceof window.MouseEvent&&!Ve&&(t=Be[e.which]||0),!!(t&1)}return(e.button??0)===0}function we(e){if(e.type===`click`){if(e.detail===0)return!0;let t=_(e);if(!t.nodeType||t.nodeType!==Node.ELEMENT_NODE)return!0;let n=t.getBoundingClientRect(),r=e.pageX,i=e.pageY;return!(r>=n.left&&r<=n.right&&i>=n.top&&i<=n.bottom)}return!1}function Te(e){let t=`auto`,n=j(e);for(let e=0,r;e<n.length;e++)if(r=n[e],r[D]){t=r[D];break}return t}function Ee(e,t,n){e.movefn=t,e.upfn=n,document.addEventListener(`mousemove`,t),document.addEventListener(`mouseup`,n)}function g(e){document.removeEventListener(`mousemove`,e.movefn),document.removeEventListener(`mouseup`,e.upfn),e.movefn=null,e.upfn=null}function De(e,t){let n=document.elementFromPoint(e,t),r=n;for(;r?.shadowRoot&&!window.ShadyDOM;){let i=r;if(r=r.shadowRoot.elementFromPoint(e,t),i===r)break;r&&(n=r)}return n}function _(e){let t=j(e);return t.length>0?t[0]:e.target}function Oe(e){let t=e.type,n=e.currentTarget[T];if(!n)return;let r=n[t];if(!r)return;if(!e[E]&&(e[E]={},t.startsWith(`touch`))){let n=e.changedTouches[0];if(t===`touchstart`&&e.touches.length===1&&(A.touch.id=n.identifier),A.touch.id!==n.identifier)return;w||(t===`touchstart`||t===`touchmove`)&&ke(e)}let i=e[E];if(!i.skip){for(let t=0,n;t<N.length;t++)n=N[t],r[n.name]&&!i[n.name]&&n.flow&&n.flow.start.indexOf(e.type)>-1&&n.reset&&n.reset();for(let n=0,a;n<N.length;n++)a=N[n],r[a.name]&&!i[a.name]&&(i[a.name]=!0,a[t](e))}}function ke(e){let t=e.changedTouches[0],n=e.type;if(n===`touchstart`)A.touch.x=t.clientX,A.touch.y=t.clientY,A.touch.scrollDecided=!1;else if(n===`touchmove`){if(A.touch.scrollDecided)return;A.touch.scrollDecided=!0;let n=Te(e),r=!1,i=Math.abs(A.touch.x-t.clientX),a=Math.abs(A.touch.y-t.clientY);e.cancelable&&(n===`none`?r=!0:n===`pan-x`?r=a>i:n===`pan-y`&&(r=i>a)),r?e.preventDefault():x(`track`)}}function v(e,t,n){return M[t]?(je(e,t,n),!0):!1}function Ae(e,t,n){return M[t]?(Me(e,t,n),!0):!1}function je(e,t,n){let r=M[t],i=r.deps,a=r.name,o=e[T];o||(e[T]=o={});for(let t=0,n,r;t<i.length;t++)n=i[t],He&&m(n)&&n!==`click`||(r=o[n],r||(o[n]=r={_count:0}),r._count===0&&e.addEventListener(n,Oe,Ce(n)),r[a]=(r[a]||0)+1,r._count=(r._count||0)+1);e.addEventListener(t,n),r.touchAction&&Pe(e,r.touchAction)}function Me(e,t,n){let r=M[t],i=r.deps,a=r.name,o=e[T];if(o)for(let t=0,n,r;t<i.length;t++)n=i[t],r=o[n],r?.[a]&&(r[a]=(r[a]||1)-1,r._count=(r._count||1)-1,r._count===0&&e.removeEventListener(n,Oe,Ce(n)));e.removeEventListener(t,n)}function y(e){N.push(e),e.emits.forEach(t=>{M[t]=e})}function Ne(e){for(let t=0,n;t<N.length;t++){n=N[t];for(let t=0,r;t<n.emits.length;t++)if(r=n.emits[t],r===e)return n}return null}function Pe(e,t){w&&e instanceof HTMLElement&&a.run(()=>{e.style.touchAction=t}),e[D]=t}function b(e,t,n){let r=new Event(t,{bubbles:!0,cancelable:!0,composed:!0});if(r.detail=n,Le(e).dispatchEvent(r),r.defaultPrevented){let e=n.preventer||n.sourceEvent;e?.preventDefault&&e.preventDefault()}}function x(e){let t=Ne(e);t.info&&(t.info.prevent=!0)}function S(e,t,n,r){t&&b(t,e,{x:n.clientX,y:n.clientY,sourceEvent:n,preventer:r,prevent(e){return x(e)}})}function Fe(e,t,n){if(e.prevent)return!1;if(e.started)return!0;let r=Math.abs(e.x-t),i=Math.abs(e.y-n);return r>=k||i>=k}function C(e,t,n){if(!t)return;let r=e.moves[e.moves.length-2],i=e.moves[e.moves.length-1],a=i.x-e.x,o=i.y-e.y,s,c=0;r&&(s=i.x-r.x,c=i.y-r.y),b(t,`track`,{state:e.state,x:n.clientX,y:n.clientY,dx:a,dy:o,ddx:s,ddy:c,sourceEvent:n,hover(){return De(n.clientX,n.clientY)}})}function Ie(e,t,n){let r=Math.abs(t.clientX-e.x),i=Math.abs(t.clientY-e.y),a=_(n||t);!a||Ue[a.localName]&&a.hasAttribute(`disabled`)||(isNaN(r)||isNaN(i)||r<=O&&i<=O||we(t))&&(e.prevent||b(a,`tap`,{x:t.clientX,y:t.clientY,sourceEvent:t,preventer:n}))}var Le,w,T,E,D,O,k,Re,ze,Be,Ve,He,Ue,A,j,M,N;function P(){return(P=e((()=>{ae(),Le=e=>e,w=typeof document.head.style.touchAction==`string`,T=`__polymerGestures`,E=`__polymerGesturesHandled`,D=`__polymerGesturesTouchAction`,O=25,k=5,Re=2,ze=[`mousedown`,`mousemove`,`mouseup`,`click`],Be=[0,1,4,2],Ve=(function(){try{return new MouseEvent(`test`,{buttons:1}).buttons===1}catch{return!1}})(),(function(){try{let e=Object.defineProperty({},"passive",{get(){}});window.addEventListener(`test`,null,e),window.removeEventListener(`test`,null,e)}catch{}})(),He=navigator.userAgent.match(/iP(?:[oa]d|hone)|Android/u),Ue={button:!0,command:!0,fieldset:!0,input:!0,keygen:!0,optgroup:!0,option:!0,select:!0,textarea:!0},A={mouse:{target:null,mouseIgnoreJob:null},touch:{x:0,y:0,id:-1,scrollDecided:!1}},j=window.ShadyDOM&&window.ShadyDOM.noPatch?window.ShadyDOM.composedPath:e=>e.composedPath&&e.composedPath()||[],M={},N=[],y({name:`downup`,deps:[`mousedown`,`touchstart`,`touchend`],flow:{start:[`mousedown`,`touchstart`],end:[`mouseup`,`touchend`]},emits:[`down`,`up`],info:{movefn:null,upfn:null},reset(){g(this.info)},mousedown(e){if(!h(e))return;let t=_(e),n=this;Ee(this.info,e=>{h(e)||(S(`up`,t,e),g(n.info))},e=>{h(e)&&S(`up`,t,e),g(n.info)}),S(`down`,t,e)},touchstart(e){S(`down`,_(e),e.changedTouches[0],e)},touchend(e){S(`up`,_(e),e.changedTouches[0],e)}}),y({name:`track`,touchAction:`none`,deps:[`mousedown`,`touchstart`,`touchmove`,`touchend`],flow:{start:[`mousedown`,`touchstart`],end:[`mouseup`,`touchend`]},emits:[`track`],info:{x:0,y:0,state:`start`,started:!1,moves:[],addMove(e){this.moves.length>Re&&this.moves.shift(),this.moves.push(e)},movefn:null,upfn:null,prevent:!1},reset(){this.info.state=`start`,this.info.started=!1,this.info.moves=[],this.info.x=0,this.info.y=0,this.info.prevent=!1,g(this.info)},mousedown(e){if(!h(e))return;let t=_(e),n=this,r=e=>{let r=e.clientX,i=e.clientY;Fe(n.info,r,i)&&(n.info.state=n.info.started?e.type===`mouseup`?`end`:`track`:`start`,n.info.state===`start`&&x(`tap`),n.info.addMove({x:r,y:i}),h(e)||(n.info.state=`end`,g(n.info)),t&&C(n.info,t,e),n.info.started=!0)};Ee(this.info,r,e=>{n.info.started&&r(e),g(n.info)}),this.info.x=e.clientX,this.info.y=e.clientY},touchstart(e){let t=e.changedTouches[0];this.info.x=t.clientX,this.info.y=t.clientY},touchmove(e){let t=_(e),n=e.changedTouches[0],r=n.clientX,i=n.clientY;Fe(this.info,r,i)&&(this.info.state===`start`&&x(`tap`),this.info.addMove({x:r,y:i}),C(this.info,t,n),this.info.state=`track`,this.info.started=!0)},touchend(e){let t=_(e),n=e.changedTouches[0];this.info.started&&(this.info.state=`end`,this.info.addMove({x:n.clientX,y:n.clientY}),C(this.info,t,n))}}),y({name:`tap`,deps:[`mousedown`,`click`,`touchstart`,`touchend`],flow:{start:[`mousedown`,`touchstart`],end:[`click`,`touchend`]},emits:[`tap`],info:{x:NaN,y:NaN,prevent:!1},reset(){this.info.x=NaN,this.info.y=NaN,this.info.prevent=!1},mousedown(e){h(e)&&(this.info.x=e.clientX,this.info.y=e.clientY)},click(e){h(e)&&Ie(this.info,e)},touchstart(e){let t=e.changedTouches[0];this.info.x=t.clientX,this.info.y=t.clientY},touchend(e){Ie(this.info,e.changedTouches[0],e)}})})))()}var We,F;function I(){return(I=e((()=>{u(),We=e=>class extends e{static get properties(){return{disabled:{type:Boolean,value:!1,observer:`_disabledChanged`,reflectToAttribute:!0,sync:!0}}}_disabledChanged(e){this._setAriaDisabled(e)}_setAriaDisabled(e){d(this,`aria-disabled`,e)}click(){this.disabled||super.click()}},F=l(We)})))()}var Ge,Ke;function L(){return(L=e((()=>{u(),Ge=e=>class extends e{ready(){super.ready(),this.addEventListener(`keydown`,e=>{this._onKeyDown(e)}),this.addEventListener(`keyup`,e=>{this._onKeyUp(e)})}_onKeyDown(e){switch(e.key){case`Enter`:this._onEnter(e);break;case`Escape`:this._onEscape(e)}}_onKeyUp(e){}_onEnter(e){}_onEscape(e){}},Ke=l(Ge)})))()}var R;function z(){return(z=e((()=>{P(),I(),L(),R=e=>class extends F(Ke(e)){get _activeKeys(){return[` `]}ready(){super.ready(),v(this,`down`,e=>{this._shouldSetActive(e)&&this._setActive(!0)}),v(this,`up`,()=>{this._setActive(!1)})}disconnectedCallback(){super.disconnectedCallback(),this._setActive(!1)}_shouldSetActive(e){return!this.disabled}_onKeyDown(e){super._onKeyDown(e),this._shouldSetActive(e)&&this._activeKeys.includes(e.key)&&(this._setActive(!0),document.addEventListener(`keyup`,e=>{this._activeKeys.includes(e.key)&&this._setActive(!1)},{once:!0}))}_setActive(e){this.toggleAttribute(`active`,e)}}})))()}var B;function V(){return(V=e((()=>{I(),B=e=>class extends F(e){static get properties(){return{tabindex:{type:Number,reflectToAttribute:!0,observer:`_tabindexChanged`,sync:!0},_lastTabIndex:{type:Number}}}_disabledChanged(e,t){super._disabledChanged(e,t),this.__shouldAllowFocusWhenDisabled()||(e?(this.tabindex!==void 0&&(this._lastTabIndex=this.tabindex),this.setAttribute(`tabindex`,`-1`)):t&&(this._lastTabIndex===void 0?this.tabindex=void 0:this.setAttribute(`tabindex`,this._lastTabIndex)))}_tabindexChanged(e){this.__shouldAllowFocusWhenDisabled()||this.disabled&&e!==-1&&(this._lastTabIndex=e,this.setAttribute(`tabindex`,`-1`))}focus(e){(!this.disabled||this.__shouldAllowFocusWhenDisabled())&&super.focus(e)}__shouldAllowFocusWhenDisabled(){return!1}}})))()}var qe,H;function U(){return(U=e((()=>{z(),xe(),V(),qe=[`mousedown`,`mouseup`,`click`,`dblclick`,`keypress`,`keydown`,`keyup`],H=e=>class extends R(B(Se(e))){constructor(){super(),this.__onInteractionEvent=this.__onInteractionEvent.bind(this),qe.forEach(e=>{this.addEventListener(e,this.__onInteractionEvent,!0)}),this.tabindex=0}get _activeKeys(){return[`Enter`,` `]}ready(){super.ready(),this.hasAttribute(`role`)||this.setAttribute(`role`,`button`),this.__shouldAllowFocusWhenDisabled()&&this.style.setProperty(`--_vaadin-button-disabled-pointer-events`,`auto`)}_onKeyDown(e){super._onKeyDown(e),e.altKey||e.shiftKey||e.ctrlKey||e.metaKey||this._activeKeys.includes(e.key)&&(e.preventDefault(),this.click())}__onInteractionEvent(e){this.__shouldSuppressInteractionEvent(e)&&e.stopImmediatePropagation()}__shouldSuppressInteractionEvent(e){return this.disabled}}})))()}var W;function Je(){return(Je=e((()=>{r(),te(),re(),se(),_e(),ue(),oe(),p(),U(),W=class extends H(le(ne(ie(de(n))))){static get is(){return`vaadin-button`}static get styles(){return f}static get properties(){return{disabled:{type:Boolean,value:!1,observer:`_disabledChanged`,reflectToAttribute:!0,sync:!0}}}render(){return i`
      <div class="vaadin-button-container" role="presentation">
        <span part="prefix" aria-hidden="true">
          <slot name="prefix"></slot>
        </span>
        <span part="label">
          <slot></slot>
        </span>
        <span part="suffix" aria-hidden="true">
          <slot name="suffix"></slot>
        </span>

        <slot name="tooltip"></slot>
      </div>
    `}ready(){super.ready(),this._tooltipController=new fe(this),this.addController(this._tooltipController)}__shouldAllowFocusWhenDisabled(){return window.Vaadin.featureFlags.accessibleDisabledButtons}},ee(W)})))()}var Ye;function Xe(){return(Xe=e((()=>{ce(),r(),Ye=t`
  :host {
    --_helper-below-field: initial;
    --_helper-above-field: ;
    --_no-helper: initial;
    --_has-helper: ;
    --_no-error: initial;
    --_has-error: ;
    --_gap: var(--vaadin-input-field-container-gap, var(--vaadin-gap-xs));
    --_gap-s: round(var(--_gap) / 3, 2px);
    display: inline-grid;
    grid-template:
      'label' auto var(--_helper-above-field, 'helper' auto) 'baseline' 0 'input' 1fr var(
        --_helper-below-field,
        'helper' auto
      )
      'error' auto / 100%;
    height: fit-content;
    outline: none;
    cursor: default;
    -webkit-tap-highlight-color: transparent;
  }

  :host([has-helper]) {
    --_has-helper: initial;
    --_no-helper: ;
  }

  :host([has-error-message]) {
    --_has-error: initial;
    --_no-error: ;
  }

  :host([hidden]) {
    display: none !important;
  }

  :host(:not([has-label])) [part='label'],
  :host(:not([has-helper])) [part='helper-text'],
  :host(:not([has-error-message])) [part='error-message'] {
    display: none;
  }

  /* Baseline alignment guide */
  :host::before {
    content: '\\2003' / '';
    grid-column: 1;
    grid-row: 1 / baseline;
    align-self: end;
    font-size: var(--vaadin-input-field-value-font-size, inherit);
    line-height: var(--vaadin-input-field-value-line-height, inherit);
    padding: var(
      --vaadin-input-field-padding,
      var(--vaadin-padding-block-container) var(--vaadin-padding-inline-container)
    );
    border: var(--vaadin-input-field-border-width, 1px) solid transparent;
    pointer-events: none;
    margin-bottom: calc(
      var(
          --vaadin-field-baseline-input-height,
          (1lh + var(--vaadin-padding-block-container) * 2 + var(--vaadin-input-field-border-width, 1px) * 2)
        ) *
        -1
    );
  }

  [class$='container'] {
    display: contents;
  }

  [part] {
    grid-column: 1;
  }

  [part='label'] {
    font-size: var(--vaadin-input-field-label-font-size, inherit);
    line-height: var(--vaadin-input-field-label-line-height, inherit);
    font-weight: var(--vaadin-input-field-label-font-weight, 500);
    color: var(--vaadin-input-field-label-color, var(--vaadin-text-color));
    word-break: break-word;
    position: relative;
    grid-area: label;
    margin-bottom: var(--_helper-below-field, var(--_gap)) var(--_helper-above-field, var(--_no-helper, var(--_gap)));
  }

  ::slotted(label) {
    cursor: inherit;
  }

  :host([disabled]) [part='label'],
  :host([disabled]) ::slotted(label) {
    opacity: 0.5;
  }

  :host([disabled]) [part='label'] ::slotted(label) {
    opacity: 1;
  }

  :host([required]) [part='label'] {
    padding-inline-end: 1em;
  }

  [part='required-indicator'] {
    display: inline-block;
    position: absolute;
    width: 1em;
    text-align: center;
    color: var(--vaadin-input-field-required-indicator-color, var(--vaadin-text-color-secondary));
  }

  [part='required-indicator']::after {
    content: var(--vaadin-input-field-required-indicator, '*');
  }

  :host(:not([required])) [part='required-indicator'] {
    display: none;
  }

  [part='label'],
  [part='helper-text'],
  [part='error-message'] {
    width: min-content;
    min-width: 100%;
    box-sizing: border-box;
  }

  [part='input-field'],
  [part='group-field'],
  [part='input-fields'] {
    grid-area: input;
  }

  [part='input-field'] {
    width: var(--vaadin-field-default-width, 12em);
    max-width: 100%;
    min-width: 100%;
  }

  :host([readonly]) [part='input-field'] {
    cursor: default;
  }

  :host([disabled]) [part='input-field'] {
    cursor: var(--vaadin-disabled-cursor);
  }

  [part='helper-text'] {
    font-size: var(--vaadin-input-field-helper-font-size, inherit);
    line-height: var(--vaadin-input-field-helper-line-height, inherit);
    font-weight: var(--vaadin-input-field-helper-font-weight, 400);
    color: var(--vaadin-input-field-helper-color, var(--vaadin-text-color-secondary));
    grid-area: helper;
    margin-top: var(--_helper-above-field, var(--_gap-s)) var(--_helper-below-field, var(--_gap));
    margin-bottom: var(--_helper-above-field, var(--_gap));
  }

  [part='error-message'] {
    font-size: var(--vaadin-input-field-error-font-size, inherit);
    line-height: var(--vaadin-input-field-error-line-height, inherit);
    font-weight: var(--vaadin-input-field-error-font-weight, 400);
    color: var(--vaadin-input-field-error-color, var(--vaadin-text-color));
    display: flex;
    gap: var(--vaadin-gap-xs);
    grid-area: error;
    margin-top: var(--_has-helper, var(--_helper-below-field, var(--_gap-s)) var(--_helper-above-field, var(--_gap)))
      var(--_no-helper, var(--_gap));
  }

  [part='error-message']::before {
    content: '';
    display: inline-block;
    flex: none;
    width: var(--vaadin-icon-size, 1lh);
    height: var(--vaadin-icon-size, 1lh);
    mask: var(--_vaadin-icon-warn) 50% / var(--vaadin-icon-visual-size, 100%) no-repeat;
    background: currentColor;
  }

  :host([theme~='helper-above-field']) {
    --_helper-above-field: initial;
    --_helper-below-field: ;
  }

  @media (forced-colors: active) {
    [part='error-message']::before {
      background: CanvasText;
    }
  }
`})))()}var Ze,Qe;function $e(){return($e=e((()=>{u(),xe(),be(),V(),Ze=e=>class extends Se(B(e)){static get properties(){return{autofocus:{type:Boolean},focusElement:{type:Object,readOnly:!0,observer:`_focusElementChanged`,sync:!0},_lastTabIndex:{value:0}}}constructor(){super(),this._boundOnBlur=this._onBlur.bind(this),this._boundOnFocus=this._onFocus.bind(this)}ready(){super.ready(),this.autofocus&&!this.disabled&&requestAnimationFrame(()=>{this.focus()})}focus(e){if(this.focusElement&&!this.disabled){if(this.focusElement.focus({preventScroll:!!e?.preventScroll}),!ye(this.focusElement))return;e?.focusVisible!==!1&&this.setAttribute(`focus-ring`,``)}}blur(){this.focusElement&&this.focusElement.blur()}click(){this.focusElement&&!this.disabled&&this.focusElement.click()}_focusElementChanged(e,t){e?(e.disabled=this.disabled,this._addFocusListeners(e),this.__forwardTabIndex(this.tabindex)):t&&this._removeFocusListeners(t)}_addFocusListeners(e){e.addEventListener(`blur`,this._boundOnBlur),e.addEventListener(`focus`,this._boundOnFocus)}_removeFocusListeners(e){e.removeEventListener(`blur`,this._boundOnBlur),e.removeEventListener(`focus`,this._boundOnFocus)}_onFocus(e){e.stopPropagation(),this.dispatchEvent(new Event(`focus`))}_onBlur(e){e.stopPropagation(),this.dispatchEvent(new Event(`blur`))}_shouldSetFocus(e){return e.target===this.focusElement}_shouldRemoveFocus(e){return e.target===this.focusElement}_disabledChanged(e,t){super._disabledChanged(e,t),this.focusElement&&(this.focusElement.disabled=e),e&&this.blur()}_tabindexChanged(e){this.__forwardTabIndex(e)}__forwardTabIndex(e){e!==void 0&&this.focusElement&&(this.focusElement.tabIndex=e,e!==-1&&(this.tabindex=void 0)),this.disabled&&e&&(e!==-1&&(this._lastTabIndex=e),this.tabindex=void 0),e===void 0&&this.hasAttribute(`tabindex`)&&this.removeAttribute(`tabindex`)}},Qe=l(Ze)})))()}var et,tt;function nt(){return(nt=e((()=>{u(),et=e=>class extends e{static get properties(){return{stateTarget:{type:Object,observer:`_stateTargetChanged`}}}static get delegateAttrs(){return[]}static get delegateProps(){return[]}ready(){super.ready(),this._createDelegateAttrsObserver(),this._createDelegatePropsObserver()}_stateTargetChanged(e){e&&(this._ensureAttrsDelegated(),this._ensurePropsDelegated())}_createDelegateAttrsObserver(){this._createMethodObserver(`_delegateAttrsChanged(${this.constructor.delegateAttrs.join(`, `)})`)}_createDelegatePropsObserver(){this._createMethodObserver(`_delegatePropsChanged(${this.constructor.delegateProps.join(`, `)})`)}_ensureAttrsDelegated(){this.constructor.delegateAttrs.forEach(e=>{this._delegateAttribute(e,this[e])})}_ensurePropsDelegated(){this.constructor.delegateProps.forEach(e=>{this._delegateProperty(e,this[e])})}_delegateAttrsChanged(...e){this.constructor.delegateAttrs.forEach((t,n)=>{this._delegateAttribute(t,e[n])})}_delegatePropsChanged(...e){this.constructor.delegateProps.forEach((t,n)=>{this._delegateProperty(t,e[n])})}_delegateAttribute(e,t){this.stateTarget&&(e===`invalid`&&this._delegateAttribute(`aria-invalid`,t?`true`:!1),typeof t==`boolean`?this.stateTarget.toggleAttribute(e,t):d(this.stateTarget,e,t))}_delegateProperty(e,t){this.stateTarget&&(this.stateTarget[e]=t)}},tt=l(et)})))()}var rt,it;function at(){return(at=e((()=>{u(),rt=e=>class extends e{static get properties(){return{inputElement:{type:Object,readOnly:!0,observer:`_inputElementChanged`,sync:!0},type:{type:String,readOnly:!0},value:{type:String,value:``,observer:`_valueChanged`,notify:!0,sync:!0}}}constructor(){super(),this._boundOnInput=this._onInput.bind(this),this._boundOnChange=this._onChange.bind(this)}get _hasValue(){return this.value!=null&&this.value!==``}get _inputElementValueProperty(){return`value`}get _inputElementValue(){return this.inputElement?this.inputElement[this._inputElementValueProperty]:void 0}set _inputElementValue(e){this.inputElement&&(this.inputElement[this._inputElementValueProperty]=e)}clear(){this.value=``,this._inputElementValue=``}_addInputListeners(e){e.addEventListener(`input`,this._boundOnInput),e.addEventListener(`change`,this._boundOnChange)}_removeInputListeners(e){e.removeEventListener(`input`,this._boundOnInput),e.removeEventListener(`change`,this._boundOnChange)}_forwardInputValue(e){this.inputElement&&(this._inputElementValue=e??``)}_inputElementChanged(e,t){e?this._addInputListeners(e):t&&this._removeInputListeners(t)}_onInput(e){let t=e.composedPath()[0];this.__userInput=e.isTrusted,this.value=t.value,this.__userInput=!1}_onChange(e){}_toggleHasValue(e){this.toggleAttribute(`has-value`,e)}_valueChanged(e,t){this._toggleHasValue(this._hasValue),e===``&&t===void 0||this.__userInput||this._forwardInputValue(e)}},it=l(rt)})))()}var ot;function st(){return(st=e((()=>{ot=class{#e;#t=!1;#n;#r;#i;#a;#o;#s=[];#c=[];constructor(e){this.host=e}setTarget(e){this.#e=e,this.#l(),this.#u(),this.#d(),this.#f()}setRequired(e){this.#t=e,this.#f()}setLabel(e){this.#n=e,this.#l()}setLabelledBy(e){this.#r=e,this.#u()}setDescribedBy(e){this.#i=e,this.#d()}setErrorId(e){this.#a=e,this.#d()}setHelperId(e){this.#o=e,this.#d()}#l(){this.#e&&d(this.#e,`aria-label`,this.#n)}#u(){this.#e&&(he(this.#e,`aria-labelledby`,this.#s),this.#s=[this.#r],me(this.#e,`aria-labelledby`,this.#s))}#d(){this.#e&&(he(this.#e,`aria-describedby`,this.#c),this.#c=[this.#i,this.#o,this.#a],me(this.#e,`aria-describedby`,this.#c))}#f(){this.#e&&([`input`,`textarea`].includes(this.#e.localName)||d(this.#e,`aria-required`,this.#t))}}})))()}function ct(e,t={}){let n=t.mode||`polite`,r=t.timeout??150;n===`alert`?(G.removeAttribute(`aria-live`),G.removeAttribute(`role`),K=o.debounce(K,s,()=>{G.setAttribute(`role`,`alert`)})):(K&&K.cancel(),G.removeAttribute(`role`),G.setAttribute(`aria-live`,n)),G.textContent=``,setTimeout(()=>{G.textContent=e},r)}var G,K;function q(){return(q=e((()=>{ae(),c(),G=document.createElement(`div`),G.style.position=`fixed`,G.style.clip=`rect(0px, 0px, 0px, 0px)`,G.setAttribute(`aria-live`,`polite`),document.body.appendChild(G)})))()}var J;function Y(){return(Y=e((()=>{ge(),J=class extends pe{#e;constructor(e,t,n,r={}){super(e,t,n,{...r,useUniqueId:!0})}initCustomNode(e){this.#t(e),this._notifyChange(e)}teardownNode(e){let t=this.getSlotChild();t&&t!==this.defaultNode?this._notifyChange(t):(this.restoreDefaultNode(),this.updateDefaultNode(this.node))}attachDefaultNode(){let e=super.attachDefaultNode();return e&&this.#t(e),e}restoreDefaultNode(){}updateDefaultNode(e){this._notifyChange(e)}observeNode(e){this.#e&&this.#e.disconnect(),this.#e=new MutationObserver(e=>{e.forEach(e=>{let t=e.target,n=t===this.node;e.type===`attributes`?n&&this.#t(t):(n||t.parentElement===this.node)&&this._notifyChange(this.node)})}),this.#e.observe(e,{attributes:!0,attributeFilter:[`id`],childList:!0,subtree:!0,characterData:!0})}_notifyChange(e){this.dispatchEvent(new CustomEvent(`slot-content-changed`,{detail:{hasContent:ve(e),node:e}}))}#t(e){let t=!this.nodes||e===this.nodes[0];e.nodeType!==Node.ELEMENT_NODE||this.multiple&&!t||e.id||(e.id=this.defaultId)}}})))()}var lt;function ut(){return(ut=e((()=>{q(),Y(),lt=class extends J{constructor(e){super(e,`error-message`,`div`)}setErrorMessage(e){this.errorMessage=e,this.updateDefaultNode(this.node)}setInvalid(e){this.invalid=e,this.updateDefaultNode(this.node)}initAddedNode(e){e!==this.defaultNode&&this.initCustomNode(e)}initNode(e){this.updateDefaultNode(e)}initCustomNode(e){e.textContent&&!this.errorMessage&&(this.errorMessage=e.textContent.trim()),super.initCustomNode(e)}restoreDefaultNode(){this.attachDefaultNode()}updateDefaultNode(e){let{errorMessage:t,invalid:n}=this,r=!!(n&&t&&t.trim()!==``);e&&(e.textContent=r?t:``,e.hidden=!r,r&&ct(t,{mode:`assertive`})),super.updateDefaultNode(e)}}})))()}var dt;function ft(){return(ft=e((()=>{Y(),dt=class extends J{constructor(e){super(e,`helper`,null)}setHelperText(e){this.helperText=e,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{helperText:e}=this;if(e&&e.trim()!==``){this.tagName=`div`;let e=this.attachDefaultNode();this.observeNode(e)}}updateDefaultNode(e){e&&(e.textContent=this.helperText),super.updateDefaultNode(e)}initCustomNode(e){super.initCustomNode(e),this.observeNode(e)}}})))()}var X;function Z(){return(Z=e((()=>{Y(),X=class extends J{constructor(e){super(e,`label`,`label`)}setLabel(e){this.label=e,this.getSlotChild()||this.restoreDefaultNode(),this.node===this.defaultNode&&this.updateDefaultNode(this.node)}restoreDefaultNode(){let{label:e}=this;if(e&&e.trim()!==``){let e=this.attachDefaultNode();this.observeNode(e)}}updateDefaultNode(e){e&&(e.textContent=this.label),super.updateDefaultNode(e)}initCustomNode(e){super.initCustomNode(e),this.observeNode(e)}}})))()}var Q;function pt(){return(pt=e((()=>{Z(),Q=e=>class extends e{static get properties(){return{label:{type:String,observer:`_labelChanged`}}}constructor(){super(),this._labelController=new X(this),this._labelController.addEventListener(`slot-content-changed`,e=>{this.toggleAttribute(`has-label`,e.detail.hasContent)})}get _labelId(){return this._labelNode?.id}get _labelNode(){return this._labelController.node}ready(){super.ready(),this.addController(this._labelController)}_labelChanged(e){this._labelController.setLabel(e)}}})))()}var mt,ht;function $(){return($=e((()=>{u(),mt=e=>class extends e{static get properties(){return{invalid:{type:Boolean,reflectToAttribute:!0,notify:!0,value:!1,sync:!0},manualValidation:{type:Boolean,value:!1},required:{type:Boolean,reflectToAttribute:!0,sync:!0}}}validate(){let e=this.checkValidity();return this._setInvalid(!e),this.dispatchEvent(new CustomEvent(`validated`,{detail:{valid:e}})),e}checkValidity(){return!this.required||!!this.value}_setInvalid(e){this._shouldSetInvalid(e)&&(this.invalid=e)}_shouldSetInvalid(e){return!0}_requestValidation(){this.manualValidation||this.validate()}},ht=l(mt)})))()}var gt;function _t(){return(_t=e((()=>{st(),ut(),ft(),pt(),$(),gt=e=>class extends ht(Q(e)){static get properties(){return{ariaTarget:{type:Object},errorMessage:{type:String},helperText:{type:String},accessibleName:{type:String},accessibleNameRef:{type:String},accessibleDescriptionRef:{type:String}}}constructor(){super(),this._labelController.addEventListener(`slot-content-changed`,e=>{this.#e(e)}),this._helperController=new dt(this),this._helperController.addEventListener(`slot-content-changed`,e=>{this.#t(e)}),this._errorController=new lt(this),this._errorController.addEventListener(`slot-content-changed`,e=>{this.#n(e)}),this._fieldAriaController=new ot(this)}get _errorNode(){return this._errorController.node}get _helperNode(){return this._helperController.node}ready(){super.ready(),this.addController(this._fieldAriaController),this.addController(this._helperController),this.addController(this._errorController)}updated(e){super.updated(e),e.has(`invalid`)&&this._errorController.setInvalid(this.invalid),e.has(`errorMessage`)&&this._errorController.setErrorMessage(this.errorMessage),e.has(`helperText`)&&this._helperController.setHelperText(this.helperText),e.has(`ariaTarget`)&&this._fieldAriaController.setTarget(this.ariaTarget),e.has(`required`)&&this._fieldAriaController.setRequired(this.required),e.has(`accessibleName`)&&this.__updateFieldAriaControllerLabel(),(e.has(`accessibleName`)||e.has(`accessibleNameRef`))&&this.__updateFieldAriaControllerLabelledBy(),e.has(`accessibleDescriptionRef`)&&this.__updateFieldAriaControllerDescribedBy()}__updateFieldAriaControllerLabel(){this._fieldAriaController.setLabel(this.accessibleName)}__updateFieldAriaControllerLabelledBy(){let e=null;this.accessibleNameRef?e=this.accessibleNameRef:this.hasAttribute(`has-label`)&&!this.accessibleName&&(e=this._labelNode?.id),this._fieldAriaController.setLabelledBy(e)}__updateFieldAriaControllerDescribedBy(){this._fieldAriaController.setDescribedBy(this.accessibleDescriptionRef)}#e(e){this.__updateFieldAriaControllerLabelledBy()}#t(e){let{hasContent:t}=e.detail;this.toggleAttribute(`has-helper`,t),t?this._fieldAriaController.setHelperId(this._helperNode?.id):this._fieldAriaController.setHelperId(null)}#n(e){this.toggleAttribute(`has-error-message`,e.detail.hasContent),setTimeout(()=>{this.invalid?this._fieldAriaController.setErrorId(this._errorNode?.id):this._fieldAriaController.setErrorId(null)})}}})))()}var vt;function yt(){return(yt=e((()=>{ge(),vt=class extends pe{constructor(e,t,n={}){let{uniqueIdPrefix:r}=n;super(e,`input`,`input`,{initializer:(e,n)=>{n.value&&(e.value=n.value),n.type&&e.setAttribute(`type`,n.type),e.id=this.defaultId,typeof t==`function`&&t(e)},useUniqueId:!0,uniqueIdPrefix:r})}}})))()}var bt;function xt(){return(xt=e((()=>{bt=class{constructor(e,t){this.input=e,t.addEventListener(`slot-content-changed`,e=>{this.#e(e.detail.node)}),this.#e(t.node)}#e(e){e&&(e.addEventListener(`click`,this.#t),this.input&&e.setAttribute(`for`,this.input.id))}#t=()=>{let e=t=>{t.stopImmediatePropagation(),this.input.removeEventListener(`click`,e)};this.input.addEventListener(`click`,e)}}})))()}export{V as A,P as B,Ye as C,H as D,Je as E,F,f as G,y as H,I,p as K,v as L,z as M,Ke as N,U as O,L as P,De as R,$e as S,W as T,Ae as U,x as V,Pe as W,it as _,gt as a,nt as b,$ as c,X as d,Z as f,q as g,ct as h,yt as i,R as j,B as k,Q as l,Y as m,xt as n,_t as o,J as p,vt as r,ht as s,bt as t,pt as u,at as v,Xe as w,Qe as x,tt as y,M as z};