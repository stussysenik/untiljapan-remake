# UntilJapan Remake: Open Architecture Specification (OpenSpec)

## 1. Core Philosophy

The objective is to craft a "silent luxury" digital experience mapping the original `untiljapan.xyz` into a modern, tactile, horizontal carousel layout. The codebase must be treated as a factory: highly structured, deterministic, and easily maintainable by a cross-functional team (Design & Dev).

## 2. The 4-Layer CSS Matrix

We abandon the standard utility-class soup pattern. Every UI component is defined by a rigorous Clojure map that separates concerns.

### The Matrix:

1. **`:layout`** (The Skeleton)
   - Controls flexbox, grids, absolute/relative positioning, height, width, and scroll snapping.
   - _Example:_ `relative w-screen h-screen flex flex-col justify-center snap-center`
2. **`:aesthetic`** (The Skin)
   - Controls typography, background colors, mix-blend modes, opacities, and borders.
   - _Example:_ `bg-silentblack text-silentwhite font-serif tracking-widest`
3. **`:interactive`** (The Nerves)
   - Controls hover states, transitions, durations, and cursor styles.
   - _Example:_ `cursor-pointer hover:text-brand transition-colors duration-300`
4. **`:dynamic`** (The State - Re-frame Driven)
   - Controls classes that toggle based on application state (e.g., active slide, loading status).
   - _Example:_ `(if @active? "opacity-100" "opacity-50")`

### Compilation Function

```clojure
(defn cx [& classes]
  (clojure.string/join " " (remove empty? classes)))
```

## 3. Data Flow & Re-frame Architecture (Next Phase)

To power the `:dynamic` layer, the app must integrate Re-frame.

### App Database (app-db)

```clojure
{:active-slide-id :music
 :newsletter      {:status :idle ; :loading, :success, :error
                   :email  ""}
 :audio-engine    {:playing? false
                   :volume   0.5}}
```

### Event Handlers

- `:set-active-slide` -> Dispatched by an IntersectionObserver tracking the horizontal scroll.
- `:submit-newsletter` -> Triggers async API call, updates `:status` to `:loading`.

### Subscriptions

- `:active-slide` -> Used to trigger `:dynamic` animations on the currently focused slide.
- `:newsletter-status` -> Updates the `:interactive` layer of the submit button (e.g., disables it and adds a spinner).

## 4. The Component Domain

Components are split into three atomic levels:

1. **Atoms (`src/untiljapan/components/atoms.cljs`)**: Buttons, inputs, typography components. Pure functions.
2. **Molecules (`src/untiljapan/components/molecules.cljs`)**: Album cards, Newsletter forms.
3. **Slides (`src/untiljapan/slides/*.cljs`)**:
   - `hero.cljs`: The introduction.
   - `music.cljs`: The discography.
   - `newsletter.cljs`: The community opt-in.
   - `visualizer.cljs`: The immersive +1 WebGL/Audio experience.

## 5. UnoCSS Configuration (Tokens)

The `uno.config.js` acts as the single source of truth for Layer 2 (`:aesthetic`). No hardcoded hex values are allowed in the ClojureScript files.

- Brand: `#fb875e`
- Silent Black: `#0a0a0a`
- Silent White: `#fafafa`
- Typography: `Judson` (Serif) & `Roboto` (Sans)

## 6. Build Pipeline

- **Development:** `shadow-cljs watch app` + `unocss --watch`
- **Production:** `shadow-cljs release app` + `unocss (prod flag)`
