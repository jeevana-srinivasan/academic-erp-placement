
import {
    useState,
    useRef
} from "react";

import {
    ShieldCheck,
    ShieldOff,
    TriangleAlert,
    LoaderCircle
} from "lucide-react";

import {
    updateEmployeeAccess
} from "../../api/employeeApi.js";

import useAuth from "../../hooks/useAuth.js";

import Modal from "../common/Modal.jsx";

import ErrorAlert from "../common/ErrorAlert.jsx";

import {
    getAccessRestriction
} from "../../utils/employeeUtils.js";


export default function EmployeeAccessDialog({
    employee,
    onClose,
    onUpdated,
    onRefresh
}) {

    const {
        user,
        handleAuthError
    } = useAuth();


    const [submitting, setSubmitting] =
        useState(false);

    const [error, setError] =
        useState("");

    const [refreshRequired, setRefreshRequired] =
        useState(false);

    const inFlight = useRef(false);


    const targetEnabled =
        !employee.accessEnabled;

    const action =
        targetEnabled ? "enable" : "disable";

    const restriction =
        getAccessRestriction(
            employee,
            user?.employeeId
        );


    async function handleSubmit(event) {

        event.preventDefault();

        if (
            inFlight.current ||
            refreshRequired ||
            restriction
        ) {
            return;
        }

        inFlight.current = true;

        setSubmitting(true);

        setError("");


        let updatedEmployee;

        try {

            updatedEmployee =
                await updateEmployeeAccess(
                    employee.employeeId,
                    targetEnabled
                );

        } catch (requestError) {

            if (!handleAuthError(requestError)) {

                const uncertainOutcome =
                    requestError.status === 0 ||
                    requestError.status >= 500 ||
                    requestError.errorCode === "INVALID_RESPONSE";

                const needsRefresh =
                    uncertainOutcome ||
                    requestError.status === 404 ||
                    requestError.status === 409 ||
                    requestError.errorCode === "CSRF_INVALID";

                setRefreshRequired(needsRefresh);

                setError(

                    uncertainOutcome

                        ? "The access change could not be confirmed. Refresh employee records before attempting another change."

                        : requestError.message ||
                          "Employee access could not be updated."
                );
            }

            return;

        } finally {

            inFlight.current = false;

            setSubmitting(false);
        }


        onUpdated(updatedEmployee);
    }


    return (

        <Modal
            title={
                targetEnabled
                    ? "Enable employee access?"
                    : "Disable employee access?"
            }
            onClose={onClose}
            busy={submitting}
        >

            <form
                className="employee-access-form"
                onSubmit={handleSubmit}
            >

                <div className="employee-access-summary">

                    {targetEnabled ? (

                        <ShieldCheck
                            size={36}
                            className="text-success"
                            aria-hidden="true"
                        />

                    ) : (

                        <ShieldOff
                            size={36}
                            className="text-danger"
                            aria-hidden="true"
                        />
                    )}

                    <h3>{employee.fullName}</h3>

                    <p className="text-muted">
                        {employee.email}
                    </p>

                    <p className="text-muted">
                        {employee.departmentName}
                        {" · "}
                        {employee.role === "ADMIN"
                            ? "Administrator"
                            : "Normal User"
                        }
                    </p>

                </div>


                <div className="selection-warning">

                    <TriangleAlert
                        size={22}
                        aria-hidden="true"
                    />

                    <p>

                        {targetEnabled

                            ? "This employee will be permitted to sign in using their authorized Google account. Previously revoked tokens will not be restored."

                            : "This employee will lose application access. Existing authentication tokens will become invalid."
                        }

                    </p>

                </div>


                <ErrorAlert
                    message={restriction || error}
                />


                {refreshRequired && (

                    <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={onRefresh}
                    >
                        Refresh employee records
                    </button>
                )}


                <div className="modal-actions">

                    <button
                        type="button"
                        className="btn btn-secondary"
                        disabled={submitting}
                        onClick={onClose}
                    >
                        Cancel
                    </button>


                    <button
                        type="submit"
                        className={
                            targetEnabled
                                ? "btn btn-primary"
                                : "btn btn-danger"
                        }
                        disabled={
                            submitting ||
                            refreshRequired ||
                            Boolean(restriction)
                        }
                    >

                        {submitting && (

                            <LoaderCircle
                                size={18}
                                className="loading-icon"
                                aria-hidden="true"
                            />
                        )}

                        {submitting
                            ? "Updating..."
                            : `Confirm ${action}`
                        }

                    </button>

                </div>

            </form>

        </Modal>
    );
}
