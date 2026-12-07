export const DEFAULT_STUDENT_FILTERS = Object.freeze({
    view: "ALL",
    search: "",
    minCgpa: "",
    maxCgpa: "",
    domainId: "",
    specialisationId: "",
    applicationStatus: "",
    eligible: "",
    placed: "",
    graduationYear: ""
});


export function validateStudentFilters(filters) {

    const errors = {};

    for (const key of ["minCgpa", "maxCgpa"]) {

        const value = filters[key];

        if (value !== "") {

            const number = Number(value);

            if (
                !/^\d+(?:\.\d{1,2})?$/.test(String(value)) ||
                !Number.isFinite(number) ||
                number < 0 ||
                number > 10
            ) {

                errors[key] =
                    "Enter a CGPA from 0 to 10 with at most two decimal places.";
            }
        }
    }

    if (
        !errors.minCgpa &&
        !errors.maxCgpa &&
        filters.minCgpa !== "" &&
        filters.maxCgpa !== "" &&
        Number(filters.minCgpa) > Number(filters.maxCgpa)
    ) {

        errors.maxCgpa =
            "Maximum CGPA must be at least the minimum CGPA.";
    }

    if (filters.search.trim().length > 100) {

        errors.search =
            "Search must not exceed 100 characters.";
    }

    if (filters.graduationYear !== "") {

        const year = Number(filters.graduationYear);

        if (
            !Number.isInteger(year) ||
            year < 1900 ||
            year > 2100
        ) {

            errors.graduationYear =
                "Enter a valid graduation year.";
        }
    }

    return errors;
}


export function normalizeStudentFilters(filters) {

    return {
        ...filters,
        search: filters.search.trim()
    };
}


export function getApplicationLabel(status) {

    switch (status) {

        case "APPLIED":
            return "Applied";

        case "SELECTED":
            return "Selected";

        case "NOT_SELECTED":
            return "Not selected";

        case "NOT_APPLIED":
        case null:
        case undefined:
            return "Not applied";

        default:
            return String(status).replaceAll("_", " ");
    }
}


export function getApplicationTone(status) {

    switch (status) {

        case "SELECTED":
            return "success";

        case "APPLIED":
            return "info";

        case "NOT_SELECTED":
            return "danger";

        default:
            return "neutral";
    }
}