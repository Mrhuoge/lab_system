import "vuetify/styles";
import { createVuetify } from "vuetify";

export const vuetify = createVuetify({
  theme: {
    defaultTheme: "labTheme",
    themes: {
      labTheme: {
        dark: false,
        colors: {
          primary: "#9f3f24",
          secondary: "#284e4a",
          surface: "#fffaf4",
          background: "#f3ecdf",
          success: "#2f7d4b",
          warning: "#b66e14",
          error: "#9b2d20"
        }
      }
    }
  }
});
