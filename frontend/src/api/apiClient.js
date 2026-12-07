
const API_BASE = "/api";

const SAFE_METHODS = new Set([
    "GET",
    "HEAD",
    "OPTIONS"
]);


/* ========================================================
   Standard API error
   ======================================================== */

export class ApiError extends Error {

    constructor(
        message,
        {
            status = 0,
            errorCode = "UNKNOWN_ERROR",
            fieldErrors = null
        } = {}
    ) {

        super(message);

        this.name = "ApiError";

        this.status = status;

        this.errorCode = errorCode;

        this.fieldErrors = fieldErrors;
    }
}


/* ========================================================
   Internal HTTP request helper
   ======================================================== */

async function sendRequest(path, options) {

    try {

        return await fetch(
            `${API_BASE}${path}`,
            options
        );

    } catch (error) {

        // Preserve cancellation for React useEffect cleanup.

        if (error.name === "AbortError") {
            throw error;
        }

        throw new ApiError(
            "Unable to connect to the server. Please try again.",
            {
                status: 0,
                errorCode: "NETWORK_ERROR"
            }
        );
    }
}


/* ========================================================
   Parse and validate HTTP responses
   ======================================================== */

async function parseResponse(response) {

    if (response.status === 204) {
        return null;
    }

    const contentType =
        response.headers.get("Content-Type") || "";

    let data = null;

    if (contentType.includes("application/json")) {

        try {

            data = await response.json();

        } catch (error) {

            if (error.name === "AbortError") {
                throw error;
            }

            throw new ApiError(
                "The server returned an invalid JSON response.",
                {
                    status: response.status,
                    errorCode: "INVALID_RESPONSE"
                }
            );
        }
    }

    if (!response.ok) {

        throw new ApiError(

            data?.message ||
                `Request failed with status ${response.status}.`,

            {
                status: response.status,

                errorCode:
                    data?.errorCode || "HTTP_ERROR",

                fieldErrors:
                    data?.fieldErrors || null
            }
        );
    }

    if (!contentType.includes("application/json")) {

        throw new ApiError(
            "Unexpected response format from the server.",
            {
                status: response.status,
                errorCode: "INVALID_RESPONSE"
            }
        );
    }

    return data;
}


/* ========================================================
   Retrieve masked CSRF token
   ======================================================== */

async function getCsrfToken(signal) {

    const response = await sendRequest(
        "/auth/csrf",
        {
            method: "GET",

            credentials: "same-origin",

            cache: "no-store",

            headers: {
                Accept: "application/json"
            },

            signal
        }
    );

    const csrf = await parseResponse(response);

    if (
        !csrf ||
        csrf.headerName !== "X-XSRF-TOKEN" ||
        typeof csrf.token !== "string" ||
        csrf.token.length === 0
    ) {

        throw new ApiError(
            "The server returned an invalid CSRF token.",
            {
                status: 0,
                errorCode: "INVALID_CSRF_RESPONSE"
            }
        );
    }

    return csrf;
}


/* ========================================================
   Main JSON API client
   ======================================================== */

export async function apiRequest(
    path,
    {
        method = "GET",
        body,
        signal
    } = {}
) {

    const httpMethod = method.toUpperCase();

    const headers = {
        Accept: "application/json"
    };

    const requestOptions = {

        method: httpMethod,

        credentials: "same-origin",

        cache: "no-store",

        headers,

        signal
    };


    // Serialize JSON request body.

    if (body !== undefined) {

        headers["Content-Type"] =
            "application/json";

        requestOptions.body =
            JSON.stringify(body);
    }


    // Protect every modifying HTTP request.

    if (!SAFE_METHODS.has(httpMethod)) {

        const csrf = await getCsrfToken(signal);

        headers[csrf.headerName] = csrf.token;
    }


    // Execute the actual API request.

    const response = await sendRequest(
        path,
        requestOptions
    );

    return parseResponse(response);
}


/* ========================================================
   PDF retrieval
   ======================================================== */

export async function apiPdfRequest(
    path,
    { signal } = {}
) {

    const response = await sendRequest(
        path,
        {
            method: "GET",

            credentials: "same-origin",

            cache: "no-store",

            headers: {
                Accept: "application/pdf, application/json"
            },

            signal
        }
    );

    if (!response.ok) {

        return parseResponse(response);
    }

    const contentType =
        response.headers.get("Content-Type") || "";

    if (!contentType.startsWith("application/pdf")) {

        throw new ApiError(

            "The server did not return a PDF document.",

            {
                status: response.status,
                errorCode: "INVALID_RESPONSE"
            }
        );
    }

    return response.blob();
}
