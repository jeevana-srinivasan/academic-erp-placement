
import {
    GraduationCap,
    ShieldCheck,
    BriefcaseBusiness,
    Users,
    LockKeyhole
} from "lucide-react";

import {
    Navigate,
    useSearchParams
} from "react-router-dom";

import useAuth from "../hooks/useAuth.js";

import {
    GOOGLE_LOGIN_URL
} from "../api/authApi.js";

import {
    getAuthErrorMessage
} from "../utils/authErrors.js";

import LoadingSpinner from
    "../components/common/LoadingSpinner.jsx";

import ErrorAlert from
    "../components/common/ErrorAlert.jsx";

import ErrorState from
    "../components/common/ErrorState.jsx";

import GoogleIcon from
    "../components/common/GoogleIcon.jsx";


export default function LoginPage() {

    const {
        status,
        error,
        refreshUser
    } = useAuth();

    const [searchParams] = useSearchParams();


    if (status === "loading") {

        return (

            <LoadingSpinner

                message="Checking your session..."

                fullPage

            />
        );
    }


    if (status === "authenticated") {

        return (

            <Navigate

                to="/placements"

                replace

            />
        );
    }


    if (status === "error") {

        return (

            <main className="centered-page">

                <ErrorState

                    title="Authentication service unavailable"

                    message={error?.message}

                    onRetry={refreshUser}

                />

            </main>
        );
    }


    const queryError = searchParams.get("error");

    // Initial unauthenticated visits are normal.
    // Do not display an error for a missing cookie.

    const contextError =

        error?.errorCode !== "AUTHENTICATION_REQUIRED"

            ? error?.errorCode

            : null;


    const errorMessage = getAuthErrorMessage(

        queryError || contextError
    );


    return (

        <main className="login-page">

            {/* Information panel */}

            <section className="login-brand-panel">

                <div className="login-brand">

                    <GraduationCap
                        size={44}
                        aria-hidden="true"
                    />

                    <div>

                        <h1>Academic ERP</h1>

                        <p>Placement Selection Portal</p>

                    </div>

                </div>


                <div className="login-intro">

                    <p className="eyebrow">

                        EMPLOYEE WORKSPACE

                    </p>

                    <h2>

                        Simplifying academic placement operations.

                    </h2>

                    <p>

                        Manage organization offers,
                        evaluate student eligibility,
                        and make informed placement
                        selections in one secure workspace.

                    </p>

                </div>


                <div className="login-features">

                    <div>

                        <BriefcaseBusiness
                            size={22}
                            aria-hidden="true"
                        />

                        <span>Placement offer management</span>

                    </div>

                    <div>

                        <Users
                            size={22}
                            aria-hidden="true"
                        />

                        <span>Student eligibility and selection</span>

                    </div>

                    <div>

                        <LockKeyhole
                            size={22}
                            aria-hidden="true"
                        />

                        <span>Secure employee access</span>

                    </div>

                </div>


                <p className="login-brand-footer">

                    Academic ERP · Placement Services

                </p>

            </section>


            {/* Authentication panel */}

            <section className="login-form-panel">

                <div className="login-form-card">

                    <div className="login-shield">

                        <ShieldCheck

                            size={36}

                            aria-hidden="true"

                        />

                    </div>

                    <p className="eyebrow">

                        SECURE EMPLOYEE LOGIN

                    </p>

                    <h2>Welcome back</h2>

                    <p className="text-muted">

                        Sign in using your authorized
                        Google account to continue.

                    </p>


                    <ErrorAlert message={errorMessage} />


                    <a

                        href={GOOGLE_LOGIN_URL}

                        className="google-login-button"

                    >

                        <GoogleIcon />

                        Sign in with Google

                    </a>


                    <div className="login-access-note">

                        <ShieldCheck

                            size={18}

                            aria-hidden="true"

                        />

                        <p>

                            Access is restricted to authorized
                            employees and administrators.

                        </p>

                    </div>


                    <p className="login-help">

                        Having trouble signing in?
                        Contact your application administrator.

                    </p>

                </div>

            </section>

        </main>
    );
}
