// Draws the pictures of the Play Store listing: the phone screenshots, seven pictures cut from one long desk on which the
// sheets of the app lie, and the feature graphic, which also opens the README. The sheets are real captures of the RELEASE build (orange tie), which stay out of the repository:
//   ./gradlew :app:assembleRelease -Pstore.screenshots=true      initials instead of the logos of other companies
//
//   node tools/store/generate-store-screenshots.mjs <captures folder> [locale, en-US by default]
//
// Capture the app in the language of the listing: apksim takes it from the "locale" of a --profile file.
// Needs Google Chrome, or CHROME=<path>. The folder holds one 1080 x 2400 PNG at 420 dpi (the default phone of apksim)
// for each name of CAPTURES. The outlines below are in the pixels of these captures: another size needs other outlines.
import { execFileSync } from "node:child_process";
import { existsSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const CAPTURES = [
  "profile", "work", "projects", "skills", // the four tabs, not scrolled
  "h2go", "taskfolio", // the details of these projects
  "contact", // the profile with its "Find me online" sheet open
  "about",
];
/** The captions, line by line. Their size, and for a slip its left side and its width, follow the length of the words. */
const CAPTIONS = {
  "en-US": {
    feature: { lines: ["Resume", "& Lab"], size: 112 },
    profile: { lines: ["My resume", "is an app"], size: 150 },
    work: { lines: ["My career", "so far"], size: 150, x: 130, width: 810 },
    projects: { lines: ["Apps I’ve been", "involved in"], size: 122 },
    browse: { lines: ["Browse it", "like paper"], size: 140, x: 300, width: 730 },
    skills: { lines: ["From Kotlin", "to coaching"], size: 122 },
    contact: { lines: ["Follow me"], size: 200 },
    about: { lines: ["It’s also my", "Android lab"], size: 140 },
  },
  "fr-FR": {
    feature: { lines: ["CV", "& Labo"], size: 112 },
    profile: { lines: ["Mon CV est", "une app"], size: 150 },
    work: { lines: ["Mon parcours", "jusqu’ici"], size: 128, x: 120, width: 880 },
    projects: { lines: ["J’ai contribué", "à ces apps"], size: 122 },
    browse: { lines: ["À feuilleter", "comme du papier"], size: 112, x: 90, width: 940 },
    skills: { lines: ["De Kotlin", "au coaching"], size: 122 },
    contact: { lines: ["Suivez-moi"], size: 185 },
    about: { lines: ["C’est aussi mon", "labo Android"], size: 122 },
  },
};
/** The files, in the order of the listing. */
const PICTURES = ["1_profile", "2_work", "3_projects", "4_browse", "5_skills", "6_contact", "7_about"];

const root = join(dirname(fileURLToPath(import.meta.url)), "../..");
const [folder, locale = "en-US"] = process.argv.slice(2);
const missing = folder ? CAPTURES.filter((name) => !existsSync(join(folder, `${name}.png`))) : CAPTURES;
if (missing.length) {
  console.error(`Usage: generate-store-screenshots.mjs <captures folder> [locale]\nMissing captures: ${missing.map((name) => `${name}.png`).join(", ")}`);
  process.exit(1);
}
const captions = CAPTIONS[locale];
if (!captions) {
  console.error(`No captions for ${locale}: add them to CAPTIONS.`);
  process.exit(1);
}
const images = join(root, `fastlane/metadata/android/${locale}/images`);
if (!existsSync(join(images, "phoneScreenshots"))) {
  console.error(`No such folder: ${join(images, "phoneScreenshots")}`);
  process.exit(1);
}

const INK = "#25113d", CAST = "#a98acb", NIGHT = "#0b0112";
const poly = (p) => "M" + p.map((q) => q.join(",")).join("L") + "Z";
const path = (p, fill, extra = "") => `<path d="${poly(p)}" fill="${fill}" ${extra}/>`;
const SHEET = [[39, 23], [1042, 23], [1042, 2186], [39, 2186]];
// Cut above a heading that what lies over the sheet would only half cover: "Outside work", then "Education".
const SHORT = [[39, 23], [1042, 23], [1042, 1450], [39, 1450]];
const JOBS = [[39, 23], [1042, 23], [1042, 1560], [39, 1560]];
const FOLDED = [[39, 23], [953, 23], [1042, 112], [1042, 2386], [39, 2386]];
const MODAL = [[19, 1482], [959, 1468], [1050, 1556], [1061, 2374], [33, 2396]];
let uid = 0;
// A sheet in picture n: x is its middle, y its top, k its scale, r its angle.
const at = (n, x, y, k, r, dx = 0, dy = 0) => `translate(${n * 1080 + x + dx} ${y + dy}) rotate(${r}) translate(${-540 * k} 0) scale(${k})`;
function sheet(id, shape, n, x, y, k, r, shade = CAST, [dx, dy] = [16, 26]) {
  const c = `k${uid++}`;
  return `<g transform="${at(n, x, y, k, r, dx, dy)}">${path(shape, shade)}</g><g transform="${at(n, x, y, k, r)}"><clipPath id="${c}">${path(shape, "#000")}</clipPath><use href="#c-${id}" clip-path="url(#${c})"/></g>`;
}
const blank = (n, x, y, k, r, shade = CAST, fill = "#ecdff8") => `<g transform="${at(n, x, y, k, r, 12, 18)}">${path(SHEET, shade)}</g><g transform="${at(n, x, y, k, r)}">${path(SHEET, fill, 'stroke="#d6bcf3" stroke-width="3"')}</g>`;
const words = ({ lines, size }, x, y, fill, anchor = "start") => lines.map((t, i) => `<text x="${x}" y="${y + i * size * 1.04}" fill="${fill}" text-anchor="${anchor}" style="font:700 ${size}px Familjen,sans-serif;letter-spacing:${-size * .028}px">${t}</text>`).join("");
const tie = (x, y, k) => `<g transform="translate(${x} ${y}) rotate(8) scale(${k}) translate(-54 -54)"><use href="#tie"/></g>`;
// A caption on a slip of paper, cut a little off square.
function slip({ lines, size, x, width: w }, n, y, r, fill, shade) {
  const h = lines.length * size * 1.04 + size * .72;
  const s = [[0, 10], [w, 0], [w - 8, h], [6, h - 12]];
  const g = (dx, dy, body) => `<g transform="translate(${n * 1080 + x + dx} ${y + dy}) rotate(${r})">${body}</g>`;
  return g(12, 18, path(s, shade)) + g(0, 0, path(s, fill) + words({ lines, size }, size * .5, size * 1.16, "#fff"));
}
const dark = (p) => `<g transform="translate(14 20)">${path(p, CAST)}</g>${path(p, "url(#ground)")}`;

const world = [
  path([[0, 0], [7560, 0], [7560, 1920], [0, 1920]], "#c9b0e6"),
  // blank sheets that lie across the cuts
  blank(2, 40, 300, .8, 9),
  // 1 career: the sheet hangs from the top, its caption on an orange slip
  blank(1, 640, -60, .96, 6.5), sheet("work", JOBS, 1, 600, -70, .96, 2.6),
  slip(captions.work, 1, 1400, -4, "#b42902", "#7f63a3"),
  // 2 apps
  blank(2, 520, 440, .82, -7), sheet("projects", SHEET, 2, 560, 440, .8, -3.2),
  words(captions.projects, 2 * 1080 + 1000, 190, INK, "end"),
  // 3 browse: one page leaves, the next one arrives across the cut
  sheet("taskfolio", FOLDED, 3, 1130, 420, .86, -5), sheet("h2go", FOLDED, 3, 465, 0, .8, 2.4),
  slip(captions.browse, 3, 1430, 3, "#35134a", "#7f63a3"),
  // 4 skills
  blank(4, 372, 400, .88, -4.6), sheet("skills", SHEET, 4, 560, 420, .78, 4),
  words(captions.skills, 4 * 1080 + 80, 180, INK),
  // 5 contact
  sheet("profile", SHORT, 5, 520, 50, .86, 3), sheet("contact", MODAL, 5, 480, -600, .88, -3),
  words(captions.contact, 5 * 1080 + 70, 1790, INK),
  // first and last lie on dark paper, cut on a slant
  dark([[0, 0], [1112, 0], [1048, 1920], [0, 1920]]), dark([[6450, 0], [7560, 0], [7560, 1920], [6512, 1920]]),
  blank(0, 560, 560, .86, -8.5, NIGHT, "#c9b0e6"), sheet("profile", SHEET, 0, 570, 580, .84, -4.5, NIGHT),
  words(captions.profile, 80, 230, "#fff"),
  tie(925, 262, 8),
  blank(6, 680, 560, .9, 8, NIGHT, "#c9b0e6"), sheet("about", FOLDED, 6, 610, 560, .9, 5, NIGHT),
  words(captions.about, 6 * 1080 + 90, 230, "#fff"),
].join("\n");

// The feature graphic: the name of the app on dark paper, and the profile on the desk beside it.
const FEATURE_PANEL = [[0, 0], [668, 0], [590, 500], [0, 500]];
const feature = [
  path([[0, 0], [1024, 0], [1024, 500], [0, 500]], "#c9b0e6"),
  sheet("projects", SHEET, 0, 975, 36, .33, 9, CAST, [6, 10]), sheet("profile", SHEET, 0, 838, 56, .33, -4, CAST, [6, 10]),
  `<g transform="translate(7 10)">${path(FEATURE_PANEL, CAST)}</g>`, path(FEATURE_PANEL, "url(#ground)"),
  tie(545, 250, 5.2),
  `<text x="60" y="152" fill="#c9b0e6" style="font:400 40px Atkinson,sans-serif">Olivier Patry</text>`,
  words(captions.feature, 56, 262, "#fff"),
].join("\n");

const url = (path) => pathToFileURL(resolve(path)).href;
const defs = `${CAPTURES.map((name) => `<image id="c-${name}" width="1080" height="2400" href="${url(join(folder, `${name}.png`))}"/>`).join("\n")}
<g id="tie">${readFileSync(join(root, "design/icon/icon-foreground.svg"), "utf8").replace(/<\/?svg[^>]*>/g, "")}</g>
<linearGradient id="ground" x1="0" y1="0" x2="1" y2="1"><stop stop-color="#52216f"/><stop offset=".9" stop-color="#100219"/></linearGradient>`;
const page = (body, x, width, height) => `<!DOCTYPE html><meta charset="utf-8"><style>
@font-face{font-family:Familjen;font-weight:700;src:url(${url(join(root, "design-system/src/main/res/font/familjen_grotesk_bold.ttf"))})}
@font-face{font-family:Atkinson;src:url(${url(join(root, "design-system/src/main/res/font/atkinson_hyperlegible_next_regular.ttf"))})}
body{margin:0}svg{display:block}</style>
<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="${x} 0 ${width} ${height}"><defs>${defs}</defs>${body}</svg>`;

const chrome = process.env.CHROME ?? "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";
const work = mkdtempSync(join(tmpdir(), "store-"));
function draw(file, body, x, width, height) {
  const source = join(work, "page.html");
  writeFileSync(source, page(body, x, width, height));
  execFileSync(chrome, ["--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1", "--allow-file-access-from-files",
    `--user-data-dir=${join(work, "profile")}`, `--window-size=${width},${height}`, "--virtual-time-budget=2000", `--screenshot=${join(images, file)}`, url(source)], { stdio: "ignore" });
  console.log(`${locale}/${file}`);
}
PICTURES.forEach((name, picture) => draw(`phoneScreenshots/${name}.png`, world, picture * 1080, 1080, 1920));
draw("featureGraphic.png", feature, 0, 1024, 500);
rmSync(work, { recursive: true, force: true });
