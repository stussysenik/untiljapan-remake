# UntilJapan Remake

A locked frame of type and spectrum bars replaces a scrolling carousel.

**Reviewed 2026-11-27** · 2026-08-04 → 2026-08-05 · 7 commits

- **What it is** — ClojureScript/Reagent reinterpretation of `untiljapan.xyz` with shadow-cljs and UnoCSS.
- **Focus** — A "silent luxury" music experience where copy is the artifact, not the explanation.
- **Learning outcome** — Ship a visualizer whose text survives mechanical word and numeral gates.
- **Innovation** — `scripts/audit.mjs` enforces the loss function — banned words, phonetic glosses and `LABEL:` captions fail `npm test`.
- **Build** — 1-day build, 7 commits

## Screenshots / evidence

![Hero frame](shots/shot-hero.png)
![Final visualizer](shots/viz-final.png)

## Run

```sh
npm install
npm run dev
npm run dev:css
npm run build
npm test
npx shadow-cljs release app
npx vercel --prod
```

## Details

- Four CSS layers — `:layout`, `:aesthetic`, `:interactive`, `:dynamic` — replace long utility strings.
- `shadow-cljs` is pinned to 2.28.20 for older JVMs; R3 gates numeral-lean copy.
