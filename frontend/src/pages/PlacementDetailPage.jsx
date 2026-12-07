
import { useCallback, useState } from "react";

import {
    ArrowLeft,
    Building2,
    MapPin,
    Users,
    UserCheck,
    GraduationCap,
    ClipboardList,
    RefreshCw
} from "lucide-react";

import {
    Link,
    useParams
} from "react-router-dom";

import {

    getPlacementDetails

} from "../api/placementApi.js";

import useAsyncData from
    "../hooks/useAsyncData.js";

import LoadingSpinner from
    "../components/common/LoadingSpinner.jsx";

import ErrorState from
    "../components/common/ErrorState.jsx";

import StatusBadge from
    "../components/common/StatusBadge.jsx";

import StatCard from
    "../components/common/StatCard.jsx";

import IntakeProgress from
    "../components/placement/IntakeProgress.jsx";

import EligibilityCriteria from
    "../components/placement/EligibilityCriteria.jsx";

import { CheckCircle2 } from "lucide-react";

import StudentSelectionSection from
    "../components/placement/StudentSelectionSection.jsx";


// Validate the route parameter without
// losing precision for Java Long identifiers.

function isValidPlacementId(value) {

    if (!/^[1-9]\d*$/.test(value ?? "")) {
        return false;
    }

    return (

        value.length <= 19 &&

        BigInt(value) <= 9223372036854775807n
    );
}


export default function PlacementDetailPage() {

    const { placementId } = useParams();


    if (!isValidPlacementId(placementId)) {

        return (

            <section className="page-section">

                <Link

                    to="/placements"

                    className="back-link"

                >

                    <ArrowLeft
                        size={18}
                        aria-hidden="true"
                    />

                    Back to placements

                </Link>


                <ErrorState

                    title="Invalid placement ID"

                    message="The requested placement identifier is invalid."

                />

            </section>
        );
    }


    return (

        <PlacementDetailContent

            key={placementId}

            placementId={placementId}

        />
    );
}


function PlacementDetailContent({

    placementId

}) {

    const [selectionMessage, setSelectionMessage] = useState("");

    const loader = useCallback(

        signal =>

            getPlacementDetails(
                placementId,
                signal
            ),

        [placementId]
    );


    const {

        data: placement,

        status,

        error,

        reload

    } = useAsyncData(loader);

    function handleSelectionSuccess(result) {

        const message = result.message ||
            `${result.studentName || "Student"} selected successfully.`;

        const updated = result.otherApplicationsUpdated;

        setSelectionMessage(

            Number.isInteger(updated)

                ? `${message} Other applications updated: ${updated}.`

                : message
        );

        reload();
    }


    function handleManualRefresh() {

        setSelectionMessage("");

        reload();
    }

    return (

        <section className="page-section">

            <Link

                to="/placements"

                className="back-link"

            >

                <ArrowLeft

                    size={18}

                    aria-hidden="true"

                />

                Back to placements

            </Link>

            {selectionMessage && (

                <div className="success-alert" role="status">
                
                    <CheckCircle2
                        size={22}
                        aria-hidden="true"
                    />

                    <p>{selectionMessage}</p>

                    <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => setSelectionMessage("")}
                    >
                        Dismiss
                    </button>

                </div>
        )}


            {status === "loading" && (

                <LoadingSpinner

                    message="Loading placement details..."

                />
            )}


            {status === "error" && (

                <ErrorState

                    title={

                        error?.status === 404

                            ? "Placement not found"

                            : "Unable to load placement details"
                    }

                    message={error?.message}

                    onRetry={

                        error?.status === 404

                            ? undefined

                            : reload
                    }

                />
            )}


            {status === "success" && placement && (

                <>

                    {/* Organization and profile */}

                    <section className="card offer-overview">

                        <div className="offer-overview-top">

                            <div className="offer-identity">

                                <div className="offer-icon">

                                    <Building2

                                        size={34}

                                        aria-hidden="true"

                                    />

                                </div>


                                <div>

                                    <p className="eyebrow">

                                        OFFER #{placement.placementId}

                                    </p>

                                    <h1>

                                        {placement.profile}

                                    </h1>

                                    <p className="offer-organization">

                                        {placement.organisationName}

                                    </p>

                                </div>

                            </div>


                            <div className="offer-actions">

                                <StatusBadge

                                    tone={
                                        placement.intakeFull

                                            ? "danger"

                                            : "success"
                                    }

                                >

                                    {placement.intakeFull

                                        ? "Intake full"

                                        : "Intake available"
                                    }

                                </StatusBadge>


                                <button

                                    type="button"

                                    className="btn btn-secondary"

                                    onClick={handleManualRefresh}

                                >

                                    <RefreshCw

                                        size={16}

                                        aria-hidden="true"

                                    />

                                    Refresh

                                </button>

                            </div>

                        </div>


                        {placement.organisationAddress && (

                            <p className="offer-address">

                                <MapPin

                                    size={17}

                                    aria-hidden="true"

                                />

                                {placement.organisationAddress}

                            </p>
                        )}


                        <div className="offer-description">

                            <h2>Job description</h2>

                            <p>

                                {placement.description ||

                                    "No description provided."
                                }

                            </p>

                        </div>


                        <IntakeProgress

                            intake={placement.intake}

                            selectedCount={
                                placement.selectedCount
                            }

                            remainingIntake={
                                placement.remainingIntake
                            }

                            intakeFull={placement.intakeFull}

                        />

                    </section>


                    {/* Offer statistics */}

                    <section

                        className="statistics-grid"

                        aria-label="Offer statistics"

                    >

                        <StatCard

                            label="Total intake"

                            value={placement.intake}

                            icon={<Users size={22} />}

                            description={
                                `${placement.remainingIntake} positions remaining`
                            }

                        />


                        <StatCard

                            label="Selected students"

                            value={placement.selectedCount}

                            icon={<UserCheck size={22} />}

                        />


                        <StatCard

                            label="Eligible students"

                            value={placement.eligibleCount}

                            icon={<GraduationCap size={22} />}

                        />


                        <StatCard

                            label="Applicants"

                            value={placement.applicantCount}

                            icon={<ClipboardList size={22} />}

                        />

                    </section>


                    {/* Eligibility criteria */}

                    <EligibilityCriteria

                        placement={placement}

                    />


                    {/* Student selection placeholder */}

                    <StudentSelectionSection
                        placement={placement}
                        onSelected={handleSelectionSuccess}
                        onRefreshPlacement={handleManualRefresh}
                    />

                </>
            )}

        </section>
    );
}
