
import {

    GraduationCap,

    BriefcaseBusiness,

    Users,

    X

} from "lucide-react";

import { NavLink } from "react-router-dom";

import useAuth from "../../hooks/useAuth.js";


export default function Sidebar({

    open,

    onClose

}) {

    const { isAdmin } = useAuth();


    function linkClass({ isActive }) {

        return isActive

            ? "sidebar-link sidebar-link-active"

            : "sidebar-link";
    }


    return (

        <aside

            className={
                open
                    ? "sidebar sidebar-open"
                    : "sidebar"
            }

            id="application-sidebar"
            aria-label="Application sidebar"
            role={open ? "dialog" : undefined}
            aria-modal={open ? true : undefined}

        >

            <div className="sidebar-brand">

                <GraduationCap

                    size={34}

                    aria-hidden="true"

                />

                <div>

                    <strong>Academic ERP</strong>

                    <span>Placement Selection</span>

                </div>


                <button

                    type="button"

                    className="icon-button sidebar-close"

                    aria-label="Close navigation"

                    onClick={onClose}

                >

                    <X size={22} aria-hidden="true" />

                </button>

            </div>


            <nav

                className="sidebar-navigation"

                aria-label="Main navigation"

            >

                <p className="sidebar-label">

                    WORKSPACE

                </p>


                <NavLink

                    to="/placements"

                    className={linkClass}

                    onClick={onClose}

                >

                    <BriefcaseBusiness

                        size={20}

                        aria-hidden="true"

                    />

                    <span>Placements</span>

                </NavLink>


                {isAdmin && (

                    <>

                        <p className="sidebar-label">

                            ADMINISTRATION

                        </p>

                        <NavLink

                            to="/admin/employees"

                            className={linkClass}

                            onClick={onClose}

                        >

                            <Users

                                size={20}

                                aria-hidden="true"

                            />

                            <span>Employees</span>

                        </NavLink>

                    </>
                )}

            </nav>


            <div className="sidebar-footer">

                <p>Academic ERP</p>

                <span>Placement Management System</span>

            </div>

        </aside>
    );
}
