import React from "react";
import { createRoot } from "react-dom/client";
import App from "./App.jsx";

const rootElement = document.getElementById("root");

try {
  createRoot(rootElement).render(
    <React.StrictMode>
      <App />
    </React.StrictMode>
  );
} catch (error) {
  rootElement.innerHTML = `
    <main style="font-family: Arial, sans-serif; padding: 32px; color: #12345b;">
      <h1>Smart Parking Platform</h1>
      <p>The website started, but React could not render.</p>
      <pre style="white-space: pre-wrap; background: #f1f5f9; padding: 16px; border-radius: 8px;">${String(error)}</pre>
    </main>
  `;
}
