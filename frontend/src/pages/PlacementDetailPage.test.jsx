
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

import {
    MemoryRouter,
    Routes,
    Route
} from "react-router-dom";

import PlacementDetailPage from
    "./PlacementDetailPage.jsx";

import {
    getPlacementDetails,
    getPlacementStudents,
    getDomains,
    getSpecialisations
} from "../api/placementApi.js";

import {

    PLACEMENT_DETAIL

} from "../test/placementFixtures.js";


const { handleAuthError } = vi.hoisted(() => ({

    handleAuthError: vi.fn()
}));


vi.mock("../hooks/useAuth.js", () => ({

    default: () => ({
        handleAuthError
    })
}));


vi.mock("../api/placementApi.js", () => ({

    getPlacementDetails: vi.fn(),

    getPlacementStudents: vi.fn(),

    getDomains: vi.fn(),

    getSpecialisations: vi.fn(),

    getStudentDetails: vi.fn(),

    getStudentCv: vi.fn(),

    selectStudent: vi.fn()
}));

function renderDetails(placementId) {

    return render(

        <MemoryRouter

            initialEntries={[
                `/placements/${placementId}`
            ]}

        >

            <Routes>

                <Route

                    path="/placements/:placementId"

                    element={<PlacementDetailPage />}

                />

            </Routes>

        </MemoryRouter>
    );
}


describe("PlacementDetailPage", () => {

    beforeEach(() => {

    vi.resetAllMocks();

    getPlacementStudents.mockResolvedValue([]);

    getDomains.mockResolvedValue([]);

    getSpecialisations.mockResolvedValue([]);
});

    // TEST 1

    it("displays offer details and eligibility criteria", async () => {

        getPlacementDetails.mockResolvedValue(
            PLACEMENT_DETAIL
        );


        renderDetails("101");


        expect(

            await screen.findByRole("heading", {

                name: "Network Engineer"
            })

        ).toBeInTheDocument();


        expect(

            screen.getByText("Theory & Systems")

        ).toBeInTheDocument();


        expect(

            screen.getByText("M.Tech CSE — 2025")

        ).toBeInTheDocument();


        expect(

            screen.getByText("8.00")

        ).toBeInTheDocument();


        expect(getPlacementDetails)

            .toHaveBeenCalledWith(

                "101",

                expect.any(AbortSignal)
            );
    });


    // TEST 2

    it("displays a not-found message for missing offers", async () => {

        getPlacementDetails.mockRejectedValue({

            status: 404,

            errorCode: "PLACEMENT_NOT_FOUND",

            message: "Placement was not found"
        });


        renderDetails("9999");


        expect(

            await screen.findByRole("heading", {

                name: "Placement not found"
            })

        ).toBeInTheDocument();
    });


    // TEST 3

    it("rejects invalid identifiers without calling the API", () => {

        renderDetails("abc");


        expect(

            screen.getByRole("heading", {

                name: "Invalid placement ID"
            })

        ).toBeInTheDocument();


        expect(getPlacementDetails)

            .not.toHaveBeenCalled();
    });

});
