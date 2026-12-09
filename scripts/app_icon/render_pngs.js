// Renders the icon PNGs (iOS, PWA) from the SVGs that pint_and_ring.py writes to build/app_icon/.
//   python3 scripts/app_icon/pint_and_ring.py && node scripts/app_icon/render_pngs.js
// Needs Playwright with Chromium, and ImageMagick (convert).
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');
const repo = path.resolve(__dirname, '../..');
const dir = path.join(repo, 'build/app_icon');
const jobs = [
  ['visible.svg', 1024, 'iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/AppIcon.png'],
  ['visible.svg', 512, 'webApp/src/wasmJsMain/resources/icon-512.png'],
  ['visible.svg', 192, 'webApp/src/wasmJsMain/resources/icon-192.png'],
  ['visible.svg', 180, 'webApp/src/wasmJsMain/resources/apple-touch-icon.png'],
  ['full.svg', 512, 'webApp/src/wasmJsMain/resources/icon-maskable-512.png'],
];
(async () => {
  const browser = await chromium.launch();
  for (const [svg, size, out] of jobs) {
    const page = await browser.newPage({ viewport: { width: size, height: size }, deviceScaleFactor: 2 });
    const data = fs.readFileSync(path.join(dir, svg), 'utf8');
    await page.setContent(`<html><body style="margin:0">${data.replace('<svg ', `<svg width="${size}" height="${size}" style="display:block" `)}</body></html>`);
    const tmp = path.join(dir, 'tmp-2x.png');
    await page.screenshot({ path: tmp, omitBackground: false });
    // Rendered at 2x and box-filtered down: smooth edges, and far less gradient-dither noise to compress.
    const rgba = out.includes('icon-512') || out.includes('icon-192') ? 'PNG32:' : 'PNG24:';
    require('child_process').execFileSync('convert', [tmp, '-filter', 'Box', '-resize', `${size}x${size}`, '-define', 'png:compression-level=9', rgba + path.join(repo, out)]);
    await page.close();
    console.log(out, size);
  }
  await browser.close();
})();
