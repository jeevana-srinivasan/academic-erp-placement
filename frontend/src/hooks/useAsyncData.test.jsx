
import {

    describe,

    it,

    expect,

    beforeEach,

    vi

} from "vitest";

import {

    renderHook,

    waitFor,

    act

} from "@testing-library/react";

import useAsyncData from "./useAsyncData.js";


const { handleAuthError } = vi.hoisted(() => ({

    handleAuthError: vi.fn()
}));


vi.mock("./useAuth.js", () => ({

    default: () => ({
        handleAuthError
    })
}));


describe("useAsyncData", () => {

    beforeEach(() => {

        vi.resetAllMocks();
    });


    // TEST 1

    it("loads data successfully", async () => {

        const loader = vi.fn()

            .mockResolvedValue([
                { placementId: 101 }
            ]);


        const { result } = renderHook(

            () => useAsyncData(loader)
        );


        expect(result.current.status)

            .toBe("loading");


        await waitFor(() => {

            expect(result.current.status)

                .toBe("success");
        });


        expect(result.current.data)

            .toEqual([
                { placementId: 101 }
            ]);
    });


    // TEST 2

    it("supports retry after a failed request", async () => {

        const error = new Error("Service unavailable");

        const loader = vi.fn()

            .mockRejectedValueOnce(error)

            .mockResolvedValueOnce(["Recovered"]);


        const { result } = renderHook(

            () => useAsyncData(loader)
        );


        await waitFor(() => {

            expect(result.current.status)

                .toBe("error");
        });


        expect(result.current.error).toBe(error);


        act(() => {

            result.current.reload();
        });


        await waitFor(() => {

            expect(result.current.data)

                .toEqual(["Recovered"]);
        });


        expect(loader).toHaveBeenCalledTimes(2);
    });


    // TEST 3

    it("passes authentication failures to AuthProvider", async () => {

        const error = {

            status: 401,

            errorCode: "TOKEN_REVOKED"
        };


        const loader = vi.fn()

            .mockRejectedValue(error);


        const { result } = renderHook(

            () => useAsyncData(loader)
        );


        await waitFor(() => {

            expect(result.current.status)

                .toBe("error");
        });


        expect(handleAuthError)

            .toHaveBeenCalledWith(error);
    });


    // TEST 4

    it("cancels obsolete requests and ignores stale results", async () => {

        let resolveFirst;

        const firstLoader = vi.fn(

            () => new Promise(resolve => {

                resolveFirst = resolve;
            })
        );


        const secondLoader = vi.fn()

            .mockResolvedValue(["Latest data"]);


        const {

            result,

            rerender

        } = renderHook(

            ({ loader }) => useAsyncData(loader),

            {
                initialProps: {

                    loader: firstLoader
                }
            }
        );


        await waitFor(() => {

            expect(firstLoader)

                .toHaveBeenCalledTimes(1);
        });


        const originalSignal =
            firstLoader.mock.calls[0][0];


        rerender({

            loader: secondLoader
        });


        expect(originalSignal.aborted)

            .toBe(true);


        await waitFor(() => {

            expect(result.current.data)

                .toEqual(["Latest data"]);
        });


        await act(async () => {

            resolveFirst(["Obsolete data"]);
        });


        expect(result.current.data)

            .toEqual(["Latest data"]);
    });

});
