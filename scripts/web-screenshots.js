#!/usr/bin/env node
// Drives the web build in headless Chromium and screenshots the main screens, for checking UI
// changes when no emulator/simulator is available (cloud agents). See
// .claude/skills/check-web-ui/SKILL.md.
//
//   ./gradlew :webApp:wasmJsBrowserDistribution
//   (cd webApp/build/dist/wasmJs/productionExecutable && python3 -m http.server 8765) &
//   node scripts/web-screenshots.js <out-dir> [width] [height] [light|dark] [en-US|pt-PT] [scale]
//
// scale is the device pixel ratio: 1 for a quick check, 2 for images people will look at (docs/screenshots).
//
// Compose draws into a <canvas>, so there is no DOM to query: taps are fixed coordinates on the
// default layout. Adjust them if a screen's layout changes.
const { chromium } = require('playwright');

(async () => {
  const [out = 'screenshots', W = '412', H = '860', scheme = 'light', locale = 'en-US', scale = '1'] = process.argv.slice(2);
  const w = Number(W);
  const h = Number(H);
  const browser = await chromium.launch();
  const context = await browser.newContext({ viewport: { width: w, height: h }, deviceScaleFactor: Number(scale), locale, colorScheme: scheme });
  const page = await context.newPage();
  page.on('pageerror', (e) => console.error('pageerror:', e.message));
  const name = (n) => `${out}/${scheme}-${locale}-${w}x${h}-${n}.png`;
  const shot = async (n, wait = 1800) => {
    await page.waitForTimeout(wait);
    await page.screenshot({ path: name(n) });
    console.log('wrote', name(n));
  };
  const home = async () => {
    await page.goto('http://localhost:8765/', { waitUntil: 'load' });
    await page.waitForTimeout(6000);
  };
  // The header is taller on a phone, where its title wraps onto two lines.
  const narrow = w < 600;
  const chipsY = narrow ? 340 : 272;
  const searchY = narrow ? 246 : 179;
  const virtualY = narrow ? 435 : 357; // the "Virtual · Split the bill" banner under the chips
  const firstGameY = narrow ? 650 : 520;
  await home();
  await shot('1-home', 0);
  await page.mouse.click(185, chipsY); // second filter chip ("Outdoors")
  await page.mouse.move(w / 2, 90); // off the chips, so none is drawn hovered
  await shot('2-filtered');
  await page.mouse.click(w * 0.45, searchY); // search field
  await page.keyboard.type('zzz');
  await shot('3-empty');
  await home();
  await page.mouse.click(150, firstGameY); // first game
  await shot('4-detail', 3000);
  await page.mouse.wheel(0, h * 0.8);
  await shot('5-detail-scrolled');
  await home();
  await page.mouse.click(w - 34, 30); // settings gear, top right of the header
  await shot('6-settings');
  await home();
  await page.mouse.click(w / 2, virtualY); // Virtual banner
  await shot('7-virtual');
  await page.mouse.click(200, 400); // the Quites card (the first card, at the left on desktop)
  await shot('8-quites-loading', 300);
  await shot('9-quites', 6000); // the live page, in the web build's iframe overlay
  await browser.close();
})();
