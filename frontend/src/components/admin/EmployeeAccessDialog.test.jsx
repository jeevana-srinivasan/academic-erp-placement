
import {
    describe,
    it,
    expect,
    beforeEach,
    vi
} from "vitest";

import {
    render,
    screen,
    waitFor
} from "@testing-library/react";

import userEvent from "@testing-library/user-event";

import EmployeeAccessDialog from
    "./EmployeeAccessDialog.jsx";

import {
    updateEmployeeAccess
} from "../../api/employeeApi.js";

import {
    ADMIN_EMPLOYEE,
    OUTREACH_EMPLOYEE,
    EMPLOYEES
} from "../../test/employeeFixtures.js";


const { handleAuthError } = vi.hoisted(() => ({
    handleAuthError: vi.fn()
}));


vi.mock("../../hooks/useAuth.js", () => ({

    default: () => ({
        user: { employeeId: 1, role: "ADMIN" },
        handleAuthError
    })
}));


vi.mock("../../api/employeeApi.js", () => ({

    updateEmployeeAccess: vi.fn()
}));


vi.mock("../common/Modal.jsx", () => ({

    default: function TestModal({
        title,
        children
    }) {

        return (

            <section
                role="dialog"
                aria-label={title}
            >
                <h2>{title}</h2>
                {children}
            </section>
        );
    }
}));


function renderDialog(employee = OUTREACH_EMPLOYEE) {

    const onUpdated = vi.fn();

    const onClose = vi.fn();

    const onRefresh = vi.fn();


    render(

        <EmployeeAccessDialog
            employee={employee}
            onUpdated={onUpdated}
            onClose={onClose}
            onRefresh={onRefresh}
        />
    );


    return {
        onUpdated,
        onClose,
        onRefresh
    };
}


describe("EmployeeAccessDialog", () => {

    beforeEach(() => {

        vi.resetAllMocks();

        handleAuthError.mockReturnValue(false);
    });


    // TEST 1

    it("disables access only after explicit confirmation", async () => {

        const updated = {
            ...OUTREACH_EMPLOYEE,
            accessEnabled: false
        };

        updateEmployeeAccess.mockResolvedValue(updated);

        const { onUpdated } = renderDialog();

        const user = userEvent.setup();


        expect(
            updateEmployeeAccess
        ).not.toHaveBeenCalled();


        await user.click(

            screen.getByRole("button", {
                name: "Confirm disable"
            })
        );


        expect(
            updateEmployeeAccess
        ).toHaveBeenCalledWith(2, false);


        await waitFor(() => {

            expect(
                onUpdated
            ).toHaveBeenCalledWith(updated);
        });
    });


    // TEST 2

    it("requires a refresh following an access conflict", async () => {

        updateEmployeeAccess.mockRejectedValue({

            status: 409,

            errorCode: "INVALID_EMPLOYEE_ACCESS",

            message: "Employee access cannot be changed."
        });


        const {
            onUpdated,
            onRefresh
        } = renderDialog(EMPLOYEES[2]);


        const user = userEvent.setup();


        await user.click(

            screen.getByRole("button", {
                name: "Confirm enable"
            })
        );


        expect(
            await screen.findByRole("alert")
        ).toHaveTextContent(
            "Employee access cannot be changed."
        );


        expect(

            screen.getByRole("button", {
                name: "Confirm enable"
            })

        ).toBeDisabled();


        expect(
            onUpdated
        ).not.toHaveBeenCalled();


        await user.click(

            screen.getByRole("button", {
                name: "Refresh employee records"
            })
        );


        expect(
            onRefresh
        ).toHaveBeenCalledTimes(1);
    });


    // TEST 3

    it("prevents the administrator from disabling their own account", () => {

        renderDialog(ADMIN_EMPLOYEE);


        expect(

            screen.getByRole("button", {
                name: "Confirm disable"
            })

        ).toBeDisabled();


        expect(
            updateEmployeeAccess
        ).not.toHaveBeenCalled();
    });

    // TEST 4

it("requires employee refresh after an uncertain access update", async () => {

    updateEmployeeAccess.mockRejectedValue({
        status: 0,
        errorCode: "NETWORK_ERROR",
        message: "Connection failed"
    });


    const {
        onUpdated,
        onRefresh
    } = renderDialog();

    const user = userEvent.setup();


    await user.click(
        screen.getByRole("button", {
            name: "Confirm disable"
        })
    );


    expect(
        await screen.findByRole("alert")
    ).toHaveTextContent(
        "The access change could not be confirmed"
    );


    expect(
        screen.getByRole("button", {
            name: "Confirm disable"
        })
    ).toBeDisabled();


    expect(onUpdated)
        .not.toHaveBeenCalled();


    await user.click(
        screen.getByRole("button", {
            name: "Refresh employee records"
        })
    );


    expect(onRefresh)
        .toHaveBeenCalledTimes(1);

    expect(updateEmployeeAccess)
        .toHaveBeenCalledTimes(1);
});


// TEST 5

it("prevents repeated access updates while a request is pending", async () => {

    let resolveUpdate;


    updateEmployeeAccess.mockImplementation(
        () => new Promise(resolve => {
            resolveUpdate = resolve;
        })
    );


    const { onUpdated } = renderDialog();

    const user = userEvent.setup();


    await user.click(
        screen.getByRole("button", {
            name: "Confirm disable"
        })
    );


    const pendingButton = screen.getByRole("button", {
        name: "Updating..."
    });


    expect(pendingButton).toBeDisabled();


    expect(
        screen.getByRole("button", {
            name: "Cancel"
        })
    ).toBeDisabled();


    await user.click(pendingButton);


    expect(updateEmployeeAccess)
        .toHaveBeenCalledTimes(1);


    const updatedEmployee = {
        ...OUTREACH_EMPLOYEE,
        accessEnabled: false
    };


    resolveUpdate(updatedEmployee);


    await waitFor(() => {

        expect(onUpdated)
            .toHaveBeenCalledWith(updatedEmployee);
    });


    expect(updateEmployeeAccess)
        .toHaveBeenCalledTimes(1);
    });

});
