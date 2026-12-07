export const SELECTABLE_STUDENT = {

    studentId: 1,

    rollNumber: "DEMO001",

    fullName: "Ananya Rao",

    email: "ananya@example.com",

    cgpa: 9.2,

    totalCredits: 48,

    graduationYear: 2026,

    domain: {
        domainId: 2,
        program: "M.Tech CSE",
        batch: 2026
    },

    specialisation: {
        specialisationId: 1,
        code: "TS",
        name: "Theory & Systems"
    },

    eligible: true,

    eligibilityReasons: [],

    applicationId: 1001,

    applicationStatus: "APPLIED",

    cvAvailable: false,

    placed: false,

    selectedPlacementId: null,

    selectable: true,

    selectionBlockingReasons: []
};


export const INELIGIBLE_STUDENT = {

    ...SELECTABLE_STUDENT,

    studentId: 4,

    rollNumber: "DEMO004",

    fullName: "Arjun Das",

    cgpa: 7.6,

    eligible: false,

    eligibilityReasons: [
        "CGPA is below the minimum requirement"
    ],

    selectable: false,

    selectionBlockingReasons: [
        "Student is not academically eligible"
    ]
};