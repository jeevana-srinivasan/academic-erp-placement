import { StrictMode } from "react";

import { createRoot } from "react-dom/client";

import { BrowserRouter } from "react-router-dom";

import AuthProvider from
    "./context/AuthProvider.jsx";

import App from "./App.jsx";

import "./styles/global.css";

import "./styles/auth.css";

import "./styles/layout.css";

import "./styles/placement.css";

import "./styles/students.css";

import "./styles/admin.css";


createRoot(

    document.getElementById("root")

).render(

    <StrictMode>

        <BrowserRouter>

            <AuthProvider>

                <App />

            </AuthProvider>

        </BrowserRouter>

    </StrictMode>
);