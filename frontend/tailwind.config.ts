import type { Config } from "tailwindcss";

const config: Config = {
  darkMode: 'class',
  content: [
    "./pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./components/**/*.{js,ts,jsx,tsx,mdx}",
    "./app/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      colors: {
        background: "var(--background)",
        foreground: "var(--foreground)",
        // Paleta MindFlow — extraída del logotipo (onda teal sobre fondo azul-marino oscuro)
        brand: {
          50:  "#E6F7F7",
          100: "#C0ECEB",
          200: "#8DD9D6",
          300: "#4ECDC4",  // mint claro del logo
          400: "#2AABBC",  // teal medio del logo
          500: "#1A8FA0",  // color primario de acción
          600: "#117A8A",  // hover / estados activos
          700: "#0D6275",
          800: "#0A4A5C",
          900: "#0B2D3A",  // fondo oscuro del logo
          950: "#071E28",
        },
      },
    },
  },
  plugins: [],
};
export default config;
