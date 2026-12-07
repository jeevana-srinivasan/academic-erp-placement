
import {
    ShieldCheck,
    ShieldOff,
    Link2
} from "lucide-react";

import StatusBadge from "../common/StatusBadge.jsx";

import {
    getEmployeeInitials,
    getAccessRestriction
} from "../../utils/employeeUtils.js";


export default function EmployeeTable({
    employees,
    currentEmployeeId,
    onToggleAccess
}) {

    return (

        <div
            className="employee-table-wrapper"
            role="region"
            aria-label="Employee records table"
            tabIndex={0}
        >

            <table className="employee-table">

                <caption className="sr-only">
                    Registered employees and application access
                </caption>

                <thead>

                    <tr>
                        <th scope="col">Employee</th>
                        <th scope="col">Department</th>
                        <th scope="col">Role</th>
                        <th scope="col">Google account</th>
                        <th scope="col">Access status</th>
                        <th scope="col">Actions</th>
                    </tr>

                </thead>


                <tbody>

                    {employees.map(employee => {

                        const restriction =
                            getAccessRestriction(
                                employee,
                                currentEmployeeId
                            );

                        const isCurrentEmployee =
                            String(employee.employeeId) ===
                            String(currentEmployeeId);


                        return (

                            <tr key={employee.employeeId}>

                                <td>

                                    <div className="employee-record">

                                        <div
                                            className="employee-record-avatar"
                                            aria-hidden="true"
                                        >
                                            {getEmployeeInitials(employee)}
                                        </div>

                                        <div className="employee-record-info">

                                            <strong>
                                                {employee.fullName}
                                            </strong>

                                            {isCurrentEmployee && (
                                                <span className="current-account">
                                                    Your account
                                                </span>
                                            )}

                                            <span>
                                                {employee.email}
                                            </span>

                                            <span>
                                                {employee.title || "Employee"}
                                            </span>

                                        </div>

                                    </div>

                                </td>


                                <td>
                                    {employee.departmentName || "—"}
                                </td>


                                <td>

                                    <StatusBadge
                                        tone={
                                            employee.role === "ADMIN"
                                                ? "info"
                                                : "neutral"
                                        }
                                    >
                                        {employee.role === "ADMIN"
                                            ? "Administrator"
                                            : "Normal User"
                                        }
                                    </StatusBadge>

                                </td>


                                <td>

                                    <div className="google-link-status">

                                        <Link2
                                            size={16}
                                            aria-hidden="true"
                                        />

                                        <span>
                                            {employee.googleLinked
                                                ? "Linked"
                                                : "Not linked"
                                            }
                                        </span>

                                    </div>

                                </td>


                                <td>

                                    <StatusBadge
                                        tone={
                                            employee.accessEnabled
                                                ? "success"
                                                : "danger"
                                        }
                                    >
                                        {employee.accessEnabled
                                            ? "Enabled"
                                            : "Disabled"
                                        }
                                    </StatusBadge>

                                </td>


                                <td>

                                    <button
                                        type="button"
                                        className={
                                            employee.accessEnabled

                                                ? "btn btn-danger"

                                                : "btn btn-secondary"
                                        }
                                        disabled={Boolean(restriction)}
                                        aria-label={
                                            `${employee.accessEnabled
                                                ? "Disable"
                                                : "Enable"
                                            } access for ${employee.fullName}`
                                        }
                                        aria-describedby={
                                            restriction
                                                ? `restriction-${employee.employeeId}`
                                                : undefined
                                        }
                                        onClick={() =>
                                            onToggleAccess(employee)
                                        }
                                    >

                                        {employee.accessEnabled ? (

                                            <ShieldOff
                                                size={16}
                                                aria-hidden="true"
                                            />

                                        ) : (

                                            <ShieldCheck
                                                size={16}
                                                aria-hidden="true"
                                            />
                                        )}

                                        {employee.accessEnabled
                                            ? "Disable"
                                            : "Enable"
                                        }

                                    </button>


                                    {restriction && (

                                        <p
                                            className="employee-restriction"
                                            id={`restriction-${employee.employeeId}`}
                                        >
                                            {restriction}
                                        </p>
                                    )}

                                </td>

                            </tr>
                        );
                    })}

                </tbody>

            </table>

        </div>
    );
}
