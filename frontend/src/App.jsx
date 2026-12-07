
import {
    Routes,
    Route,
    Navigate
} from "react-router-dom";

import ProtectedRoute from
    "./routes/ProtectedRoute.jsx";

import RoleRoute from
    "./routes/RoleRoute.jsx";

import AppLayout from
    "./components/layout/AppLayout.jsx";

import LoginPage from
    "./pages/LoginPage.jsx";

import PlacementDashboardPage from
    "./pages/PlacementDashboardPage.jsx";

import PlacementDetailPage from
    "./pages/PlacementDetailPage.jsx";

import EmployeeManagementPage from
    "./pages/EmployeeManagementPage.jsx";

import UnauthorizedPage from
    "./pages/UnauthorizedPage.jsx";

import NotFoundPage from
    "./pages/NotFoundPage.jsx";


export default function App() {

    return (

        <Routes>

            {/* Default entry point */}

            <Route

                path="/"

                element={

                    <Navigate

                        to="/placements"

                        replace

                    />
                }

            />


            {/* Public pages */}

            <Route

                path="/login"

                element={<LoginPage />}

            />

            <Route

                path="/unauthorized"

                element={<UnauthorizedPage />}

            />


            {/* Authenticated pages */}

            <Route element={<ProtectedRoute />}>

                <Route element={<AppLayout />}>

                    <Route

                        path="/placements"

                        element={
                            <PlacementDashboardPage />
                        }

                    />

                    <Route

                        path="/placements/:placementId"

                        element={
                            <PlacementDetailPage />
                        }

                    />


                    {/* Admin-only pages */}

                    <Route

                        element={

                            <RoleRoute

                                allowedRoles={["ADMIN"]}

                            />
                        }

                    >

                        <Route

                            path="/admin/employees"

                            element={
                                <EmployeeManagementPage />
                            }

                        />

                    </Route>

                </Route>

            </Route>


            {/* Unknown routes */}

            <Route

                path="*"

                element={<NotFoundPage />}

            />

        </Routes>
    );
}

