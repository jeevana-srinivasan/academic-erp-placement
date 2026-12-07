
import {
    apiRequest,
    apiPdfRequest
} from "./apiClient.js";


/* ========================================================
   Placement offers
   ======================================================== */

export function getPlacements(signal) {

    return apiRequest(
        "/placements",
        { signal }
    );
}


export function getPlacementDetails(
    placementId,
    signal
) {

    return apiRequest(

        `/placements/${placementId}`,

        { signal }
    );
}


/* ========================================================
   Query parameter construction
   ======================================================== */

const STUDENT_FILTER_KEYS = [

    "view",

    "search",

    "minCgpa",

    "maxCgpa",

    "domainId",

    "specialisationId",

    "applicationStatus",

    "eligible",

    "placed",

    "graduationYear"
];


export function buildStudentQuery(filters = {}) {

    const params = new URLSearchParams();

    for (const key of STUDENT_FILTER_KEYS) {

        const value = filters[key];

        if (
            value === undefined ||
            value === null ||
            value === ""
        ) {
            continue;
        }

        params.set(
            key,
            String(value)
        );
    }

    return params.toString();
}


/* ========================================================
   Student list and filters
   ======================================================== */

export function getPlacementStudents(

    placementId,

    filters = {},

    signal

) {

    const query = buildStudentQuery(filters);

    const path =
        `/placements/${placementId}/students`;

    return apiRequest(

        query
            ? `${path}?${query}`
            : path,

        { signal }
    );
}


/* ========================================================
   Student details
   ======================================================== */

export function getStudentDetails(

    placementId,

    studentId,

    signal

) {

    return apiRequest(

        `/placements/${placementId}/students/${studentId}`,

        { signal }
    );
}


/* ========================================================
   Student CV
   ======================================================== */

export function getStudentCv(

    placementId,

    studentId,

    signal

) {

    return apiPdfRequest(

        `/placements/${placementId}/students/${studentId}/cv`,

        { signal }
    );
}


/* ========================================================
   Select student
   ======================================================== */

export function selectStudent(

    placementId,

    studentId,

    comments = ""

) {

    const body = {

        studentId,

        comments: comments.trim()
    };

    return apiRequest(

        `/placements/${placementId}/select`,

        {
            method: "POST",
            body
        }
    );
}


/* ========================================================
   Reference data
   ======================================================== */

export function getDomains(signal) {

    return apiRequest(
        "/domains",
        { signal }
    );
}


export function getSpecialisations(signal) {

    return apiRequest(
        "/specialisations",
        { signal }
    );
}
