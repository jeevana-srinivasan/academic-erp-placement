export const PLACEMENTS = [

    {
        placementId: 101,
        organisationId: 1,
        organisationName: "Cisco",
        profile: "Network Engineer",
        minimumGrade: 8,
        intake: 3,
        selectedCount: 0,
        remainingIntake: 3,
        eligibleCount: 6,
        applicantCount: 10,
        intakeFull: false
    },

    {
        placementId: 104,
        organisationId: 4,
        organisationName: "IBM",
        profile: "Security Analyst",
        minimumGrade: 7,
        intake: 1,
        selectedCount: 1,
        remainingIntake: 0,
        eligibleCount: 12,
        applicantCount: 2,
        intakeFull: true
    }
];


export const PLACEMENT_DETAIL = {

    ...PLACEMENTS[0],

    organisationAddress: "Bengaluru",

    description: "Network engineering opportunity.",

    allowedDomains: [

        {
            domainId: 1,
            program: "M.Tech CSE",
            batch: 2025
        },

        {
            domainId: 2,
            program: "M.Tech CSE",
            batch: 2026
        }
    ],

    allowedSpecialisations: [

        {
            specialisationId: 1,
            code: "TS",
            name: "Theory & Systems"
        }
    ]
};