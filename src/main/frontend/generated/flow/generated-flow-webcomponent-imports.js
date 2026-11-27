import { injectGlobalWebcomponentCss } from 'Frontend/generated/jar-resources/theme-util.js';

import '@vaadin/text-field/src/vaadin-text-field.js';
import '@vaadin/tooltip/src/vaadin-tooltip.js';
import '@vaadin/password-field/src/vaadin-password-field.js';
import '@vaadin/radio-group/src/vaadin-radio-group.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import 'Frontend/generated/jar-resources/flow-component-directive.js';
import 'Frontend/generated/jar-resources/lit-renderer.ts';
import '@vaadin/radio-group/src/vaadin-radio-button.js';
import '@vaadin/icons/vaadin-iconset.js';
import '@vaadin/icon/src/vaadin-icon.js';
import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import '@vaadin/button/src/vaadin-button.js';
import 'Frontend/generated/jar-resources/disableOnClickFunctions.js';
import '@vaadin/horizontal-layout/src/vaadin-horizontal-layout.js';
import '@vaadin/app-layout/src/vaadin-app-layout.js';
import '@vaadin/side-nav/src/vaadin-side-nav.js';
import '@vaadin/side-nav/src/vaadin-side-nav-item.js';
import '@vaadin/app-layout/src/vaadin-drawer-toggle.js';
import '@vaadin/dialog/src/vaadin-dialog.js';
import '@vaadin/notification/src/vaadin-notification.js';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import 'Frontend/generated/jar-resources/ReactRouterOutletElement.tsx';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === '7855a79b6a220a2f9634f89a6bec8f5c9948d3e70395aab83dbcf585fedf4cb7') {
    pending.push(import('./chunks/chunk-49c02be895397157cbffe6af4e8655f8404138f8028e3782b557ffbc6caadbee.js'));
  }
  if (key === 'fd2e3e0b567c00fdd688da59de1e848d3038575283bd943f8f21eb7dc381d28e') {
    pending.push(import('./chunks/chunk-579b85e3abc678854950a1a5bbe723bbf9eaa689f19008732d679c085968af54.js'));
  }
  if (key === '731e099659040771823899626a8e785420d4383b05189abcea21750593df1c2c') {
    pending.push(import('./chunks/chunk-459701487c25dda097c0aab1544dc40535a3ff785cbe9f10ee1cc297ccd36093.js'));
  }
  if (key === '239179fd5fde725c063224831d0ef6b915f16de2900f4440264f745628844fe4') {
    pending.push(import('./chunks/chunk-712b48411bb3ee0073039137e57720aa92b596bde1d07a6dd57591e8b64fada8.js'));
  }
  if (key === '05b823da38562c55b083d2f78ffae4e0352b1d3e2380d5f69bfbe17fcdebe4c7') {
    pending.push(import('./chunks/chunk-cb35cbe4b25fa462f133534b868b363c345a873c6047858b5e93b14bd8ce0440.js'));
  }
  if (key === '053ab47332ac3a34a55edbbb9a3642d78849d67195fc61232db81055cd209d18') {
    pending.push(import('./chunks/chunk-23a3d404915ab3e6a26aca7ac5cad1b4d9a3c582ef98eafee3acd181af971ab7.js'));
  }
  if (key === 'aaabb0a50ef457fb04309ee2188b1c1740a275165cd91103559cd353e48abac8') {
    pending.push(import('./chunks/chunk-579b85e3abc678854950a1a5bbe723bbf9eaa689f19008732d679c085968af54.js'));
  }
  if (key === '63785b3200c00dfc1879dce330810cd5971dfad98c092d3b2f759f455189a21e') {
    pending.push(import('./chunks/chunk-23a3d404915ab3e6a26aca7ac5cad1b4d9a3c582ef98eafee3acd181af971ab7.js'));
  }
  if (key === 'a8ab7c43ba0bc534e0fc4a8e5e4feb1199a9153c9f2922fb75a47bd27b2fc4b5') {
    pending.push(import('./chunks/chunk-2120676b61cc01e10241ac74e98c9b315b4744a726467dd41cddd73d66a35c24.js'));
  }
  if (key === 'd66d74237344dc04dd830a835a1026dfe80a3849aa999430ab2cf7647911f663') {
    pending.push(import('./chunks/chunk-cb35cbe4b25fa462f133534b868b363c345a873c6047858b5e93b14bd8ce0440.js'));
  }
  if (key === '8507b3b47cc6e8e5021f176b54fa93ec5fd6ce49965aebc5911739addd65c40b') {
    pending.push(import('./chunks/chunk-712b48411bb3ee0073039137e57720aa92b596bde1d07a6dd57591e8b64fada8.js'));
  }
  if (key === 'de51d2c2ede009d038388b4bcaacd5b46b23a6558a2b67be69f860b12cff16a4') {
    pending.push(import('./chunks/chunk-0007dabfa8085dc7f9b0428b36130b89c67afeb84261d16033a327cc65e84db3.js'));
  }
  if (key === 'b1ded160e2bd0a4b45a137c4e01a7cb68c6006bb56b44fdc0008fac18a466948') {
    pending.push(import('./chunks/chunk-2120676b61cc01e10241ac74e98c9b315b4744a726467dd41cddd73d66a35c24.js'));
  }
  if (key === 'd1ed74ff06ab5e4f6b458c67a2d0662fc0ba99ac6f93b9f648ba30f6c94d03ad') {
    pending.push(import('./chunks/chunk-cb35cbe4b25fa462f133534b868b363c345a873c6047858b5e93b14bd8ce0440.js'));
  }
  if (key === '005bbb62ef525678a043d5ff2fa105cdf7f361da305cb2912a7f4cca5d0527ab') {
    pending.push(import('./chunks/chunk-cb35cbe4b25fa462f133534b868b363c345a873c6047858b5e93b14bd8ce0440.js'));
  }
  return Promise.all(pending);
}
window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;
window.Vaadin.Flow.resetFocus = () => {
 let ae=document.activeElement;
 while(ae&&ae.shadowRoot) ae = ae.shadowRoot.activeElement;
 return !ae || ae.blur() || ae.focus() || true;
}