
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

import userEvent from
    "@testing-library/user-event";

import { MemoryRouter } from "react-router-dom";

import PlacementDashboardPage from
    "./PlacementDashboardPage.jsx";

import {

    getPlacements

} from "../api/placementApi.js";

import {

    PLACEMENTS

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

    getPlacements: vi.fn()
}));


function renderDashboard() {

    return render(

        <MemoryRouter>

            <PlacementDashboardPage />

        </MemoryRouter>
    );
}


describe("PlacementDashboardPage", () => {

    beforeEach(() => {

        vi.resetAllMocks();
    });


    // TEST 1

    it("displays placement cards and details links", async () => {

        getPlacements.mockResolvedValue(PLACEMENTS);

        renderDashboard();


        expect(

            await screen.findByRole("heading", {

                name: "Cisco"
            })

        ).toBeInTheDocument();


        expect(

            screen.getByRole("heading", {

                name: "IBM"
            })

        ).toBeInTheDocument();


        expect(

            screen.getByRole("link", {

                name: "View details for Cisco Network Engineer"
            })

        ).toHaveAttribute(

            "href",

            "/placements/101"
        );
    });


    // TEST 2

    it("filters offers by search text", async () => {

        getPlacements.mockResolvedValue(PLACEMENTS);

        renderDashboard();

        await screen.findByRole("heading", {

            name: "Cisco"
        });


        await userEvent.type(

            screen.getByLabelText("Search offers"),

            "network"
        );


        expect(

            screen.getByRole("heading", {

                name: "Cisco"
            })

        ).toBeInTheDocument();


        expect(

            screen.queryByRole("heading", {

                name: "IBM"
            })

        ).not.toBeInTheDocument();
    });


    // TEST 3

    it("filters by intake availability", async () => {

        getPlacements.mockResolvedValue(PLACEMENTS);

        renderDashboard();


        await screen.findByRole("heading", {

            name: "Cisco"
        });


        await userEvent.selectOptions(

            screen.getByLabelText("Availability"),

            "FULL"
        );


        expect(

            screen.getByRole("heading", {

                name: "IBM"
            })

        ).toBeInTheDocument();


        expect(

            screen.queryByRole("heading", {

                name: "Cisco"
            })

        ).not.toBeInTheDocument();
    });


    // TEST 4

    it("recovers from a failed API request", async () => {

        getPlacements

            .mockRejectedValueOnce(
                new Error("Server unavailable")
            )

            .mockResolvedValueOnce(PLACEMENTS);


        renderDashboard();


        expect(

            await screen.findByRole("heading", {

                name: "Unable to load placement offers"
            })

        ).toBeInTheDocument();


        await userEvent.click(

            screen.getByRole("button", {

                name: "Try again"
            })
        );


        expect(

            await screen.findByRole("heading", {

                name: "Cisco"
            })

        ).toBeInTheDocument();
    });

});
