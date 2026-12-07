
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
    waitFor,
    act
} from "@testing-library/react";

import userEvent from
    "@testing-library/user-event";

import AuthProvider from "./AuthProvider.jsx";

import useAuth from "../hooks/useAuth.js";

import {
    getCurrentUser,
    logout
} from "../api/authApi.js";


vi.mock("../api/authApi.js", () => ({

    getCurrentUser: vi.fn(),

    logout: vi.fn()
}));


const ADMIN = {

    employeeId: 1,

    firstName: "Portal",

    lastName: "Admin",

    fullName: "Portal Admin",

    departmentName: "Administration",

    role: "ADMIN"
};


function TestConsumer() {

    const {

        status,

        user,

        isAdmin,

        refreshUser,

        signOut,

        handleAuthError

    } = useAuth();


    return (

        <div>

            <p data-testid="status">

                {status}

            </p>

            <p data-testid="employee">

                {user?.fullName || "No employee"}

            </p>

            <p data-testid="role">

                {isAdmin ? "Admin" : "Not admin"}

            </p>


            <button onClick={refreshUser}>

                Retry

            </button>


            <button

                onClick={() =>
                    signOut().catch(() => {})
                }

            >

                Sign out

            </button>


            <button

                onClick={() =>
                    handleAuthError({

                        status: 401,

                        errorCode: "TOKEN_REVOKED"
                    })
                }

            >

                Revoke session

            </button>


            <button

                onClick={() =>
                    handleAuthError({

                        status: 403,

                        errorCode: "ACCESS_DENIED"
                    })
                }

            >

                Deny operation

            </button>

        </div>
    );
}


function renderProvider() {

    return render(

        <AuthProvider>

            <TestConsumer />

        </AuthProvider>
    );
}


describe("AuthProvider", () => {

    beforeEach(() => {

        vi.resetAllMocks();
    });


    // TEST 1

    it("loads the authenticated employee", async () => {

        getCurrentUser.mockResolvedValue(ADMIN);

        renderProvider();

        expect(

            await screen.findByText("Portal Admin")

        ).toBeInTheDocument();

        expect(

            screen.getByTestId("status")

        ).toHaveTextContent("authenticated");

        expect(

            screen.getByTestId("role")

        ).toHaveTextContent("Admin");
    });


    // TEST 2

    it("handles missing authentication", async () => {

        getCurrentUser.mockRejectedValue({

            status: 401,

            errorCode: "AUTHENTICATION_REQUIRED"
        });

        renderProvider();

        expect(

            await screen.findByText("unauthenticated")

        ).toBeInTheDocument();
    });


    // TEST 3

    it("distinguishes backend failure from logout", async () => {

        getCurrentUser.mockRejectedValue({

            status: 0,

            errorCode: "NETWORK_ERROR"
        });

        renderProvider();

        expect(

            await screen.findByText("error")

        ).toBeInTheDocument();
    });


    // TEST 4

    it("supports retry after initialization failure", async () => {

        getCurrentUser

            .mockRejectedValueOnce({

                status: 0,

                errorCode: "NETWORK_ERROR"
            })

            .mockResolvedValueOnce(ADMIN);

        renderProvider();

        await screen.findByText("error");

        await userEvent.click(

            screen.getByRole("button", {
                name: "Retry"
            })
        );

        expect(

            await screen.findByText("Portal Admin")

        ).toBeInTheDocument();
    });


    // TEST 5

    it("clears employee state after successful logout", async () => {

        getCurrentUser.mockResolvedValue(ADMIN);

        logout.mockResolvedValue({

            message: "Logged out successfully"
        });

        renderProvider();

        await screen.findByText("Portal Admin");

        await userEvent.click(

            screen.getByRole("button", {

                name: "Sign out"
            })
        );

        expect(

            await screen.findByText("unauthenticated")

        ).toBeInTheDocument();

        expect(logout).toHaveBeenCalledTimes(1);

        expect(

            screen.getByTestId("employee")

        ).toHaveTextContent("No employee");
    });


    // TEST 6

    it("preserves authentication when logout fails", async () => {

        getCurrentUser.mockResolvedValue(ADMIN);

        logout.mockRejectedValue({

            status: 503,

            errorCode: "DATABASE_UNAVAILABLE",

            message: "Service unavailable"
        });

        renderProvider();

        await screen.findByText("Portal Admin");

        await userEvent.click(

            screen.getByRole("button", {

                name: "Sign out"
            })
        );

        expect(logout).toHaveBeenCalledTimes(1);

        expect(

            screen.getByTestId("status")

        ).toHaveTextContent("authenticated");
    });


    // TEST 7

    it("clears state when authentication is revoked", async () => {

        getCurrentUser.mockResolvedValue(ADMIN);

        renderProvider();

        await screen.findByText("Portal Admin");

        await userEvent.click(

            screen.getByRole("button", {

                name: "Revoke session"
            })
        );

        expect(

            screen.getByTestId("status")

        ).toHaveTextContent("unauthenticated");
    });


    // TEST 8

    it("retains authentication on ordinary access denial", async () => {

        getCurrentUser.mockResolvedValue(ADMIN);

        renderProvider();

        await screen.findByText("Portal Admin");

        await userEvent.click(

            screen.getByRole("button", {

                name: "Deny operation"
            })
        );

        expect(

            screen.getByTestId("status")

        ).toHaveTextContent("authenticated");
    });


// TEST 9

it("ignores an obsolete authentication response after retry", async () => {

    let resolveFirstRequest;


    getCurrentUser

        .mockImplementationOnce(
            () => new Promise(resolve => {
                resolveFirstRequest = resolve;
            })
        )

        .mockResolvedValueOnce(ADMIN);


    renderProvider();

    const user = userEvent.setup();


    await waitFor(() => {

        expect(getCurrentUser)
            .toHaveBeenCalledTimes(1);
    });


    const firstSignal =
        getCurrentUser.mock.calls[0][0];


    await user.click(
        screen.getByRole("button", {
            name: "Retry"
        })
    );


    expect(firstSignal.aborted).toBe(true);


    expect(
        await screen.findByText("Portal Admin")
    ).toBeInTheDocument();


    await act(async () => {

        resolveFirstRequest({
            employeeId: 2,
            fullName: "Obsolete Employee",
            role: "USER"
        });
    });


    expect(
        screen.getByTestId("employee")
    ).toHaveTextContent("Portal Admin");


    expect(
        screen.queryByText("Obsolete Employee")
    ).not.toBeInTheDocument();


    expect(
        screen.getByTestId("status")
    ).toHaveTextContent("authenticated");
});


// TEST 10

it("does not restore authentication after session invalidation", async () => {

    let resolveAuthentication;


    getCurrentUser.mockImplementation(
        () => new Promise(resolve => {
            resolveAuthentication = resolve;
        })
    );


    renderProvider();

    const user = userEvent.setup();


    await waitFor(() => {

        expect(getCurrentUser)
            .toHaveBeenCalledTimes(1);
    });


    const signal =
        getCurrentUser.mock.calls[0][0];


    await user.click(
        screen.getByRole("button", {
            name: "Revoke session"
        })
    );


    expect(signal.aborted).toBe(true);


    expect(
        screen.getByTestId("status")
    ).toHaveTextContent("unauthenticated");


    await act(async () => {

        resolveAuthentication(ADMIN);
    });


    expect(
        screen.getByTestId("status")
    ).toHaveTextContent("unauthenticated");


    expect(
        screen.getByTestId("employee")
    ).toHaveTextContent("No employee");
    });


});
