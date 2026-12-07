
import { useState } from "react";

import {
    Menu,
    LogOut,
    LoaderCircle
} from "lucide-react";

import useAuth from "../../hooks/useAuth.js";

import ErrorAlert from
    "../common/ErrorAlert.jsx";


function getInitials(user) {

    return [

        user?.firstName?.charAt(0),

        user?.lastName?.charAt(0)

    ]

    .filter(Boolean)

    .join("")

    .toUpperCase() || "E";
}


export default function Header({

    onOpenMenu,

    menuOpen

}) {

    const {
        user,
        isAdmin,
        loggingOut,
        signOut
    } = useAuth();


    const [logoutError, setLogoutError] =
        useState("");


    async function handleLogout() {

        setLogoutError("");

        try {

            await signOut();

        } catch (error) {

            setLogoutError(

                error.message ||

                "Logout could not be completed."
            );
        }
    }


    return (

        <header className="application-header">

            <div className="header-main">

                <div className="header-left">

                    <button

                        type="button"

                        className="icon-button mobile-menu-button"

                        aria-label="Open navigation"

                        aria-expanded={menuOpen}

                        aria-controls="application-sidebar"

                        onClick={onOpenMenu}

                    >

                        <Menu

                            size={24}

                            aria-hidden="true"

                        />

                    </button>

                    <span className="header-title">

                        Placement Management

                    </span>

                </div>


                <div className="header-account">

                    <div

                        className="employee-avatar"

                        aria-hidden="true"

                    >

                        {getInitials(user)}

                    </div>


                    <div className="employee-identity">

                        <strong>

                            {user?.fullName}

                        </strong>

                        <span>

                            {isAdmin
                                ? "Administrator"
                                : user?.departmentName
                            }

                        </span>

                    </div>


                    <button

                        type="button"

                        className="btn btn-secondary logout-button"

                        disabled={loggingOut}

                        onClick={handleLogout}

                        aria-label="Logout"

                    >

                        {loggingOut ? (

                            <LoaderCircle

                                size={18}

                                className="loading-icon"

                                aria-hidden="true"

                            />

                        ) : (

                            <LogOut

                                size={18}

                                aria-hidden="true"

                            />
                        )}

                        <span>

                            {loggingOut
                                ? "Logging out..."
                                : "Logout"
                            }

                        </span>

                    </button>

                </div>

            </div>


            {logoutError && (

                <div className="header-error">

                    <ErrorAlert

                        message={logoutError}

                        onDismiss={() =>
                            setLogoutError("")
                        }

                    />

                </div>
            )}

        </header>
    );
}
