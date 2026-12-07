const AUTHENTICATION_LOST_CODES = new Set([
    "AUTHENTICATION_REQUIRED",
    "INVALID_TOKEN",
    "TOKEN_EXPIRED",
    "TOKEN_REVOKED",
    "EMPLOYEE_DISABLED",
    "UNAUTHORIZED_DEPARTMENT"
]);


export function isAuthenticationLost(error) {

    return (

        error?.status === 401 ||

        (
            error?.status === 403 &&

            AUTHENTICATION_LOST_CODES.has(
                error.errorCode
            )
        )
    );
}


const AUTH_ERROR_MESSAGES = {

    GOOGLE_EMAIL_NOT_VERIFIED:
        "Your Google email address could not be verified.",

    EMPLOYEE_NOT_REGISTERED:
        "This Google account is not registered as an authorized employee.",

    GOOGLE_IDENTITY_MISMATCH:
        "This Google account does not match the employee's linked identity.",

    GOOGLE_AUTHENTICATION_FAILED:
        "Google sign-in could not be completed. Please try again.",

    EMPLOYEE_DISABLED:
        "Your application access has been disabled. Contact the administrator.",

    UNAUTHORIZED_DEPARTMENT:
        "Your department is not authorized to access this application.",

    ACCESS_DENIED:
        "You do not have permission to access this application.",

    INVALID_TOKEN:
        "Your session is invalid or has expired. Please sign in again.",

    TOKEN_EXPIRED:
        "Your session has expired. Please sign in again.",

    TOKEN_REVOKED:
        "Your session is no longer valid. Please sign in again.",

    AUTHENTICATION_REQUIRED:
        "Please sign in to continue."
};


export function getAuthErrorMessage(errorCode) {

    if (!errorCode) {
        return "";
    }

    return Object.hasOwn(
        AUTH_ERROR_MESSAGES,
        errorCode
    )
        ? AUTH_ERROR_MESSAGES[errorCode]
        : "Authentication could not be completed. Please try again.";
}