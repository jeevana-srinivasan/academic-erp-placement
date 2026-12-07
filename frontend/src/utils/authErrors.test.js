import {
    describe,
    it,
    expect
} from "vitest";

import {
    isAuthenticationLost,
    getAuthErrorMessage
} from "./authErrors.js";


describe("authentication errors", () => {

    it("treats HTTP 401 as authentication loss", () => {

        expect(

            isAuthenticationLost({
                status: 401
            })

        ).toBe(true);
    });


    it("treats disabled employees as authentication loss", () => {

        expect(

            isAuthenticationLost({

                status: 403,

                errorCode: "EMPLOYEE_DISABLED"
            })

        ).toBe(true);
    });


    it("does not treat ordinary access denial as logout", () => {

        expect(

            isAuthenticationLost({

                status: 403,

                errorCode: "ACCESS_DENIED"
            })

        ).toBe(false);
    });


    it("does not treat CSRF errors as logout", () => {

        expect(

            isAuthenticationLost({

                status: 403,

                errorCode: "CSRF_INVALID"
            })

        ).toBe(false);
    });


    it("converts unknown errors to a safe message", () => {

        expect(

            getAuthErrorMessage("UNKNOWN_PROVIDER_ERROR")

        ).toBe(

            "Authentication could not be completed. Please try again."
        );
    });

});