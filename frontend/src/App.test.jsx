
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

import AuthProvider from
    "./context/AuthProvider.jsx";

import App from "./App.jsx";

import {
    getCurrentUser,
    logout
} from "./api/authApi.js";

import {
    getPlacements,
    getPlacementDetails
} from "./api/placementApi.js";

import {
    getEmployees
} from "./api/employeeApi.js";


vi.mock("./api/authApi.js", () => ({

    GOOGLE_LOGIN_URL:
        "http://localhost:8080/oauth2/authorization/google",

    getCurrentUser: vi.fn(),

    logout: vi.fn()
}));

vi.mock("./api/placementApi.js", () => ({

    getPlacements: vi.fn(),

    getPlacementDetails: vi.fn(),

    getPlacementStudents: vi.fn(),

    getDomains: vi.fn(),

    getSpecialisations: vi.fn(),

    getStudentDetails: vi.fn(),

    getStudentCv: vi.fn(),

    selectStudent: vi.fn()
}));

vi.mock("./api/employeeApi.js", () => ({

    getEmployees: vi.fn(),

    updateEmployeeAccess: vi.fn()
}));


const ADMIN = {

    employeeId: 1,

    firstName: "Portal",

    lastName: "Admin",

    fullName: "Portal Admin",

    departmentName: "Administration",

    role: "ADMIN"
};


const USER = {

    employeeId: 2,

    firstName: "Outreach",

    lastName: "Employee",

    fullName: "Outreach Employee",

    departmentName: "Outreach",

    role: "USER"
};


function renderApp(route) {

    return render(

        <MemoryRouter initialEntries={[route]}>

            <AuthProvider>

                <App />

            </AuthProvider>

        </MemoryRouter>
    );
}


describe("application routes", () => {

    beforeEach(() => {

        vi.resetAllMocks();
        
        getEmployees.mockResolvedValue([]);

        getPlacements.mockResolvedValue([]);

        getPlacementDetails.mockResolvedValue({

            placementId: 101,

            organisationName: "Cisco",

            profile: "Network Engineer",

            minimumGrade: 8,

            intake: 3,

            selectedCount: 0,

            remainingIntake: 3,

            eligibleCount: 6,

            applicantCount: 10,

            intakeFull: false,

            allowedDomains: [],

            allowedSpecialisations: []
        });
    });

    // TEST 1

    it("redirects unauthenticated users to login", async () => {

        getCurrentUser.mockRejectedValue({

            status: 401,

            errorCode: "AUTHENTICATION_REQUIRED"
        });

        renderApp("/placements");

        expect(

            await screen.findByRole("heading", {

                name: "Welcome back"
            })

        ).toBeInTheDocument();


        expect(

            screen.getByRole("link", {

                name: "Sign in with Google"
            })

        ).toHaveAttribute(

            "href",

            "http://localhost:8080/oauth2/authorization/google"
        );
    });


    // TEST 2

    it("displays the placement dashboard for an Admin", async () => {

        getCurrentUser.mockResolvedValue(ADMIN);

        renderApp("/placements");

        expect(

            await screen.findByRole("heading", {

                name: "Placement Dashboard"
            })

        ).toBeInTheDocument();

        expect(

            screen.getByRole("link", {

                name: "Employees"
            })

        ).toBeInTheDocument();
    });


    // TEST 3

    it("hides Admin navigation for a Normal User", async () => {

        getCurrentUser.mockResolvedValue(USER);

        renderApp("/placements");

        await screen.findByRole("heading", {

            name: "Placement Dashboard"
        });

        expect(

            screen.queryByRole("link", {

                name: "Employees"
            })

        ).not.toBeInTheDocument();
    });


    // TEST 4

    it("blocks Normal Users from Admin routes", async () => {

        getCurrentUser.mockResolvedValue(USER);

        renderApp("/admin/employees");

        expect(

            await screen.findByRole("heading", {

                name: "Access denied"
            })

        ).toBeInTheDocument();
    });


    // TEST 5

    it("allows Admin access to the employee page", async () => {

        getCurrentUser.mockResolvedValue(ADMIN);

        renderApp("/admin/employees");

        expect(

            await screen.findByRole("heading", {

                name: "Employee Access Management"
            })

        ).toBeInTheDocument();
    });


    // TEST 6

    it("displays controlled OAuth error messages", async () => {

        getCurrentUser.mockRejectedValue({

            status: 401,

            errorCode: "AUTHENTICATION_REQUIRED"
        });

        renderApp("/login?error=EMPLOYEE_DISABLED");

        expect(

            await screen.findByRole("alert")

        ).toHaveTextContent(

            "Your application access has been disabled"
        );
    });


    // TEST 7

    it("redirects to login after logout", async () => {

        getCurrentUser.mockResolvedValue(ADMIN);

        logout.mockResolvedValue({

            message: "Logged out successfully"
        });

        renderApp("/placements");

        await screen.findByRole("heading", {

            name: "Placement Dashboard"
        });

        await userEvent.click(

            screen.getByRole("button", {

                name: "Logout"
            })
        );

        expect(

            await screen.findByRole("heading", {

                name: "Welcome back"
            })

        ).toBeInTheDocument();

        expect(logout).toHaveBeenCalledTimes(1);
    });

});
