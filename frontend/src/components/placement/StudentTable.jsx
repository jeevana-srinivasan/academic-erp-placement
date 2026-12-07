
import {
    Eye,
    FileText,
    UserCheck
} from "lucide-react";

import {
    formatCgpa,
    formatDomain,
    formatSpecialisation
} from "../../utils/formatters.js";

import {
    EligibilityStatus,
    ApplicationStatus,
    PlacedStatus
} from "./StudentStatus.jsx";


export default function StudentTable({
    students,
    onViewDetails,
    onViewCv,
    onSelect
}) {

    return (

        <div
            className="student-table-wrapper"
            role="region"
            aria-label="Student records"
            tabIndex={0}
        >

            <table className="student-table">

                <caption className="sr-only">
                    Students relevant to this placement offer
                </caption>

                <thead>

                    <tr>
                        <th scope="col">Student</th>
                        <th scope="col">CGPA</th>
                        <th scope="col">Domain / Specialisation</th>
                        <th scope="col">Eligibility</th>
                        <th scope="col">Application</th>
                        <th scope="col">Placement</th>
                        <th scope="col">Actions</th>
                    </tr>

                </thead>

                <tbody>

                    {students.map(student => (

                        <tr key={student.studentId}>

                            <td>

                                <div className="student-name">

                                    <strong>
                                        {student.fullName}
                                    </strong>

                                    <span>
                                        {student.rollNumber}
                                    </span>

                                </div>

                            </td>


                            <td className="student-cgpa">

                                {formatCgpa(student.cgpa)}

                            </td>


                            <td>

                                <div className="student-academics">

                                    <span>
                                        {formatDomain(student.domain)}
                                    </span>

                                    <span className="text-muted">
                                        {formatSpecialisation(
                                            student.specialisation
                                        )}
                                    </span>

                                </div>

                            </td>


                            <td>

                                <EligibilityStatus
                                    eligible={student.eligible}
                                />

                            </td>


                            <td>

                                <ApplicationStatus
                                    status={student.applicationStatus}
                                />

                            </td>


                            <td>

                                <PlacedStatus placed={student.placed} />

                            </td>


                            <td>

                                <div className="student-row-actions">

                                    <button
                                        type="button"
                                        className="btn btn-secondary"
                                        aria-label={
                                            `View details for ${student.fullName}`
                                        }
                                        onClick={() =>
                                            onViewDetails(student.studentId)
                                        }
                                    >

                                        <Eye size={16} aria-hidden="true" />

                                        Details

                                    </button>


                                    <button
                                        type="button"
                                        className="btn btn-secondary"
                                        disabled={!student.cvAvailable}
                                        aria-label={
                                            `View CV for ${student.fullName}`
                                        }
                                        onClick={() =>
                                            onViewCv(student)
                                        }
                                    >

                                        <FileText
                                            size={16}
                                            aria-hidden="true"
                                        />

                                        CV

                                    </button>


                                    <button
                                        type="button"
                                        className="btn btn-primary"
                                        disabled={!student.selectable}
                                        aria-label={
                                            `Select ${student.fullName}`
                                        }
                                        onClick={() =>
                                            onSelect(student)
                                        }
                                    >

                                        <UserCheck
                                            size={16}
                                            aria-hidden="true"
                                        />

                                        Select

                                    </button>

                                </div>


                                {!student.selectable &&

                                    student.selectionBlockingReasons?.length > 0 && (

                                    <p className="selection-blocked-reason">

                                        {student.selectionBlockingReasons[0]}

                                    </p>
                                )}

                            </td>

                        </tr>
                    ))}

                </tbody>

            </table>

        </div>
    );
}
