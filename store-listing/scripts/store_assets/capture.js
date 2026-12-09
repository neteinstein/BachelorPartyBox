// Step 1 of build.sh: drives the real web build (same shared Compose UI as Android) in headless
// Chromium and saves the raw app screens to store-listing/scripts/store_assets/raw/<locale>/.
// Compose draws into a <canvas>, so taps are fixed coordinates on the default layout
// (same approach as scripts/web-screenshots.js). Adjust them if a screen's layout changes.
const { chromium } = require('playwright');
const path = require('path');
const fs = require('fs');

const URL = process.env.PARTYBOX_URL || 'http://localhost:8765/';
const W = 412;
const H = 892; // ~9:19.5, a modern phone
const LOCALES = { 'en-US': 'en-US', 'pt-PT': 'pt-PT' };

(async () => {
  const browser = await chromium.launch();
  for (const [dir, locale] of Object.entries(LOCALES)) {
    const out = path.join(__dirname, 'raw', dir);
    fs.mkdirSync(out, { recursive: true });
    const open = async (scheme) => {
      const ctx = await browser.newContext({ viewport: { width: W, height: H }, deviceScaleFactor: 2.5, locale, colorScheme: scheme });
      const page = await ctx.newPage();
      page.on('pageerror', (e) => console.error('pageerror:', e.message));
      await page.goto(URL, { waitUntil: 'load' });
      await page.waitForTimeout(6000);
      return page;
    };
    const shot = async (page, name, wait = 2000) => {
      await page.waitForTimeout(wait);
      await page.screenshot({ path: path.join(out, `${name}.png`) });
      console.log('captured', dir, name);
    };

    // The app opens on the start screen: two cards, In person (top) and Digital. Tap points match
    // scripts/web-screenshots.js.
    const inPerson = async (page) => {
      await page.mouse.click(W / 2, 380);
      await page.waitForTimeout(2500);
    };

    let page = await open('light');
    await shot(page, 'home', 500);
    await inPerson(page);
    await page.mouse.click(185, 340); // second filter chip ("Outdoors")
    await page.mouse.move(W / 2, 90); // off the chips, so none is drawn hovered
    await shot(page, 'filters');
    await page.close();

    page = await open('light');
    await inPerson(page);
    await page.mouse.click(150, 520); // first game
    await shot(page, 'detail', 3000);
    await page.close();

    page = await open('dark');
    await page.mouse.click(W - 42, 34); // settings gear
    await shot(page, 'settings');
    await page.close();
  }
  await browser.close();
})();
