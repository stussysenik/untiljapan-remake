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
      brand: '#fb875e'
    }
  }
})
