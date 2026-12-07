
import { useCallback } from "react";

import {
    UserRound,
    FileText,
    UserCheck
} from "lucide-react";

import {
    getStudentDetails
} from "../../api/placementApi.js";

import useAsyncData from "../../hooks/useAsyncData.js";

import Modal from "../common/Modal.jsx";

import LoadingSpinner from "../common/LoadingSpinner.jsx";

import ErrorState from "../common/ErrorState.jsx";

import {
    EligibilityStatus,
    ApplicationStatus,
    PlacedStatus
} from "./StudentStatus.jsx";

import {
    formatCgpa,
    formatDomain,
    formatSpecialisation
} from "../../utils/formatters.js";


function DetailField({ label, value }) {

    return (

        <div className="detail-field">

            <dt>{label}</dt>

            <dd>{value ?? "—"}</dd>

        </div>
    );
}


export default function StudentDetailsDialog({
    placementId,
    studentId,
    onClose,
    onViewCv,
    onSelect
}) {

    const loader = useCallback(

        signal =>
            getStudentDetails(
                placementId,
                studentId,
                signal
            ),

        [placementId, studentId]
    );


    const {
        data: student,
        status,
        error,
        reload
    } = useAsyncData(loader);


    return (

        <Modal
            title="Student details"
            onClose={onClose}
            wide
        >

            {status === "loading" && (

                <LoadingSpinner
                    message="Loading student details..."
                />
            )}


            {status === "error" && (

                <ErrorState
                    title="Unable to load student details"
                    message={error?.message}
                    onRetry={reload}
                />
            )}


            {status === "success" && student && (

                <div className="student-detail-content">

                    <div className="student-detail-heading">

                        <div className="student-detail-avatar">

                            <UserRound
                                size={30}
                                aria-hidden="true"
                            />

                        </div>

                        <div>

                            <h2>{student.fullName}</h2>

                            <p className="text-muted">
                                {student.rollNumber}
                            </p>

                            <div className="student-status-group">

                                <EligibilityStatus
                                    eligible={student.eligible}
                                />

                                <ApplicationStatus
                                    status={student.applicationStatus}
                                />

                                <PlacedStatus
                                    placed={student.placed}
                                />

                            </div>

                        </div>

                    </div>


                    <section className="student-detail-section">

                        <h3>Academic and personal information</h3>

                        <dl className="student-detail-grid">

                            <DetailField
                                label="Email"
                                value={student.email}
                            />

                            <DetailField
                                label="CGPA"
                                value={formatCgpa(student.cgpa)}
                            />

                            <DetailField
                                label="Domain"
                                value={formatDomain(student.domain)}
                            />

                            <DetailField
                                label="Specialisation"
                                value={formatSpecialisation(
                                    student.specialisation
                                )}
                            />

                            <DetailField
                                label="Total credits"
                                value={student.totalCredits}
                            />

                            <DetailField
                                label="Graduation year"
                                value={student.graduationYear}
                            />

                            {student.placed && (

                                <DetailField
                                    label="Selected placement ID"
                                    value={
                                        student.selectedPlacementId ??
                                        student.placementId
                                    }
                                />
                            )}

                        </dl>

                    </section>


                    <section className="student-detail-section">

                        <h3>Eligibility assessment</h3>

                        {student.eligible ? (

                            <p className="text-success">
                                Student satisfies the academic criteria.
                            </p>

                        ) : (

                            <ul className="reason-list">

                                {(student.eligibilityReasons ?? [])
                                    .map((reason, index) => (

                                    <li key={index}>{reason}</li>
                                ))}

                            </ul>
                        )}

                    </section>


                    <section className="student-detail-section">

                        <h3>Application information</h3>

                        <dl className="student-detail-grid">

                            <DetailField
                                label="Application ID"
                                value={student.applicationId}
                            />

                            <DetailField
                                label="Application date"
                                value={student.applicationDate}
                            />

                            <DetailField
                                label="About student"
                                value={
                                    student.about ||
                                    "No description provided."
                                }
                            />

                            <DetailField
                                label="Comments"
                                value={
                                    student.comments ||
                                    "No comments."
                                }
                            />

                        </dl>

                    </section>


                    <section className="student-detail-section">

                        <h3>Selection assessment</h3>

                        {student.selectable ? (

                            <p className="text-success">
                                Student is currently selectable.
                            </p>

                        ) : (

                            <ul className="reason-list">

                                {(student.selectionBlockingReasons ?? [])
                                    .map((reason, index) => (

                                    <li key={index}>{reason}</li>
                                ))}

                            </ul>
                        )}

                    </section>


                    <div className="modal-actions">

                        <button
                            type="button"
                            className="btn btn-secondary"
                            disabled={!student.cvAvailable}
                            onClick={() => onViewCv(student)}
                        >

                            <FileText
                                size={18}
                                aria-hidden="true"
                            />

                            View CV

                        </button>


                        <button
                            type="button"
                            className="btn btn-primary"
                            disabled={!student.selectable}
                            onClick={() => onSelect(student)}
                        >

                            <UserCheck
                                size={18}
                                aria-hidden="true"
                            />

                            Select student

                        </button>

                    </div>

                </div>
            )}

        </Modal>
    );
}
