
import {
    describe,
    it,
    expect,
    beforeEach,
    beforeAll,
    afterAll,
    vi
} from "vitest";

import {
    render,
    screen,
    waitFor
} from "@testing-library/react";

import userEvent from "@testing-library/user-event";

import SelectionDialog from "./SelectionDialog.jsx";

import {
    selectStudent
} from "../../api/placementApi.js";

import {
    SELECTABLE_STUDENT
} from "../../test/studentFixtures.js";

import {
    PLACEMENT_DETAIL
} from "../../test/placementFixtures.js";


const { handleAuthError } = vi.hoisted(() => ({

    handleAuthError: vi.fn()
}));


vi.mock("../../hooks/useAuth.js", () => ({

    default: () => ({
        handleAuthError
    })
}));


vi.mock("../../api/placementApi.js", () => ({

    selectStudent: vi.fn()
}));


// Simulate opening and closing the native dialog.
// Actual modal behaviour is tested in Firefox.

const originalShowModal = Object.getOwnPropertyDescriptor(
    HTMLDialogElement.prototype,
    "showModal"
);

const originalClose = Object.getOwnPropertyDescriptor(
    HTMLDialogElement.prototype,
    "close"
);


beforeAll(() => {

    Object.defineProperty(
        HTMLDialogElement.prototype,
        "showModal",
        {
            configurable: true,
            value: function () {
                this.setAttribute("open", "");
            }
        }
    );

    Object.defineProperty(
        HTMLDialogElement.prototype,
        "close",
        {
            configurable: true,
            value: function () {
                this.removeAttribute("open");
            }
        }
    );
});


afterAll(() => {

    if (originalShowModal) {

        Object.defineProperty(
            HTMLDialogElement.prototype,
            "showModal",
            originalShowModal
        );

    } else {

        delete HTMLDialogElement.prototype.showModal;
    }


    if (originalClose) {

        Object.defineProperty(
            HTMLDialogElement.prototype,
            "close",
            originalClose
        );

    } else {

        delete HTMLDialogElement.prototype.close;
    }
});


function renderSelection({
    onSelected = vi.fn(),
    onClose = vi.fn(),
    onRefresh = vi.fn(),
    student = SELECTABLE_STUDENT
} = {}) {

    render(

        <SelectionDialog
            placement={PLACEMENT_DETAIL}
            student={student}
            onClose={onClose}
            onSelected={onSelected}
            onRefresh={onRefresh}
        />
    );

    return {
        onSelected,
        onClose,
        onRefresh
    };
}


describe("SelectionDialog", () => {

    beforeEach(() => {

        vi.resetAllMocks();

        handleAuthError.mockReturnValue(false);
    });


    it("submits selection and reports the successful result", async () => {

        const result = {
            studentId: 1,
            applicationStatus: "SELECTED",
            remainingIntake: 2,
            otherApplicationsUpdated: 2,
            message: "Student selected successfully"
        };

        selectStudent.mockResolvedValue(result);

        const { onSelected } = renderSelection();

        const user = userEvent.setup();


        expect(selectStudent).not.toHaveBeenCalled();


        await user.type(

            screen.getByLabelText("Comments (optional)"),

            "Selected for the offer"
        );


        await user.click(

            screen.getByRole("button", {
                name: "Confirm selection"
            })
        );


        expect(selectStudent).toHaveBeenCalledWith(

            101,

            1,

            "Selected for the offer"
        );


        await waitFor(() => {

            expect(onSelected).toHaveBeenCalledWith(result);
        });

        expect(selectStudent).toHaveBeenCalledTimes(1);
    });


    it("requires a refresh after a selection conflict", async () => {

        selectStudent.mockRejectedValue({

            status: 409,

            errorCode: "PLACEMENT_INTAKE_FULL",

            message: "Placement intake is full"
        });


        const {
            onSelected,
            onRefresh
        } = renderSelection();

        const user = userEvent.setup();


        await user.click(

            screen.getByRole("button", {
                name: "Confirm selection"
            })
        );


        expect(

            await screen.findByRole("alert")

        ).toHaveTextContent("Placement intake is full");


        expect(

            screen.getByRole("button", {
                name: "Confirm selection"
            })

        ).toBeDisabled();

        expect(onSelected).not.toHaveBeenCalled();


        await user.click(

            screen.getByRole("button", {
                name: "Refresh placement data"
            })
        );

        expect(onRefresh).toHaveBeenCalledTimes(1);
    });


    it("prevents submission for a non-selectable student", () => {

        renderSelection({

            student: {
                ...SELECTABLE_STUDENT,
                selectable: false
            }
        });


        expect(

            screen.getByRole("button", {
                name: "Confirm selection"
            })

        ).toBeDisabled();

        expect(selectStudent).not.toHaveBeenCalled();
    });

    // TEST 4

it("requires a refresh after an uncertain network failure", async () => {

    selectStudent.mockRejectedValue({
        status: 0,
        errorCode: "NETWORK_ERROR",
        message: "Connection failed"
    });


    const {
        onSelected,
        onRefresh
    } = renderSelection();

    const user = userEvent.setup();


    await user.click(
        screen.getByRole("button", {
            name: "Confirm selection"
        })
    );


    expect(
        await screen.findByRole("alert")
    ).toHaveTextContent(
        "The selection could not be confirmed"
    );


    expect(
        screen.getByRole("button", {
            name: "Confirm selection"
        })
    ).toBeDisabled();


    expect(onSelected)
        .not.toHaveBeenCalled();

    expect(selectStudent)
        .toHaveBeenCalledTimes(1);


    await user.click(
        screen.getByRole("button", {
            name: "Refresh placement data"
        })
    );


    expect(onRefresh)
        .toHaveBeenCalledTimes(1);

    expect(selectStudent)
        .toHaveBeenCalledTimes(1);
});


// TEST 5

it("prevents repeated submissions while selection is pending", async () => {

    let resolveSelection;


    selectStudent.mockImplementation(
        () => new Promise(resolve => {
            resolveSelection = resolve;
        })
    );


    const { onSelected } = renderSelection();

    const user = userEvent.setup();


    await user.click(
        screen.getByRole("button", {
            name: "Confirm selection"
        })
    );


    const pendingButton = screen.getByRole("button", {
        name: "Selecting..."
    });


    expect(pendingButton).toBeDisabled();


    expect(
        screen.getByRole("button", {
            name: "Cancel"
        })
    ).toBeDisabled();


    await user.click(pendingButton);


    expect(selectStudent)
        .toHaveBeenCalledTimes(1);


    const result = {
        studentId: 1,
        applicationStatus: "SELECTED",
        remainingIntake: 2,
        message: "Student selected successfully"
    };


    resolveSelection(result);


    await waitFor(() => {

        expect(onSelected)
            .toHaveBeenCalledWith(result);
    });


    expect(selectStudent)
        .toHaveBeenCalledTimes(1);
    });

});
