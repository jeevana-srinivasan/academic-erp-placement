
import {
    useState,
    useEffect,
    useCallback
} from "react";

import useAuth from "./useAuth.js";


export default function useAsyncData(loader) {

    const { handleAuthError } = useAuth();

    const [revision, setRevision] =
        useState(0);

    const [result, setResult] =
        useState(null);


    // Explicit refresh or retry.

    const reload = useCallback(() => {

        setRevision(previous => previous + 1);

    }, []);


    // Retrieve data whenever the loader
    // or revision changes.

    useEffect(() => {

        const controller = new AbortController();

        let active = true;


        Promise.resolve()

            .then(() => {

                if (!active) {
                    return;
                }

                return loader(controller.signal);
            })

            .then(data => {

                if (
                    !active ||
                    controller.signal.aborted
                ) {
                    return;
                }

                setResult({

                    loader,

                    revision,

                    status: "success",

                    data,

                    error: null
                });
            })

            .catch(error => {

                if (
                    !active ||
                    controller.signal.aborted ||
                    error?.name === "AbortError"
                ) {
                    return;
                }

                handleAuthError(error);

                setResult({

                    loader,

                    revision,

                    status: "error",

                    data: null,

                    error
                });
            });


        // Cancel obsolete requests.

        return () => {

            active = false;

            controller.abort();
        };

    }, [loader, revision, handleAuthError]);


    // A result belongs to a particular
    // loader and refresh revision.

    const isCurrent =

        result !== null &&

        result.loader === loader &&

        result.revision === revision;


    return {

        status:
            isCurrent
                ? result.status
                : "loading",

        data:
            isCurrent
                ? result.data
                : null,

        error:
            isCurrent
                ? result.error
                : null,

        reload
    };
}
