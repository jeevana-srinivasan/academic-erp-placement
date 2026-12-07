
import {
    Building2,
    GraduationCap,
    Users,
    ClipboardList,
    ArrowRight
} from "lucide-react";

import { Link } from "react-router-dom";

import StatusBadge from
    "../common/StatusBadge.jsx";

import IntakeProgress from
    "./IntakeProgress.jsx";

import {

    formatMinimumGrade

} from "../../utils/formatters.js";


export default function PlacementCard({

    placement

}) {

    return (

        <article className="card placement-card">

            {/* Organization and availability */}

            <div className="placement-card-top">

                <div className="organization-icon">

                    <Building2

                        size={26}

                        aria-hidden="true"

                    />

                </div>


                <StatusBadge

                    tone={
                        placement.intakeFull

                            ? "danger"

                            : "success"
                    }

                >

                    {placement.intakeFull

                        ? "Intake full"

                        : "Open"
                    }

                </StatusBadge>

            </div>


            {/* Offer identity */}

            <div className="placement-card-heading">

                <h2>

                    {placement.organisationName}

                </h2>

                <p>

                    {placement.profile}

                </p>

                <span className="placement-id">

                    Offer #{placement.placementId}

                </span>

            </div>


            {/* Academic and student information */}

            <div className="placement-metadata">

                <div className="placement-meta-row">

                    <GraduationCap

                        size={18}

                        aria-hidden="true"

                    />

                    <span>Minimum CGPA</span>

                    <strong>

                        {formatMinimumGrade(
                            placement.minimumGrade
                        )}

                    </strong>

                </div>


                <div className="placement-meta-row">

                    <Users

                        size={18}

                        aria-hidden="true"

                    />

                    <span>Eligible students</span>

                    <strong>

                        {placement.eligibleCount}

                    </strong>

                </div>


                <div className="placement-meta-row">

                    <ClipboardList

                        size={18}

                        aria-hidden="true"

                    />

                    <span>Applicants</span>

                    <strong>

                        {placement.applicantCount}

                    </strong>

                </div>

            </div>


            {/* Intake progress */}

            <IntakeProgress

                intake={placement.intake}

                selectedCount={placement.selectedCount}

                remainingIntake={
                    placement.remainingIntake
                }

                intakeFull={placement.intakeFull}

            />


            {/* View details */}

            <Link

                to={`/placements/${placement.placementId}`}

                className="btn btn-secondary placement-view-link"

                aria-label={
                    `View details for ${placement.organisationName} ${placement.profile}`
                }

            >

                View details

                <ArrowRight

                    size={17}

                    aria-hidden="true"

                />

            </Link>

        </article>
    );
}
