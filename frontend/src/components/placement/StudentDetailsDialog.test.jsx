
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

import StudentDetailsDialog from "./StudentDetailsDialog.jsx";

import {
    getStudentDetails
} from "../../api/placementApi.js";

import {
    SELECTABLE_STUDENT,
    INELIGIBLE_STUDENT
} from "../../test/studentFixtures.js";


const { handleAuthError } = vi.hoisted(() => ({
    handleAuthError: vi.fn()
}));


vi.mock("../../hooks/useAuth.js", () => ({
    default: () => ({
        handleAuthError
    })
}));


vi.mock("../../api/placementApi.js", () => ({
    getStudentDetails: vi.fn()
}));


vi.mock("../common/Modal.jsx", () => ({
    default: function TestModal({
        title,
        children,
        onClose
    }) {
        return (
            <section role="dialog" aria-label={title}>
                <h2>{title}</h2>

                <button onClick={onClose}>
                    Close dialog
                </button>

                {children}
            </section>
        );
    }
}));


const STUDENT_DETAIL = {
    ...SELECTABLE_STUDENT,

    placementId: 101,

    applicationDate: "2026-11-15",

    about: "Interested in computer networking.",

    comments: "Application received.",

    cvAvailable: true
};


function renderDialog(studentId = 1) {

    const onClose = vi.fn();

    const onViewCv = vi.fn();

    const onSelect = vi.fn();


    render(
        <StudentDetailsDialog
            placementId={101}
            studentId={studentId}
            onClose={onClose}
            onViewCv={onViewCv}
            onSelect={onSelect}
        />
    );

    return {
        onClose,
        onViewCv,
        onSelect
    };
}


describe("StudentDetailsDialog", () => {

    beforeEach(() => {
        vi.resetAllMocks();
    });


    // TEST 1

    it("retrieves and displays student details", async () => {

        getStudentDetails.mockResolvedValue(
            STUDENT_DETAIL
        );

        const {
            onViewCv,
            onSelect,
            onClose
        } = renderDialog();

        const user = userEvent.setup();


        expect(
            await screen.findByRole("heading", {
                name: "Ananya Rao"
            })
        ).toBeInTheDocument();


        expect(
            screen.getByText("DEMO001")
        ).toBeInTheDocument();

        expect(
            screen.getByText("9.20")
        ).toBeInTheDocument();

        expect(
            screen.getByText("2026-11-15")
        ).toBeInTheDocument();

        expect(
            screen.getByText(
                "Interested in computer networking."
            )
        ).toBeInTheDocument();


        expect(getStudentDetails)
            .toHaveBeenCalledWith(
                101,
                1,
                expect.any(AbortSignal)
            );


        await user.click(
            screen.getByRole("button", {
                name: "View CV"
            })
        );

        expect(onViewCv)
            .toHaveBeenCalledWith(STUDENT_DETAIL);


        await user.click(
            screen.getByRole("button", {
                name: "Select student"
            })
        );

        expect(onSelect)
            .toHaveBeenCalledWith(STUDENT_DETAIL);


        await user.click(
            screen.getByRole("button", {
                name: "Close dialog"
            })
        );

        expect(onClose)
            .toHaveBeenCalledTimes(1);
    });


    // TEST 2

    it("displays eligibility reasons and prevents invalid selection", async () => {

        getStudentDetails.mockResolvedValue(
            INELIGIBLE_STUDENT
        );

        renderDialog(4);


        expect(
            await screen.findByRole("heading", {
                name: "Arjun Das"
            })
        ).toBeInTheDocument();


        expect(
            screen.getByText(
                "CGPA is below the minimum requirement"
            )
        ).toBeInTheDocument();


        expect(
            screen.getByText(
                "Student is not academically eligible"
            )
        ).toBeInTheDocument();


        expect(
            screen.getByRole("button", {
                name: "Select student"
            })
        ).toBeDisabled();


        expect(
            screen.getByRole("button", {
                name: "View CV"
            })
        ).toBeDisabled();
    });


    // TEST 3

    it("recovers from a failed student-details request", async () => {

        getStudentDetails

            .mockRejectedValueOnce(
                new Error("Service unavailable")
            )

            .mockResolvedValueOnce(STUDENT_DETAIL);


        renderDialog();

        const user = userEvent.setup();


        expect(
            await screen.findByRole("heading", {
                name: "Unable to load student details"
            })
        ).toBeInTheDocument();


        await user.click(
            screen.getByRole("button", {
                name: "Try again"
            })
        );


        expect(
            await screen.findByRole("heading", {
                name: "Ananya Rao"
            })
        ).toBeInTheDocument();

        expect(getStudentDetails)
            .toHaveBeenCalledTimes(2);
    });

});
