import { defineConfig, presetUno, presetIcons, presetTypography, presetWebFonts } from 'unocss'

export default defineConfig({
  presets: [
    presetUno(),
    presetIcons(),
    presetTypography(),
    presetWebFonts({
      provider: 'google',
      fonts: {
        sans: 'Inter:200,300,400,500,600',
        serif: 'Cormorant Garamond:300,400,500,600,700',
        mono: 'IBM Plex Mono:300,400,500,600',
      },
    }),
  ],
  theme: {
    colors: {
      silentblack: '#0a0a0a',
      silentwhite: '#fafafa',
      brand: 'rgba(var(--c-accent), %alpha)',
      base: 'rgba(var(--c-bg), %alpha)',
      content: 'rgba(var(--c-fg), %alpha)',
    },
  },
  rules: [
    ['animate-pulse-soft', { animation: 'pulse-soft 2.8s ease-in-out infinite' }],
    ['animate-spin-slow', { animation: 'spin 28s linear infinite' }],
  ],
  preflights: [
    {
      getCSS: () => `
        /* two grades, four named states — mono (silent luxury) and
           chroma (psychedelic clean). --c-accent is the single source
           of truth for brand; mono's accent is the neutral fg so the
           deck renders pure film noir. */
        :root {
          --c-bg: 250, 250, 250;
          --c-fg: 10, 10, 10;
          --c-accent: 10, 10, 10;
        }
        :root.dark {
          --c-bg: 10, 10, 10;
          --c-fg: 250, 250, 250;
          --c-accent: 250, 250, 250;
        }
        :root.chroma {
          --c-accent: 124, 58, 237;
        }
        :root.chroma.dark {
          --c-accent: 168, 85, 247;
        }
        body {
          background-color: rgba(var(--c-bg), 1);
          color: rgba(var(--c-fg), 1);
          transition: background-color 0.7s ease, color 0.7s ease;
        }
        @keyframes pulse-soft { 0%, 100% { opacity: .35 } 50% { opacity: 1 } }
        @keyframes spin { to { transform: rotate(360deg) } }
      `,
    },
  ],
})
