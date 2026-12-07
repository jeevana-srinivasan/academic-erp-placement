
import {
    describe,
    it,
    expect
} from "vitest";

import {
    buildStudentQuery
} from "./placementApi.js";


describe("buildStudentQuery", () => {


    // TEST 1

    it("returns an empty query when no filters exist", () => {

        expect(
            buildStudentQuery()
        ).toBe("");
    });


    // TEST 2

    it("includes selected view and CGPA", () => {

        const query = buildStudentQuery({

            view: "ELIGIBLE",

            minCgpa: 8.5
        });

        const params =
            new URLSearchParams(query);

        expect(params.get("view"))
            .toBe("ELIGIBLE");

        expect(params.get("minCgpa"))
            .toBe("8.5");
    });


    // TEST 3

    it("preserves false Boolean values", () => {

        const query = buildStudentQuery({

            placed: false,

            eligible: false
        });

        const params =
            new URLSearchParams(query);

        expect(params.get("placed"))
            .toBe("false");

        expect(params.get("eligible"))
            .toBe("false");
    });


    // TEST 4

    it("preserves zero CGPA", () => {

        const query = buildStudentQuery({

            minCgpa: 0
        });

        expect(

            new URLSearchParams(query)
                .get("minCgpa")

        ).toBe("0");
    });


    // TEST 5

    it("omits null, undefined and empty filters", () => {

        const query = buildStudentQuery({

            search: "",

            domainId: null,

            specialisationId: undefined,

            view: "ALL"
        });

        expect(query).toBe("view=ALL");
    });


    // TEST 6

    it("correctly encodes search text", () => {

        const query = buildStudentQuery({

            search: "Theory & Systems"
        });

        expect(

            new URLSearchParams(query)
                .get("search")

        ).toBe("Theory & Systems");
    });


    // TEST 7

    it("ignores unsupported query parameters", () => {

        const query = buildStudentQuery({

            view: "ALL",

            unknownFilter: "value"
        });

        expect(query).toBe("view=ALL");
    });

});
