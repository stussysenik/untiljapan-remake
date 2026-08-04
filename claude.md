# UntilJapan Remake: Claude Onboarding & Handoff (claude.md)

## System Prompt Context

You are tasked with continuing the development of the "UntilJapan Remake" project. This is a highly polished, "awwwards-level", "silent luxury" web experience.

We are translating the standard vertical layout of `untiljapan.xyz` into a horizontal scroll-snapping carousel experience.

## The Constraints & Rules You Must Follow

1. **Tech Stack:** ClojureScript, Reagent, Re-frame, shadow-cljs, and UnoCSS (Tachyons-style utility classes).
2. **The 4-Layer CSS Rule:** You MUST NOT hardcode long strings of utility classes. You must separate them into distinct layers:
   - `:layout` (structure, flex, grids, positioning)
   - `:aesthetic` (colors, typography, borders, mix-blends)
   - `:interactive` (hover states, focus, transitions)
   - `:dynamic` (Re-frame state-based classes)
3. **No Inline Styles:** Use UnoCSS utility classes exclusively. Any custom animations should be added to `uno.config.js`.
4. **The Carousel Pattern:** Sections are `w-screen h-screen snap-center shrink-0` elements housed within a horizontal scrolling container.

## Current Project State

The project has been initialized via npm and shadow-cljs.

- `src/untiljapan/core.cljs`: Contains the baseline components using the layer separation pattern.
- `uno.config.js`: Contains the design tokens.
- `public/index.html` & `public/style.css`: Basic entry points.

## Your Next Steps

1. **Integrate Re-frame:** Set up the event loops (`re-frame/reg-event-db`, `re-frame/reg-sub`) to control dynamic UI states (e.g., active carousel slide index, newsletter submission loading states).
2. **Apply the `:dynamic` layer:** Update the `(cx ...)` utility and components to accept Re-frame subscriptions for dynamic styling.
3. **Add Framer Motion / GSAP (Optional but recommended):** If native CSS scroll snapping isn't smooth enough for the "awwwards-level" feel, orchestrate GSAP ScrollTrigger or Framer Motion to handle the horizontal scroll physics.
4. **Finalize the "+1" Slide:** Expand the immersive visualizer slide with WebGL (Three.js/Threlte equivalent) or advanced audio-reactive elements.

---

_End of Prompt Context. Proceed by reviewing `openspec.md` and `src/untiljapan/core.cljs`._
