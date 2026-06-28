/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,vue}",
  ],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: '#8B5CF6',
          50: 'rgba(139, 92, 246, 0.08)',
          100: 'rgba(139, 92, 246, 0.14)',
          200: 'rgba(139, 92, 246, 0.22)',
          600: '#7C3AED',
        },
        secondary: '#06B6D4',
        accent: '#F43F5E',
        success: '#10B981',
        warning: '#F59E0B',
        background: '#0B1120',
        surface: {
          DEFAULT: '#131C31',
          light: '#1B2540',
          hover: '#243049',
        },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', 'sans-serif'],
        mono: ['JetBrains Mono', 'monospace'],
      },
      borderRadius: {
        'sm': '6px',
        'md': '12px',
        'lg': '16px',
      },
    },
  },
  plugins: [],
}
