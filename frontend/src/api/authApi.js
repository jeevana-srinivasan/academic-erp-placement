import { apiRequest } from "./apiClient.js";


/* Backend Google authentication entry point */

export const GOOGLE_LOGIN_URL =
    import.meta.env.VITE_GOOGLE_LOGIN_URL ||
    "http://localhost:8080/oauth2/authorization/google";


/* Retrieve authenticated employee */

export function getCurrentUser(signal) {

    return apiRequest(
        "/auth/me",
        { signal }
    );
}


/* Revoke employee JWTs and clear cookies */

export function logout() {

    return apiRequest(
        "/auth/logout",
        {
            method: "POST"
        }
    );
}