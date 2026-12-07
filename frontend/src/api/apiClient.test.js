
import {
    describe,
    it,
    expect,
    beforeEach,
    afterEach,
    vi
} from "vitest";

import {
    ApiError,
    apiRequest,
    apiPdfRequest
} from "./apiClient.js";


describe("apiClient", () => {

    beforeEach(() => {

        vi.stubGlobal(
            "fetch",
            vi.fn()
        );
    });

    afterEach(() => {

        vi.unstubAllGlobals();
    });


    function jsonResponse(data, status = 200) {

        return new Response(
            JSON.stringify(data),
            {
                status,
                headers: {
                    "Content-Type": "application/json"
                }
            }
        );
    }


    // TEST 1

    it("retrieves JSON using GET", async () => {

        fetch.mockResolvedValueOnce(

            jsonResponse([
                { placementId: 101 }
            ])
        );

        const data =
            await apiRequest("/placements");

        expect(data).toEqual([
            { placementId: 101 }
        ]);

        expect(fetch).toHaveBeenCalledWith(

            "/api/placements",

            expect.objectContaining({
                method: "GET",
                credentials: "same-origin"
            })
        );

        expect(fetch).toHaveBeenCalledTimes(1);
    });


    // TEST 2

    it("preserves structured backend errors", async () => {

        fetch.mockResolvedValueOnce(

            jsonResponse(
                {
                    errorCode: "AUTHENTICATION_REQUIRED",
                    message: "Authentication is required"
                },
                401
            )
        );

        await expect(

            apiRequest("/placements")

        ).rejects.toMatchObject({

            name: "ApiError",

            status: 401,

            errorCode: "AUTHENTICATION_REQUIRED",

            message: "Authentication is required"
        });
    });


    // TEST 3

    it("converts network failures to ApiError", async () => {

        fetch.mockRejectedValueOnce(
            new TypeError("Failed to fetch")
        );

        await expect(

            apiRequest("/placements")

        ).rejects.toMatchObject({

            name: "ApiError",

            status: 0,

            errorCode: "NETWORK_ERROR"
        });
    });


    // TEST 4

    it("preserves aborted requests", async () => {

        const abortError = new DOMException(
            "Request aborted",
            "AbortError"
        );

        fetch.mockRejectedValueOnce(
            abortError
        );

        await expect(

            apiRequest("/placements")

        ).rejects.toBe(abortError);
    });


    // TEST 5

    it("retrieves CSRF before a POST request", async () => {

        fetch.mockResolvedValueOnce(

            jsonResponse({
                headerName: "X-XSRF-TOKEN",
                token: "masked-test-token"
            })
        );

        fetch.mockResolvedValueOnce(

            jsonResponse({
                applicationStatus: "SELECTED"
            })
        );

        const result = await apiRequest(

            "/placements/101/select",

            {
                method: "POST",
                body: {
                    studentId: 1
                }
            }
        );

        expect(result.applicationStatus)
            .toBe("SELECTED");

        expect(fetch).toHaveBeenNthCalledWith(

            1,

            "/api/auth/csrf",

            expect.objectContaining({
                method: "GET"
            })
        );

        expect(fetch).toHaveBeenNthCalledWith(

            2,

            "/api/placements/101/select",

            expect.objectContaining({

                method: "POST",

                headers: {

                    Accept: "application/json",

                    "Content-Type": "application/json",

                    "X-XSRF-TOKEN": "masked-test-token"
                },

                body: JSON.stringify({
                    studentId: 1
                })
            })
        );
    });


    // TEST 6

    it("protects PATCH requests using CSRF", async () => {

        fetch.mockResolvedValueOnce(

            jsonResponse({
                headerName: "X-XSRF-TOKEN",
                token: "csrf-token"
            })
        );

        fetch.mockResolvedValueOnce(

            jsonResponse({
                accessEnabled: false
            })
        );

        const result = await apiRequest(

            "/admin/employees/2/access",

            {
                method: "PATCH",

                body: {
                    enabled: false
                }
            }
        );

        expect(result.accessEnabled).toBe(false);

        expect(fetch).toHaveBeenCalledTimes(2);

        expect(fetch.mock.calls[1][1].headers)
            .toHaveProperty(
                "X-XSRF-TOKEN",
                "csrf-token"
            );
    });


    // TEST 7

    it("does not modify data when CSRF retrieval fails",
        async () => {

            fetch.mockResolvedValueOnce(

                jsonResponse(
                    {
                        errorCode: "TOKEN_REVOKED",
                        message: "Token revoked"
                    },
                    401
                )
            );

            await expect(

                apiRequest(
                    "/placements/101/select",
                    {
                        method: "POST",

                        body: {
                            studentId: 1
                        }
                    }
                )

            ).rejects.toMatchObject({

                status: 401,

                errorCode: "TOKEN_REVOKED"
            });

            expect(fetch).toHaveBeenCalledTimes(1);
        }
    );


    // TEST 8

    it("rejects invalid CSRF responses", async () => {

        fetch.mockResolvedValueOnce(

            jsonResponse({
                headerName: "X-XSRF-TOKEN"
            })
        );

        await expect(

            apiRequest("/auth/logout", {

                method: "POST"
            })

        ).rejects.toMatchObject({

            errorCode: "INVALID_CSRF_RESPONSE"
        });

        expect(fetch).toHaveBeenCalledTimes(1);
    });


    // TEST 9

    it("returns null for HTTP 204", async () => {

        fetch.mockResolvedValueOnce(

            new Response(
                null,
                { status: 204 }
            )
        );

        const data = await apiRequest(
            "/example"
        );

        expect(data).toBeNull();
    });


    // TEST 10

    it("retrieves a PDF as binary data", async () => {

        fetch.mockResolvedValueOnce(

            new Response(
                "%PDF-1.4 test content",
                {
                    status: 200,

                    headers: {
                        "Content-Type": "application/pdf"
                    }
                }
            )
        );

        const result = await apiPdfRequest(
            "/placements/101/students/2/cv"
        );

        expect(result.type).toBe("application/pdf");

        expect(result.size).toBeGreaterThan(0);
    });


    // TEST 11

    it("preserves JSON errors during PDF retrieval", async () => {

        fetch.mockResolvedValueOnce(

            jsonResponse(
                {
                    errorCode: "CV_NOT_FOUND",
                    message: "CV document is unavailable"
                },
                404
            )
        );

        await expect(

            apiPdfRequest(
                "/placements/101/students/1/cv"
            )

        ).rejects.toMatchObject({

            status: 404,

            errorCode: "CV_NOT_FOUND"
        });
    });


    // TEST 12

    it("rejects unexpected HTML responses", async () => {

        fetch.mockResolvedValueOnce(

            new Response(
                "<html>Error page</html>",
                {
                    status: 200,

                    headers: {
                        "Content-Type": "text/html"
                    }
                }
            )
        );

        await expect(

            apiRequest("/placements")

        ).rejects.toBeInstanceOf(ApiError);
    });

});
