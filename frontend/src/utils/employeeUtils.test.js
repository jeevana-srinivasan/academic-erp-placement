import {
    describe,
    it,
    expect
} from "vitest";

import {
    calculateEmployeeStatistics,
    filterEmployees,
    getAccessRestriction
} from "./employeeUtils.js";

import {
    EMPLOYEES
} from "../test/employeeFixtures.js";


describe("employee utilities", () => {

    it("calculates employee access statistics", () => {

        expect(
            calculateEmployeeStatistics(EMPLOYEES)
        ).toEqual({

            total: 5,

            enabled: 3,

            disabled: 2,

            admins: 1
        });
    });


    it("combines search, role and access filters", () => {

        const result = filterEmployees(
            EMPLOYEES,
            {
                search: "  OUTREACH ",
                access: "DISABLED",
                role: "USER"
            }
        );

        expect(
            result.map(employee => employee.employeeId)
        ).toEqual([3]);

        expect(
            EMPLOYEES.map(employee => employee.employeeId)
        ).toEqual([1, 2, 3, 4, 5]);
    });


    it("prevents self-disable and unauthorized enable operations", () => {

        expect(
            getAccessRestriction(EMPLOYEES[0], 1)
        ).toContain("cannot disable your own account");

        expect(
            getAccessRestriction(EMPLOYEES[3], 1)
        ).toContain("Only authorized Outreach users");

        expect(
            getAccessRestriction(EMPLOYEES[1], 1)
        ).toBe("");

        expect(
            getAccessRestriction(EMPLOYEES[2], 1)
        ).toBe("");
    });

});