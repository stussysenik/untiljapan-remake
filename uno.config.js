import { defineConfig, presetUno, presetIcons, presetTypography, presetWebFonts } from 'unocss'

export default defineConfig({
  presets: [
    presetUno(),
    presetIcons(),
    presetTypography(),
    presetWebFonts({
      provider: 'google',
      fonts: {
        sans: 'Roboto',
        serif: 'Judson',
      },
    }),
  ],
  theme: {
    colors: {
      silentblack: '#0a0a0a',
      silentwhite: '#fafafa',
      brand: '#fb875e',
    },
  },
  rules: [
    ['animate-pulse-soft', { animation: 'pulse-soft 2.8s ease-in-out infinite' }],
    ['animate-spin-slow', { animation: 'spin 28s linear infinite' }],
  ],
  preflights: [
    {
      getCSS: () => `
        @keyframes pulse-soft { 0%, 100% { opacity: .35 } 50% { opacity: 1 } }
        @keyframes spin { to { transform: rotate(360deg) } }
      `,
    },
  ],
})
