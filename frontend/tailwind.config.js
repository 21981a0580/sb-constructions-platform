/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        charcoal: '#141416',
        obsidian: '#1E1E22',
        ivory: '#FAF8F5',
        sand: '#EFEAE0',
        gold: {
          DEFAULT: '#C5A059',
          dark: '#A37F38',
          light: '#E3CC9A',
        },
      },
      fontFamily: {
        serif: ['"Cormorant Garamond"', 'Georgia', 'serif'],
        sans: ['Inter', 'system-ui', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
