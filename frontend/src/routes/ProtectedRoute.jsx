import {
    Navigate,
    Outlet
} from "react-router-dom";

import useAuth from "../hooks/useAuth.js";

import LoadingSpinner from
    "../components/common/LoadingSpinner.jsx";

import ErrorState from
    "../components/common/ErrorState.jsx";


export default function ProtectedRoute() {

    const {
        status,
        error,
        refreshUser
    } = useAuth();


    if (status === "loading") {

        return (

            <LoadingSpinner

                message="Checking your session..."

                fullPage

            />
        );
    }


    if (status === "error") {

        return (

            <main className="centered-page">

                <ErrorState

                    title="Unable to verify your session"

                    message={error?.message}

                    onRetry={refreshUser}

                />

            </main>
        );
    }


    if (status !== "authenticated") {

        return (

            <Navigate

                to="/login"

                replace

            />
        );
    }


    return <Outlet />;
}