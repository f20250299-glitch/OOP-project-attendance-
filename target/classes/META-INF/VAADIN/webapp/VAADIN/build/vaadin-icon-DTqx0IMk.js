import{n as e}from"./rolldown-runtime-CNOWq4Kh.js";import{E as t,S as n,b as r,d as i,f as a,g as o,l as s,m as ee,p as c,u as l,v as u,x as te,y as ne}from"./generated-DRPBS0FL.js";import{M as re,N as ie,a as ae,b as oe,f as se,o as ce,p as le,y as ue}from"./style-props-QmluT10N.js";import{n as de,t as fe}from"./lumo-injection-mixin-BPly4TDa.js";import{n as pe,t as me}from"./resize-mixin-B5rGl3Qq.js";import{$ as he,B as ge,N as _e,R as ve,V as ye,et as be,nt as d}from"./vaadin-tooltip-C0KjKOlV.js";var f,p,m,h,g,_,v,y,b,x,S,C,w,T;function E(){return(E=e((()=>{r(),{I:f}=te,p=e=>e,m={HTML:1,SVG:2,MATHML:3},h=(e,t)=>t===void 0?e?._$litType$!==void 0:e?._$litType$===t,g=e=>e?._$litType$?.h!=null,_=e=>e.strings===void 0,v=()=>document.createComment(``),y=(e,t,n)=>{let r=e._$AA.parentNode,i=t===void 0?e._$AB:t._$AA;if(n===void 0){let t=r.insertBefore(v(),i),a=r.insertBefore(v(),i);n=new f(t,a,e,e.options)}else{let t=n._$AB.nextSibling,a=n._$AM,o=a!==e;if(o){let t;n._$AQ?.(e),n._$AM=e,n._$AP!==void 0&&(t=e._$AU)!==a._$AU&&n._$AP(t)}if(t!==i||o){let e=n._$AA;for(;e!==t;){let t=p(e).nextSibling;p(r).insertBefore(e,i),e=t}}}return n},b=(e,t,n=e)=>(e._$AI(t,n),e),x={},S=(e,t=x)=>e._$AH=t,C=e=>e._$AH,w=e=>{e._$AR(),e._$AA.remove()},T=e=>{e._$AR()}})))()}function D(){return(D=e((()=>{E()})))()}var O;function k(){return(k=e((()=>{r(),i(),O=class extends l{constructor(e){if(super(e),this.it=o,e.type!==a.CHILD)throw Error(this.constructor.directiveName+`() can only be used in child bindings`)}render(e){if(e===o||e==null)return this._t=void 0,this.it=e;if(e===u)return e;if(typeof e!=`string`)throw Error(this.constructor.directiveName+`() called with a non-string value`);if(e===this.it)return this._t;this.it=e;let t=[e];return t.raw=t,this._t={_$litType$:this.constructor.resultType,strings:t,values:[]}}},O.directiveName=`unsafeHTML`,O.resultType=1,s(O)})))()}var A,j;function M(){return(M=e((()=>{i(),k(),A=class extends O{},A.directiveName=`unsafeSVG`,A.resultType=2,j=s(A)})))()}function N(){return(N=e((()=>{M()})))()}function P(e){let t=o;if(e){let r=e.cloneNode(!0);r.removeAttribute(`id`),t=n`${j(r.outerHTML)}`}return t}function xe(e){return h(e,m.SVG)||e===o}function Se(e){let t=e==null||e===``?o:e;return xe(t)||(console.error(`[vaadin-icon] Invalid svg passed, please use Lit svg literal.`),t=o),t}function F(){return(F=e((()=>{c(),D(),N()})))()}function I(e,t){return(e||``).replace(`${t}:`,``)}function L(e){if(e)return e.split(`:`)[0]||`vaadin`}function Ce(e,t,n){let r=(e.children.length===1&&e.firstElementChild.localName===`use`?e.firstElementChild:null)?.getAttribute(`href`);return r?.startsWith(`#`)?t[I(r.slice(1),n)]:null}function R(e,t){let n=[...e.querySelectorAll(`[id]`)],r=n.reduce((e,n)=>{let r=I(n.id,t);return e[r]=n,e},{}),i={...r};n.forEach(e=>{let n=Ce(e,i,t);n&&(r[I(e.id,t)]=n)}),e._icons=r}var z,B,V;function H(){return(H=e((()=>{F(),z={},B=new Set,V=e=>class extends e{static get observedAttributes(){return[`name`,`size`]}static get attachedIcons(){return B}static getIconset(e){return z[e]}static getIconSvg(e,t){let n=t||L(e),r=this.getIconset(n);if(!e||!r)return{svg:P(null)};let i=I(e,n),a=r._icons[i];return{preserveAspectRatio:a?a.getAttribute(`preserveAspectRatio`):null,svg:P(a),size:r.size,viewBox:a?a.getAttribute(`viewBox`):null}}static register(e,t,n){if(!z[e]){let r=document.createElement(`vaadin-iconset`);r.appendChild(n.content.cloneNode(!0)),z[e]=r,R(r,e),r.size=t,r.name=e}}get name(){return this.__name}set name(e){let t=this.__name;this.__name=e,this.__nameChanged(e,t)}get size(){return this.__size??24}set size(e){this.__size=e}connectedCallback(){[`name`,`size`].forEach(e=>{if(this.hasOwnProperty(e)){let t=this[e];delete this[e],this[e]=t}}),this.style.display=`none`}attributeChangedCallback(e,t,n){e===`name`?this.name=n:e===`size`&&(this.size=n==null?null:Number(n))}__updateIcons(e){B.forEach(t=>{e===L(t.icon)&&t._applyIcon()})}__nameChanged(e,t){t&&delete z[t],e&&(z[e]=this,R(this,e),this.__updateIcons(e))}}})))()}var U;function W(){return(W=e((()=>{ie(),H(),U=class extends V(HTMLElement){static get is(){return`vaadin-iconset`}},re(U)})))()}var G;function K(){return(K=e((()=>{c(),G=t`
  :host {
    display: inline-flex;
    justify-content: center !important;
    align-items: center !important;
    font-size: inherit !important;
    box-sizing: border-box;
    width: var(--vaadin-icon-size, 1lh);
    height: var(--vaadin-icon-size, 1lh);
    flex: none;
    color: var(--vaadin-icon-color, currentColor);
    fill: currentColor;
    container-type: size;
  }

  :host::after,
  :host::before {
    line-height: 1;
    font-size: var(--vaadin-icon-visual-size, 100cqh);
    -webkit-font-smoothing: antialiased;
    text-rendering: optimizeLegibility;
    -moz-osx-font-smoothing: grayscale;
  }

  :host([hidden]) {
    display: none !important;
  }

  svg {
    display: block;
    width: var(--vaadin-icon-visual-size, 100%);
    height: var(--vaadin-icon-visual-size, 100%);
    /* prevent overflowing icon from clipping, see https://github.com/vaadin/flow-components/issues/5872 */
    overflow: visible;

    @container style(--vaadin-icon-stroke-width) {
      stroke-width: var(--vaadin-icon-stroke-width);
    }
  }

  :host(:is([icon-class], [font-icon-content])) svg {
    display: none;
  }

  :host([font-icon-content])::before {
    content: attr(font-icon-content);
  }

  .baseline {
    order: -1;
  }

  .baseline::before {
    content: '\\2003' / '';
    display: inline-block;
    width: 0;
  }

  :host(:is([icon-class], [font-family])) .baseline {
    font-family: var(--vaadin-icon-baseline-font-family, inherit);
  }
`})))()}var q;function J(){return(J=e((()=>{r(),i(),q=s(class extends l{constructor(e){if(super(e),e.type!==a.CHILD)throw Error(`templateContent can only be used in child bindings`)}render(e){return this.vt===e?u:(this.vt=e,document.importNode(e.content,!0))}})})))()}function Y(){return(Y=e((()=>{J()})))()}function we(e){return e.namespaceURI!==Ae||!je.has(e.localName)?!1:!e.localName.startsWith(`animate`)||Me.has(e.getAttribute(`attributeName`))}function Te({name:e,value:t}){return e.startsWith(`on`)||e.includes(`:`)&&e!==`xlink:href`?!1:e===`href`||e===`xlink:href`?t.startsWith(`#`):!t.includes(`\\`)&&!Ne.test(t)}function Ee(e){e.querySelectorAll(`*`).forEach(e=>{we(e)?[...e.attributes].forEach(t=>{Te(t)||e.removeAttribute(t.name)}):e.remove()})}function De(){let e=document.createElement(`style`);e.textContent=`
    .vaadin-icon-test-element {
      container-type: size;
      height: 2px;
      visibility: hidden;
      position: fixed;
    }

    .vaadin-icon-test-element::before {
      content: '';
      display: block;
      height: 100cqh;
    `;let t=document.createElement(`div`);t.classList.add(`vaadin-icon-test-element`);let n=document.createElement(`div`);n.attachShadow({mode:`open`}),n.shadowRoot.innerHTML=`<slot></slot>`,n.append(t.cloneNode()),document.body.append(e,t,n);let r=[...document.querySelectorAll(`.vaadin-icon-test-element`)].find(e=>getComputedStyle(e,`::before`).height!==`2px`);return e.remove(),t.remove(),n.remove(),!r}function Oe(){return CSS.supports(`container-type: inline-size`)?ve?!De():!1:!0}function ke(e){let t=document.createElement(`template`);t.innerHTML=e;let r=t.content.querySelector(`svg`);return r?(Ee(r),t.content.replaceChildren(...r.childNodes),{svg:n`${q(t)}`,svgElement:r}):null}var Ae,je,Me,Ne;function X(){return(X=e((()=>{c(),Y(),_e(),Ae=`http://www.w3.org/2000/svg`,je=new Set(`svg.g.defs.symbol.use.switch.title.desc.path.rect.circle.ellipse.line.polyline.polygon.text.tspan.textPath.linearGradient.radialGradient.stop.clipPath.mask.pattern.marker.filter.feBlend.feColorMatrix.feComponentTransfer.feComposite.feConvolveMatrix.feDiffuseLighting.feDisplacementMap.feDistantLight.feDropShadow.feFlood.feFuncA.feFuncB.feFuncG.feFuncR.feGaussianBlur.feMerge.feMergeNode.feMorphology.feOffset.fePointLight.feSpecularLighting.feSpotLight.feTile.feTurbulence.animate.animateTransform`.split(`.`)),Me=new Set([`d`,`fill`,`opacity`,`r`,`stroke`,`stroke-dasharray`,`stroke-dashoffset`,`transform`]),Ne=/(?:url|src)\s*\((?!\s*['"]?#)|image-set|cross-fade|\bimage\s*\(|element\s*\(/iu})))()}var Pe,Fe;function Ie(){return(Ie=e((()=>{c(),pe(),X(),Pe=Oe(),Fe=e=>Pe?class extends me(e){static get styles(){return t`
            :host::after,
            :host::before {
              font-size: var(--vaadin-icon-visual-size, var(--_vaadin-font-icon-size));
            }
          `}updated(e){super.updated(e),(e.has(`char`)||e.has(`iconClass`)||e.has(`ligature`))&&this.__updateFontIconSize()}_onResize(){this.__updateFontIconSize()}__updateFontIconSize(){if(this.char||this.iconClass||this.ligature){let{paddingTop:e,paddingBottom:t,height:n}=getComputedStyle(this),r=parseFloat(n)-parseFloat(e)-parseFloat(t);this.style.setProperty(`--_vaadin-font-icon-size`,`${r}px`)}}}:e})))()}var Z,Q,Le;function Re(){return(Re=e((()=>{ye(),Ie(),X(),Z=new Map,Q=customElements.get(`vaadin-iconset`),Le=e=>class extends Fe(e){static get properties(){return{icon:{type:String,reflectToAttribute:!0,observer:`__iconChanged`,sync:!0},svg:{type:Object,sync:!0},src:{type:String,sync:!0},symbol:{type:String,sync:!0},iconClass:{type:String,reflectToAttribute:!0,sync:!0},char:{type:String,sync:!0},ligature:{type:String,sync:!0},fontFamily:{type:String,observer:`__fontFamilyChanged`,sync:!0},size:{type:Number,value:24,sync:!0},__preserveAspectRatio:String,__useRef:String,__viewBox:String,__fill:String,__stroke:String,__strokeWidth:String,__strokeLinecap:String,__strokeLinejoin:String}}static get observers(){return[`__fontChanged(iconClass, char, ligature)`,`__srcChanged(src, symbol)`]}static get observedAttributes(){return[...super.observedAttributes,`class`]}constructor(){super(),this.__fetch=fetch.bind(window)}get __iconClasses(){return this.iconClass?this.iconClass.split(` `):[]}ready(){super.ready(),this._tooltipController=new ge(this),this.addController(this._tooltipController)}connectedCallback(){super.connectedCallback(),Q.attachedIcons.add(this)}disconnectedCallback(){super.disconnectedCallback(),Q.attachedIcons.delete(this)}_applyIcon(){let{preserveAspectRatio:e,svg:t,size:n,viewBox:r}=Q.getIconSvg(this.icon);r&&(this.__viewBox=r),e&&(this.__preserveAspectRatio=e),n&&n!==this.size&&(this.size=n),this.svg=t}__iconChanged(e){e?this._applyIcon():this.svg=null}async __srcChanged(e,t){if(this.__useRef=void 0,!e)this.svg=null;else if(this.icon=``,!/^\s*data:/iu.test(e)&&(t||e.includes(`#`))){let[n,r]=e.split(`#`);this.__useRef=`${n}#${t||r}`}else try{Z.has(e)||Z.set(e,this.__fetch(e,{mode:`cors`}).then(e=>{if(!e.ok)throw Error(`Error loading icon`);return e.text()}).then(t=>{let n=ke(t);if(!n)throw Error(`SVG element not found on path: ${e}`);return n}));let{svg:n,svgElement:r}=await Z.get(e);if(e!==this.src||t!==this.symbol)return;this.svg=n,t&&(this.__useRef=`#${t}`),this.__viewBox=r.getAttribute(`viewBox`),this.__fill=r.getAttribute(`fill`),this.__stroke=r.getAttribute(`stroke`),this.__strokeWidth=r.getAttribute(`stroke-width`),this.__strokeLinecap=r.getAttribute(`stroke-linecap`),this.__strokeLinejoin=r.getAttribute(`stroke-linejoin`)}catch(e){console.error(e),this.svg=null}}__fontChanged(e,t,n){this.classList.remove(...this.__addedIconClasses||[]),e&&(this.__addedIconClasses=[...this.__iconClasses],this.classList.add(...this.__addedIconClasses));let r=n;t&&(r=t.length>1?String.fromCodePoint(parseInt(t,16)):t),he(this,`font-icon-content`,r),(e||t||n)&&!this.icon&&(this.icon=``)}attributeChangedCallback(e,t,n){super.attributeChangedCallback(e,t,n),e===`class`&&this.__iconClasses.some(e=>!this.classList.contains(e))&&this.classList.add(...this.__iconClasses)}__fontFamilyChanged(e){this.style.fontFamily=`'${e}'`}}})))()}var ze;function $(){return($=e((()=>{W(),c(),be(),ie(),oe(),le(),de(),ce(),K(),Re(),F(),ze=class extends Le(ue(ae(se(fe(ee))))){static get is(){return`vaadin-icon`}static get styles(){return[G,super.styles].filter(Boolean)}static get lumoInjector(){return{...super.lumoInjector,includeBaseStyles:!0}}render(){return ne`
      <span class="baseline"></span>
      <svg
        version="1.1"
        xmlns="http://www.w3.org/2000/svg"
        xmlns:xlink="http://www.w3.org/1999/xlink"
        viewBox="${this.__viewBox||`0 0 ${this.size} ${this.size}`}"
        preserveAspectRatio="${this.__preserveAspectRatio||`xMidYMid meet`}"
        fill="${d(this.__fill)}"
        stroke="${d(this.__stroke)}"
        stroke-width="${d(this.__strokeWidth)}"
        stroke-linecap="${d(this.__strokeLinecap)}"
        stroke-linejoin="${d(this.__strokeLinejoin)}"
        aria-hidden="true"
      >
        <g id="svg-group">${Se(this.svg)}</g>
        <g id="use-group" visibility="${this.__useRef?`visible`:`hidden`}">
          <use href="${d(this.__useRef)}" />
        </g>
      </svg>

      <slot name="tooltip"></slot>
    `}},re(ze)})))()}export{D as a,w as c,h as d,S as f,y as h,F as i,E as l,b as m,U as n,C as o,_ as p,W as r,g as s,$ as t,T as u};