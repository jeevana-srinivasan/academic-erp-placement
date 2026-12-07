
import {
    describe,
    it,
    expect,
    beforeEach,
    vi
} from "vitest";

import {
    render,
    screen
} from "@testing-library/react";

import userEvent from "@testing-library/user-event";

import EmployeeManagementPage from
    "./EmployeeManagementPage.jsx";

import {
    getEmployees
} from "../api/employeeApi.js";

import {
    EMPLOYEES
} from "../test/employeeFixtures.js";


const { handleAuthError } = vi.hoisted(() => ({
    handleAuthError: vi.fn()
}));


vi.mock("../hooks/useAuth.js", () => ({

    default: () => ({
        user: { employeeId: 1, role: "ADMIN" },
        handleAuthError
    })
}));


vi.mock("../api/employeeApi.js", () => ({

    getEmployees: vi.fn(),

    updateEmployeeAccess: vi.fn()
}));


describe("EmployeeManagementPage", () => {

    beforeEach(() => {

        vi.resetAllMocks();
    });


    // TEST 1

    it("loads the employee-management page and records", async () => {

        getEmployees.mockResolvedValue(EMPLOYEES);


        render(<EmployeeManagementPage />);


        expect(

            await screen.findByText("Portal Admin")

        ).toBeInTheDocument();


        expect(

            screen.getByText("Showing 5 of 5 employees")

        ).toBeInTheDocument();


        expect(

            screen.getByText("Meera Sharma")

        ).toBeInTheDocument();
    });


    // TEST 2

    it("filters employee records without another API request", async () => {

        getEmployees.mockResolvedValue(EMPLOYEES);

        const user = userEvent.setup();


        render(<EmployeeManagementPage />);


        await screen.findByText("Portal Admin");


        await user.selectOptions(

            screen.getByLabelText("Access status"),

            "DISABLED"
        );


        expect(

            screen.getByText("Showing 2 of 5 employees")

        ).toBeInTheDocument();


        expect(

            screen.getByText("Meera Sharma")

        ).toBeInTheDocument();


        expect(

            screen.queryByText("Portal Admin")

        ).not.toBeInTheDocument();


        expect(
            getEmployees
        ).toHaveBeenCalledTimes(1);
    });


    // TEST 3

    it("recovers after employee-list retrieval fails", async () => {

        getEmployees

            .mockRejectedValueOnce(
                new Error("Service unavailable")
            )

            .mockResolvedValueOnce(EMPLOYEES);


        const user = userEvent.setup();


        render(<EmployeeManagementPage />);


        expect(

            await screen.findByRole("heading", {
                name: "Unable to load employee records"
            })

        ).toBeInTheDocument();


        await user.click(

            screen.getByRole("button", {
                name: "Try again"
            })
        );


        expect(

            await screen.findByText("Portal Admin")

        ).toBeInTheDocument();
    });

});
