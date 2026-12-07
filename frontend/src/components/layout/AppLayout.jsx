
import {
    useState,
    useEffect,
    useRef
} from "react";

import { Outlet } from "react-router-dom";

import Sidebar from "./Sidebar.jsx";

import Header from "./Header.jsx";


export default function AppLayout() {

    const [sidebarOpen, setSidebarOpen] =
        useState(false);

    const openerRef = useRef(null);


    function openMenu() {

        openerRef.current = document.activeElement;

        setSidebarOpen(true);
    }


    function closeMenu() {

        setSidebarOpen(false);
    }


    useEffect(() => {

        if (!sidebarOpen) {
            return;
        }

        const sidebar = document.getElementById(
            "application-sidebar"
        );

        if (!sidebar) {
            return;
        }

        const opener = openerRef.current;

        const mediaQuery = window.matchMedia(
            "(max-width: 900px)"
        );


        function getFocusableElements() {

            return Array.from(

                sidebar.querySelectorAll(
                    'a[href], button:not([disabled]), [tabindex="0"]'
                )

            ).filter(element =>
                element.getClientRects().length > 0
            );
        }


        // Move keyboard focus into the navigation.

        getFocusableElements()[0]?.focus();


        function handleKeyDown(event) {

            if (event.key === "Escape") {

                event.preventDefault();

                setSidebarOpen(false);

                return;
            }

            if (event.key !== "Tab") {
                return;
            }


            const elements =
                getFocusableElements();

            if (elements.length === 0) {
                event.preventDefault();
                return;
            }

            const first = elements[0];

            const last = elements[elements.length - 1];

            const active = document.activeElement;


            if (!sidebar.contains(active)) {

                event.preventDefault();

                first.focus();

            } else if (
                event.shiftKey &&
                active === first
            ) {

                event.preventDefault();

                last.focus();

            } else if (
                !event.shiftKey &&
                active === last
            ) {

                event.preventDefault();

                first.focus();
            }
        }


        // Close the mobile menu if the viewport
        // changes to the desktop layout.

        function handleViewportChange(event) {

            if (!event.matches) {

                setSidebarOpen(false);
            }
        }


        window.addEventListener(
            "keydown",
            handleKeyDown
        );

        mediaQuery.addEventListener(
            "change",
            handleViewportChange
        );


        const previousOverflow =
            document.body.style.overflow;

        document.body.style.overflow = "hidden";


        return () => {

            window.removeEventListener(
                "keydown",
                handleKeyDown
            );

            mediaQuery.removeEventListener(
                "change",
                handleViewportChange
            );

            document.body.style.overflow =
                previousOverflow;


            // Restore focus after closing the mobile menu.

            if (
                opener?.isConnected &&
                opener.getClientRects().length > 0
            ) {

                opener.focus();

            } else if (sidebar.isConnected) {

                sidebar.querySelector("a[href]")?.focus();
            }
        };

    }, [sidebarOpen]);


    return (

        <div className="application-layout">

            <a
                href="#main-content"
                className="skip-link"
                inert={sidebarOpen}
            >
                Skip to main content
            </a>


            <Sidebar
                open={sidebarOpen}
                onClose={closeMenu}
            />


            {sidebarOpen && (

                <button
                    type="button"
                    className="sidebar-backdrop"
                    aria-label="Close navigation overlay"
                    tabIndex={-1}
                    onClick={closeMenu}
                />
            )}


            <div
                className="application-content"
                inert={sidebarOpen}
            >

                <Header
                    menuOpen={sidebarOpen}
                    onOpenMenu={openMenu}
                />


                <main
                    id="main-content"
                    className="page-content"
                    tabIndex={-1}
                >

                    <Outlet />

                </main>

            </div>

        </div>
    );
}
