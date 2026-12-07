
import { useState } from "react";

import {
    CheckCircle2,
    ShieldCheck
} from "lucide-react";

import {
    getEmployees
} from "../api/employeeApi.js";

import useAuth from "../hooks/useAuth.js";

import useAsyncData from "../hooks/useAsyncData.js";

import {
    calculateEmployeeStatistics,
    filterEmployees
} from "../utils/employeeUtils.js";

import LoadingSpinner from
    "../components/common/LoadingSpinner.jsx";

import ErrorState from
    "../components/common/ErrorState.jsx";

import EmptyState from
    "../components/common/EmptyState.jsx";

import EmployeeStats from
    "../components/admin/EmployeeStats.jsx";

import EmployeeToolbar from
    "../components/admin/EmployeeToolbar.jsx";

import EmployeeTable from
    "../components/admin/EmployeeTable.jsx";

import EmployeeAccessDialog from
    "../components/admin/EmployeeAccessDialog.jsx";


const DEFAULT_FILTERS = {
    search: "",
    access: "ALL",
    role: "ALL"
};


export default function EmployeeManagementPage() {

    const { user } = useAuth();


    const {
        data,
        status,
        error,
        reload
    } = useAsyncData(getEmployees);


    const [filters, setFilters] =
        useState(DEFAULT_FILTERS);

    const [selectedEmployee, setSelectedEmployee] =
        useState(null);

    const [successMessage, setSuccessMessage] =
        useState("");


    const employees = data ?? [];

    const statistics =
        calculateEmployeeStatistics(employees);

    const visibleEmployees =
        filterEmployees(employees, filters);


    function updateFilter(key, value) {

        setFilters(previous => ({
            ...previous,
            [key]: value
        }));
    }


    function resetFilters() {

        setFilters(DEFAULT_FILTERS);
    }


    function refreshEmployees() {

        setSelectedEmployee(null);

        setSuccessMessage("");

        reload();
    }


    function handleAccessUpdated(updatedEmployee) {

        const name =
            updatedEmployee.fullName ||
            selectedEmployee.fullName;

        const enabled =
            updatedEmployee.accessEnabled;

        setSuccessMessage(
            `${name}'s application access has been ${
                enabled ? "enabled" : "disabled"
            }.`
        );

        setSelectedEmployee(null);

        reload();
    }


    return (

        <section className="page-section">

            <div className="page-heading">

                <p className="eyebrow">
                    ADMINISTRATION / EMPLOYEES
                </p>

                <h1>Employee Access Management</h1>

                <p className="text-muted">

                    Manage registered employees and
                    their access to the placement application.

                </p>

            </div>


            <div className="employee-security-note">

                <ShieldCheck
                    size={23}
                    aria-hidden="true"
                />

                <div>

                    <strong>
                        Administrator workspace
                    </strong>

                    <p>

                        Disabling an employee revokes their
                        existing application authentication.
                        Employees must authenticate again
                        after their access is restored.

                    </p>

                </div>

            </div>


            {successMessage && (

                <div
                    className="success-alert"
                    role="status"
                >

                    <CheckCircle2
                        size={22}
                        aria-hidden="true"
                    />

                    <p>{successMessage}</p>

                    <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() =>
                            setSuccessMessage("")
                        }
                    >
                        Dismiss
                    </button>

                </div>
            )}


            {status === "loading" && (

                <LoadingSpinner
                    message="Loading employee records..."
                />
            )}


            {status === "error" && (

                <ErrorState
                    title="Unable to load employee records"
                    message={error?.message}
                    onRetry={reload}
                />
            )}


            {status === "success" && (

                <>

                    <EmployeeStats
                        statistics={statistics}
                    />


                    <EmployeeToolbar
                        filters={filters}
                        onFilterChange={updateFilter}
                        onReset={resetFilters}
                        onRefresh={refreshEmployees}
                        visibleCount={visibleEmployees.length}
                        totalCount={employees.length}
                    />


                    {employees.length === 0 ? (

                        <EmptyState
                            title="No employee records"
                            message="No registered employee records are available."
                            actionLabel="Refresh"
                            onAction={refreshEmployees}
                        />

                    ) : visibleEmployees.length === 0 ? (

                        <EmptyState
                            title="No matching employees"
                            message="Try changing the search or access filters."
                            actionLabel="Reset filters"
                            onAction={resetFilters}
                        />

                    ) : (

                        <EmployeeTable
                            employees={visibleEmployees}
                            currentEmployeeId={user?.employeeId}
                            onToggleAccess={setSelectedEmployee}
                        />
                    )}

                </>
            )}


            {selectedEmployee && (

                <EmployeeAccessDialog
                    employee={selectedEmployee}
                    onClose={() =>
                        setSelectedEmployee(null)
                    }
                    onUpdated={handleAccessUpdated}
                    onRefresh={refreshEmployees}
                />
            )}

        </section>
    );
}
