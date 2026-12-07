
import {
    useState,
    useRef
} from "react";

import {
    TriangleAlert,
    UserCheck,
    LoaderCircle
} from "lucide-react";

import {
    selectStudent
} from "../../api/placementApi.js";

import useAuth from "../../hooks/useAuth.js";

import Modal from "../common/Modal.jsx";

import ErrorAlert from "../common/ErrorAlert.jsx";

import {
    formatCgpa
} from "../../utils/formatters.js";


export default function SelectionDialog({
    placement,
    student,
    onClose,
    onSelected,
    onRefresh
}) {

    const { handleAuthError } = useAuth();

    const [comments, setComments] = useState("");

    const [submitting, setSubmitting] = useState(false);

    const [error, setError] = useState("");

    const [refreshRequired, setRefreshRequired] =
        useState(false);

    const inFlight = useRef(false);


    async function handleSubmit(event) {

        event.preventDefault();

        if (
            inFlight.current ||
            refreshRequired ||
            !student.selectable ||
            placement.intakeFull
        ) {
            return;
        }


        if (comments.length > 1000) {

            setError(
                "Comments must not exceed 1000 characters."
            );

            return;
        }


        inFlight.current = true;

        setSubmitting(true);

        setError("");


        let result;

        try {

            result = await selectStudent(
                placement.placementId,
                student.studentId,
                comments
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
                    requestError.status === 422 ||
                    requestError.errorCode === "CSRF_INVALID";

                setRefreshRequired(needsRefresh);

                setError(

                    uncertainOutcome

                        ? "The selection could not be confirmed. Refresh the placement before attempting another selection."

                        : requestError.message ||
                          "Student selection failed."
                );
            }

            return;

        } finally {

            inFlight.current = false;

            setSubmitting(false);
        }


        onSelected(result);
    }


    const canSubmit =

        student.selectable &&

        !placement.intakeFull &&

        !submitting &&

        !refreshRequired;


    return (

        <Modal
            title="Confirm student selection"
            onClose={onClose}
            busy={submitting}
        >

            <form
                className="selection-form"
                onSubmit={handleSubmit}
            >

                <div className="selection-summary">

                    <p className="eyebrow">STUDENT</p>

                    <h3>{student.fullName}</h3>

                    <p className="text-muted">
                        {student.rollNumber}
                        {" · CGPA "}
                        {formatCgpa(student.cgpa)}
                    </p>

                    <hr />

                    <p className="eyebrow">PLACEMENT OFFER</p>

                    <h3>

                        {placement.organisationName}
                        {" — "}
                        {placement.profile}

                    </h3>

                    <p className="text-muted">

                        {placement.remainingIntake}
                        {" positions currently remaining"}

                    </p>

                </div>


                <div className="selection-warning">

                    <TriangleAlert
                        size={22}
                        aria-hidden="true"
                    />

                    <p>

                        Selecting this student will finalize
                        their placement and mark their other
                        pending applications as Not selected.

                    </p>

                </div>


                <div className="form-field">

                    <label htmlFor="selection-comments">

                        Comments (optional)

                    </label>

                    <textarea
                        id="selection-comments"
                        rows={4}
                        maxLength={1000}
                        value={comments}
                        disabled={submitting}
                        placeholder="Enter selection remarks..."
                        onChange={event =>
                            setComments(event.target.value)
                        }
                    />

                    <span className="character-count">

                        {comments.length}/1000

                    </span>

                </div>


                <ErrorAlert message={error} />


                {refreshRequired && (

                    <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={onRefresh}
                    >

                        Refresh placement data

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
                        className="btn btn-primary"
                        disabled={!canSubmit}
                    >

                        {submitting ? (

                            <LoaderCircle
                                size={18}
                                className="loading-icon"
                                aria-hidden="true"
                            />

                        ) : (

                            <UserCheck
                                size={18}
                                aria-hidden="true"
                            />
                        )}

                        {submitting
                            ? "Selecting..."
                            : "Confirm selection"
                        }

                    </button>

                </div>

            </form>

        </Modal>
    );
}
