# UntilJapan Remake — Developer & Reviewer Guide

This repository contains the source code for the **UntilJapan Remake**, a premium "silent luxury" digital experience mapping the original `untiljapan.xyz` into a modern, tactile, horizontal carousel layout.

The application is built using ClojureScript, Reagent, Re-frame, shadow-cljs, and UnoCSS.

---

## 🛠️ Prerequisites

Ensure you have the following installed on your machine:

1. **Node.js**: Version `18.x` or `20.x` (LTS recommended)
2. **Java Development Kit (JDK)**: Version `11` or `17` (shadow-cljs runs on the JVM)
   > [!NOTE]
   > For local compatibility, `shadow-cljs` is pinned to `2.28.20` to avoid JVM class version errors on older Java runtime environments.

---

## 🚀 Setup & Installation

To initialize the project dependencies and set up the Git hooks (via Husky):

```bash
# Install NPM dependencies & automatically configure Husky hooks
npm install
```

---

## 💻 Daily Development Commands

Below is a reference guide for all common daily tasks:

| Purpose                | Command           | Notes                                                                             |
| :--------------------- | :---------------- | :-------------------------------------------------------------------------------- |
| **Start Dev Compiler** | `npm run dev`     | Compiles CLJS, watches files, and starts a dev server at `http://localhost:8080`. |
| **Start CSS Watcher**  | `npm run dev:css` | Watches `src/` and `public/` to compile utility classes into `public/uno.css`.    |
| **Lint JS Configs**    | `npm run lint`    | Runs ESLint to check configuration files (`uno.config.js`).                       |
| **Format Files**       | `npm run format`  | Runs Prettier to auto-format HTML, CSS, JS, JSON, and MD files.                   |
| **Production Build**   | `npm run build`   | Compiles production CSS via UnoCSS and runs shadow-cljs compilation.              |
| **Vercel Dev**         | `npx vercel dev`  | Emulates the Vercel edge/deployment environment locally.                          |

---

## 🔌 ClojureScript REPL Workflow

Connecting to the REPL enables dynamic, interactive development:

### 1. Connecting via Terminal

First, make sure the development server is running (`npm run dev`). Then, in a separate terminal window, start the CLJS browser REPL:

```bash
npx shadow-cljs cljs-repl app
```

### 2. Connecting via VS Code (Calva)

1. Run `npm run dev` in your terminal.
2. In VS Code, open the command palette (`Cmd+Shift+P` / `Ctrl+Shift+P`) and select **Calva: Connect to a Running REPL Server in the Project**.
3. Choose **shadow-cljs** as the project type.
4. Select the **:app** build.

---

## 🔍 Code Linting & Styling

We enforce code formatting and configuration linting using `prettier`, `eslint`, `husky`, and `lint-staged`.

- **On Commit (Automated)**: Husky runs `lint-staged` on staged files.
  - JS files are auto-formatted with Prettier and linted with ESLint.
  - HTML, CSS, JSON, and Markdown files are auto-formatted with Prettier.
- **Manual Linting Check**:
  ```bash
  npm run lint
  ```
- **Manual Auto-Formatting**:
  ```bash
  npm run format
  ```

---

## 📦 Review & Release Build Workflow

Before submitting a Pull Request or deploying, verify that the project builds cleanly.

### 1. Compile locally

Verify that ClojureScript compilation and UnoCSS execution succeed:

```bash
npm run build
```

### 2. Advanced Release Compilation

Create a minified, production-ready build to test asset optimization:

```bash
npx shadow-cljs release app
```

### 3. Clean Build Cache

If the compiler gets stuck or state becomes corrupted, run:

```bash
# Remove build cache and compiled bundle artifacts
rm -rf .shadow-cljs/ public/js/compiled/
```

---

## 🚀 Deployment (Vercel)

The application is hosted on Vercel. Use the following commands to manage deployments:

```bash
# 1. Preview Deployment (Generates a preview URL for code review)
npx vercel

# 2. Production Deployment (Promotes preview to main live site)
npx vercel --prod
```

---

## 📐 Architectural Guidelines (Mandatory)

All developers and code reviewers must adhere to the core architectural principles defined below.

### 1. The 4-Layer CSS Matrix

We do not use long inline lists of class strings. Every UI component separates styles into a Clojure map under four distinct concerns:

- **`:layout`** (The Skeleton): Flexbox, grids, positioning, sizing, scroll snap settings.
- **`:aesthetic`** (The Skin): Colors, typography, borders, blend modes, shadows.
- **`:interactive`** (The Nerves): Hover, focus, transitions, active effects, cursor styles.
- **`:dynamic`** (The State): Classes toggled dynamically based on state subscriptions.

Use the `cx` utility function in `src/untiljapan/core.cljs` to join these layers:

```clj
(defn cx [& classes]
  (clojure.string/join " " (remove empty? classes)))
```

### 2. Component Hierarchy

- **Atoms** (`src/untiljapan/components/atoms.cljs`): Pure, dumb components (buttons, text wrappers).
- **Molecules** (`src/untiljapan/components/molecules.cljs`): Composite components (cards, forms).
- **Slides** (`src/untiljapan/slides/`): Full screen-sized horizontal sections.

---

## ✅ Pull Request / Review Checklist

When reviewing code or before submitting a PR, ensure the following checklist is completed:

- [ ] **No Warnings**: shadow-cljs compile completes without syntax or dependency warnings.
- [ ] **Styles Conform**: Classes are strictly categorized into the `:layout`, `:aesthetic`, `:interactive`, and `:dynamic` schema.
- [ ] **Format Clean**: `npm run format` was run and files are fully formatted.
- [ ] **Interactive Responsiveness**: Snapping scroll container behaves correctly on horizontal swipes/scrolls.
- [ ] **Theme Transitions**: Dark/Light mode toggle functions smoothly without flash-of-unstyled-content.
- [ ] **Audio/Visual Elements**: Audio visualizer performs at high frame-rates and respects browser autoplay restrictions.
