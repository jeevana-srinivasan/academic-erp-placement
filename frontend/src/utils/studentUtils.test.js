import {
    describe,
    it,
    expect
} from "vitest";

import {
    DEFAULT_STUDENT_FILTERS,
    validateStudentFilters,
    normalizeStudentFilters,
    getApplicationLabel,
    getApplicationTone
} from "./studentUtils.js";


describe("student utilities", () => {

    it("accepts valid academic filters including zero", () => {

        expect(

            validateStudentFilters({
                ...DEFAULT_STUDENT_FILTERS,
                minCgpa: "0",
                maxCgpa: "9.50",
                graduationYear: "2026"
            })

        ).toEqual({});
    });


    it("rejects CGPA outside the valid range", () => {

        const errors = validateStudentFilters({
            ...DEFAULT_STUDENT_FILTERS,
            minCgpa: "-1",
            maxCgpa: "11"
        });

        expect(errors.minCgpa).toBeDefined();

        expect(errors.maxCgpa).toBeDefined();
    });


    it("rejects a reversed CGPA range", () => {

        const errors = validateStudentFilters({
            ...DEFAULT_STUDENT_FILTERS,
            minCgpa: "9",
            maxCgpa: "8"
        });

        expect(errors.maxCgpa).toBeDefined();
    });


    it("normalizes search without discarding false or zero", () => {

        const result = normalizeStudentFilters({
            ...DEFAULT_STUDENT_FILTERS,
            search: "  Rahul  ",
            minCgpa: "0",
            placed: "false"
        });

        expect(result.search).toBe("Rahul");

        expect(result.minCgpa).toBe("0");

        expect(result.placed).toBe("false");
    });


    it("formats application statuses", () => {

        expect(getApplicationLabel("APPLIED"))
            .toBe("Applied");

        expect(getApplicationLabel("SELECTED"))
            .toBe("Selected");

        expect(getApplicationLabel("NOT_APPLIED"))
            .toBe("Not applied");

        expect(getApplicationLabel(null))
            .toBe("Not applied");

        expect(getApplicationTone("SELECTED"))
            .toBe("success");
    });

});