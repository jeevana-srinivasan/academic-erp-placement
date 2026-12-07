
import {
    useState,
    useCallback
} from "react";

import {
    Users,
    RefreshCw
} from "lucide-react";

import {
    getPlacementStudents,
    getDomains,
    getSpecialisations
} from "../../api/placementApi.js";

import useAsyncData from "../../hooks/useAsyncData.js";

import {
    DEFAULT_STUDENT_FILTERS
} from "../../utils/studentUtils.js";

import LoadingSpinner from "../common/LoadingSpinner.jsx";

import ErrorState from "../common/ErrorState.jsx";

import EmptyState from "../common/EmptyState.jsx";

import StudentFilters from "./StudentFilters.jsx";

import StudentTable from "./StudentTable.jsx";

import StudentDetailsDialog from "./StudentDetailsDialog.jsx";

import CvDialog from "./CvDialog.jsx";

import SelectionDialog from "./SelectionDialog.jsx";


async function loadReferenceData(signal) {

    const [domains, specialisations] =
        await Promise.all([

            getDomains(signal),

            getSpecialisations(signal)
        ]);

    return {
        domains,
        specialisations
    };
}


export default function StudentSelectionSection({
    placement,
    onSelected,
    onRefreshPlacement
}) {

    const placementId = placement.placementId;


    const [filters, setFilters] = useState({

        ...DEFAULT_STUDENT_FILTERS
    });


    const [dialog, setDialog] = useState(null);


    // Reference data is shared by all filters.

    const reference = useAsyncData(
        loadReferenceData
    );


    // Student loader depends on the applied filters.

    const studentLoader = useCallback(

        signal => getPlacementStudents(
            placementId,
            filters,
            signal
        ),

        [placementId, filters]
    );


    const studentResult = useAsyncData(
        studentLoader
    );


    function handleApplyFilters(newFilters) {

        setFilters(newFilters);
    }


    function openDetails(studentId) {

        setDialog({
            type: "details",
            studentId
        });
    }


    function openCv(student) {

        setDialog({
            type: "cv",
            student
        });
    }


    function openSelection(student) {

        setDialog({
            type: "selection",
            student
        });
    }


    function closeDialog() {

        setDialog(null);
    }


    function handleSelected(result) {

        closeDialog();

        onSelected(result);
    }


    function refreshPlacement() {

        closeDialog();

        onRefreshPlacement();
    }


    return (

        <section className="card student-selection-section">

            <div className="student-section-heading">

                <div>

                    <div className="section-title">

                        <Users
                            size={24}
                            aria-hidden="true"
                        />

                        <h2>Student selection</h2>

                    </div>

                    <p className="text-muted">

                        Browse eligible students and applicants.

                    </p>

                </div>


                <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={refreshPlacement}
                >

                    <RefreshCw
                        size={17}
                        aria-hidden="true"
                    />

                    Refresh students

                </button>

            </div>


            {placement.intakeFull && (

                <p className="selection-warning">

                    Placement intake is full. Student information
                    remains available, but additional selections
                    are not permitted.

                </p>
            )}


            {reference.status === "loading" && (

                <LoadingSpinner
                    message="Loading academic filters..."
                />
            )}


            {reference.status === "error" && (

                <ErrorState
                    title="Unable to load academic filters"
                    message={reference.error?.message}
                    onRetry={reference.reload}
                />
            )}


            {reference.status === "success" && (

                <StudentFilters
                    filters={filters}
                    domains={reference.data.domains}
                    specialisations={
                        reference.data.specialisations
                    }
                    onApply={handleApplyFilters}
                />
            )}


            {studentResult.status === "loading" && (

                <LoadingSpinner
                    message="Loading students..."
                />
            )}


            {studentResult.status === "error" && (

                <ErrorState
                    title="Unable to load student records"
                    message={studentResult.error?.message}
                    onRetry={studentResult.reload}
                />
            )}


            {studentResult.status === "success" && (

                <>

                    <p
                        className="student-result-count"
                        role="status"
                    >

                        {studentResult.data.length}
                        {" matching students"}

                    </p>


                    {studentResult.data.length === 0 ? (

                        <EmptyState
                            title="No matching students"
                            message="Try changing the applied filters."
                        />

                    ) : (

                        <StudentTable
                            students={studentResult.data}
                            onViewDetails={openDetails}
                            onViewCv={openCv}
                            onSelect={openSelection}
                        />
                    )}

                </>
            )}


            {dialog?.type === "details" && (

                <StudentDetailsDialog
                    placementId={placementId}
                    studentId={dialog.studentId}
                    onClose={closeDialog}
                    onViewCv={openCv}
                    onSelect={openSelection}
                />
            )}


            {dialog?.type === "cv" && (

                <CvDialog
                    placementId={placementId}
                    student={dialog.student}
                    onClose={closeDialog}
                />
            )}


            {dialog?.type === "selection" && (

                <SelectionDialog
                    placement={placement}
                    student={dialog.student}
                    onClose={closeDialog}
                    onSelected={handleSelected}
                    onRefresh={refreshPlacement}
                />
            )}

        </section>
    );
}
