export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        linger: {
          indigo: '#5B6CF9',
          indigoBright: '#6E7EFF',
          red: '#FF4D4F',
          lime: '#A3E635',
          surface: '#141418',
          elevated: '#1E1E24',
        },
      },
      fontFamily: {
        sans: [
          '-apple-system',
          'BlinkMacSystemFont',
          '"PingFang SC"',
          '"Hiragino Sans GB"',
          '"Noto Sans SC"',
          'sans-serif',
        ],
        serif: ['"Songti SC"', '"Noto Serif SC"', 'Georgia', 'serif'],
      },
    },
  },
  plugins: [],
};
