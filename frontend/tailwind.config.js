export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        smart: {
          bg: "#07111f",
          panel: "#0d1b2f",
          cyan: "#20e3ff",
          violet: "#8b5cf6",
          green: "#2af598",
          amber: "#fbbf24",
          red: "#fb7185",
          ink: "#e5f0ff"
        }
      },
      boxShadow: {
        glow: "0 18px 55px rgba(0, 166, 214, 0.18)"
      }
    }
  },
  plugins: []
}
