import {
    describe,
    it,
    expect,
    vi
} from "vitest";

import {
    render,
    screen
} from "@testing-library/react";

import userEvent from "@testing-library/user-event";

import EmployeeTable from "./EmployeeTable.jsx";

import {
    EMPLOYEES
} from "../../test/employeeFixtures.js";


describe("EmployeeTable", () => {

    it("displays records and enforces access-button restrictions", () => {

        render(

            <EmployeeTable
                employees={EMPLOYEES}
                currentEmployeeId={1}
                onToggleAccess={vi.fn()}
            />
        );


        expect(
            screen.getByText("Portal Admin")
        ).toBeInTheDocument();


        expect(

            screen.getByRole("button", {
                name: "Disable access for Portal Admin"
            })

        ).toBeDisabled();


        expect(

            screen.getByRole("button", {
                name: "Enable access for Arjun Rao"
            })

        ).toBeDisabled();


        expect(

            screen.getByRole("button", {
                name: "Disable access for Outreach Employee"
            })

        ).toBeEnabled();


        expect(

            screen.getByRole("button", {
                name: "Enable access for Meera Sharma"
            })

        ).toBeEnabled();
    });


    it("passes the correct employee to the access-change action", async () => {

        const onToggleAccess = vi.fn();

        const user = userEvent.setup();


        render(

            <EmployeeTable
                employees={EMPLOYEES}
                currentEmployeeId={1}
                onToggleAccess={onToggleAccess}
            />
        );


        await user.click(

            screen.getByRole("button", {
                name: "Enable access for Meera Sharma"
            })
        );


        expect(
            onToggleAccess
        ).toHaveBeenCalledWith(EMPLOYEES[2]);

        expect(
            onToggleAccess
        ).toHaveBeenCalledTimes(1);
    });

});