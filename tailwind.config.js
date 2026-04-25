/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        saffron: {
          50: '#fffbf0',
          100: '#fef3d6',
          200: '#fde4ac',
          300: '#fbce78',
          400: '#f9ae3b',
          500: '#f79316',
          600: '#ea730c',
          700: '#c2550c',
          800: '#9a4213',
          900: '#7c3713',
        }
      },
      fontFamily: {
        sans: ['Inter', 'sans-serif'],
      }
    },
  },
  plugins: [],
}
