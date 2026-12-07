
import {
    describe,
    it,
    expect,
    beforeEach,
    afterEach,
    vi
} from "vitest";

import {
    render,
    screen,
    waitFor,
    cleanup
} from "@testing-library/react";

import userEvent from "@testing-library/user-event";

import CvDialog from "./CvDialog.jsx";

import {
    getStudentCv
} from "../../api/placementApi.js";

import {
    SELECTABLE_STUDENT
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
    getStudentCv: vi.fn()
}));


vi.mock("../common/Modal.jsx", () => ({
    default: function TestModal({
        title,
        children
    }) {
        return (
            <section role="dialog" aria-label={title}>
                <h2>{title}</h2>
                {children}
            </section>
        );
    }
}));


const STUDENT = {
    ...SELECTABLE_STUDENT,
    cvAvailable: true
};


const PDF = new Blob(
    ["%PDF-1.4\nSynthetic test PDF"],
    { type: "application/pdf" }
);


const OBJECT_URL = "blob:http://localhost/test-cv";


const createObjectURL = vi.fn();

const revokeObjectURL = vi.fn();


function renderCv() {

    return render(
        <CvDialog
            placementId={101}
            student={STUDENT}
            onClose={vi.fn()}
        />
    );
}


describe("CvDialog", () => {

    beforeEach(() => {

        vi.resetAllMocks();

        createObjectURL.mockReturnValue(
            OBJECT_URL
        );


        // jsdom may not implement the browser's
        // object URL functions.

        const OriginalURL = globalThis.URL;

        class TestURL extends OriginalURL {}

        TestURL.createObjectURL =
            createObjectURL;

        TestURL.revokeObjectURL =
            revokeObjectURL;

        vi.stubGlobal("URL", TestURL);
    });


    afterEach(() => {

        // Unmount components before restoring URL.

        cleanup();

        vi.unstubAllGlobals();
    });


    // TEST 1

    it("creates a PDF preview and releases its object URL on unmount", async () => {

        getStudentCv.mockResolvedValue(PDF);


        const { unmount } = renderCv();


        const frame = await screen.findByTitle(
            "CV of Ananya Rao"
        );


        await waitFor(() => {

            expect(frame).toHaveAttribute(
                "src",
                OBJECT_URL
            );
        });


        expect(
            screen.getByRole("link", {
                name: "Open CV of Ananya Rao in a new tab"
            })
        ).toHaveAttribute(
            "href",
            OBJECT_URL
        );


        expect(createObjectURL)
            .toHaveBeenCalledWith(PDF);


        expect(getStudentCv)
            .toHaveBeenCalledWith(
                101,
                1,
                expect.any(AbortSignal)
            );


        unmount();


        expect(revokeObjectURL)
            .toHaveBeenCalledWith(OBJECT_URL);

        expect(revokeObjectURL)
            .toHaveBeenCalledTimes(1);
    });


    // TEST 2

    it("displays an unavailable message for a missing CV", async () => {

        getStudentCv.mockRejectedValue({
            status: 404,
            errorCode: "CV_NOT_FOUND",
            message: "CV is not available."
        });


        renderCv();


        expect(
            await screen.findByRole("heading", {
                name: "CV unavailable"
            })
        ).toBeInTheDocument();


        expect(
            screen.queryByRole("button", {
                name: "Try again"
            })
        ).not.toBeInTheDocument();


        expect(createObjectURL)
            .not.toHaveBeenCalled();
    });


    // TEST 3

    it("supports retry after a temporary CV retrieval failure", async () => {

        getStudentCv

            .mockRejectedValueOnce({
                status: 503,
                message: "File storage unavailable."
            })

            .mockResolvedValueOnce(PDF);


        renderCv();

        const user = userEvent.setup();


        expect(
            await screen.findByRole("heading", {
                name: "Unable to retrieve CV"
            })
        ).toBeInTheDocument();


        await user.click(
            screen.getByRole("button", {
                name: "Try again"
            })
        );


        const frame = await screen.findByTitle(
            "CV of Ananya Rao"
        );


        await waitFor(() => {

            expect(frame).toHaveAttribute(
                "src",
                OBJECT_URL
            );
        });


        expect(getStudentCv)
            .toHaveBeenCalledTimes(2);
    });

});
