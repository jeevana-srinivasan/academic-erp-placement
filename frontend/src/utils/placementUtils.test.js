
import {
    describe,
    it,
    expect
} from "vitest";

import {

    calculatePlacementStatistics,

    filterAndSortPlacements

} from "./placementUtils.js";

import {

    formatCgpa,

    formatMinimumGrade,

    calculatePercentage

} from "./formatters.js";


const OFFERS = [

    {
        placementId: 101,
        organisationName: "Cisco",
        profile: "Network Engineer",
        intake: 3,
        selectedCount: 0,
        remainingIntake: 3,
        minimumGrade: 8,
        intakeFull: false
    },

    {
        placementId: 104,
        organisationName: "IBM",
        profile: "Security Analyst",
        intake: 1,
        selectedCount: 1,
        remainingIntake: 0,
        minimumGrade: 7,
        intakeFull: true
    },

    {
        placementId: 105,
        organisationName: "Infosys",
        profile: "Systems Engineer",
        intake: 6,
        selectedCount: 0,
        remainingIntake: 6,
        minimumGrade: null,
        intakeFull: false
    }
];


describe("placement utilities", () => {

    // TEST 1

    it("calculates complete dashboard statistics", () => {

        expect(

            calculatePlacementStatistics(OFFERS)

        ).toEqual({

            totalOffers: 3,

            totalIntake: 10,

            selectedCount: 1,

            remainingIntake: 9
        });
    });


    // TEST 2

    it("searches organization and profile without case sensitivity", () => {

        const result = filterAndSortPlacements(

            OFFERS,

            { search: "  NETWORK  " }
        );

        expect(

            result.map(p => p.placementId)

        ).toEqual([101]);
    });


    // TEST 3

    it("combines search and availability filters", () => {

        const result = filterAndSortPlacements(

            OFFERS,

            {
                search: "security",

                availability: "FULL"
            }
        );

        expect(

            result.map(p => p.placementId)

        ).toEqual([104]);
    });


    // TEST 4

    it("sorts placements without modifying the source array", () => {

        const result = filterAndSortPlacements(

            OFFERS,

            { sortBy: "REMAINING" }
        );

        expect(

            result.map(p => p.placementId)

        ).toEqual([105, 101, 104]);

        expect(

            OFFERS.map(p => p.placementId)

        ).toEqual([101, 104, 105]);
    });


    // TEST 5

    it("formats academic and intake values safely", () => {

        expect(formatCgpa(8)).toBe("8.00");

        expect(formatCgpa(null)).toBe("—");

        expect(formatCgpa(0)).toBe("0.00");

        expect(

            formatMinimumGrade(null)

        ).toBe("No minimum");

        expect(

            calculatePercentage(1, 4)

        ).toBe(25);

        expect(

            calculatePercentage(0, 0)

        ).toBe(0);

        expect(

            calculatePercentage(5, 3)

        ).toBe(100);
    });

});
