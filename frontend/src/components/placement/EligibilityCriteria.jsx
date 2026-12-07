
import {
    GraduationCap,
    BookOpen,
    Layers
} from "lucide-react";

import {

    formatMinimumGrade,

    formatDomain,

    formatSpecialisation

} from "../../utils/formatters.js";


export default function EligibilityCriteria({

    placement

}) {

    const domains =
        placement.allowedDomains ?? [];

    const specialisations =
        placement.allowedSpecialisations ?? [];


    return (

        <section className="card eligibility-card">

            <div className="section-title">

                <GraduationCap

                    size={23}

                    aria-hidden="true"

                />

                <h2>

                    Academic eligibility criteria

                </h2>

            </div>


            <div className="eligibility-grid">

                {/* Minimum grade */}

                <div className="criterion">

                    <div className="criterion-label">

                        <GraduationCap

                            size={18}

                            aria-hidden="true"

                        />

                        <h3>Minimum CGPA</h3>

                    </div>

                    <p className="criterion-value">

                        {formatMinimumGrade(
                            placement.minimumGrade
                        )}

                    </p>

                </div>


                {/* Allowed domains */}

                <div className="criterion">

                    <div className="criterion-label">

                        <BookOpen

                            size={18}

                            aria-hidden="true"

                        />

                        <h3>Allowed domains</h3>

                    </div>


                    {domains.length === 0 ? (

                        <p className="text-muted">

                            All domains allowed

                        </p>

                    ) : (

                        <ul className="criteria-list">

                            {domains.map(domain => (

                                <li

                                    key={domain.domainId}

                                    className="criteria-chip"

                                >

                                    {formatDomain(domain)}

                                </li>
                            ))}

                        </ul>
                    )}

                </div>


                {/* Allowed specialisations */}

                <div className="criterion">

                    <div className="criterion-label">

                        <Layers

                            size={18}

                            aria-hidden="true"

                        />

                        <h3>

                            Allowed specialisations

                        </h3>

                    </div>


                    {specialisations.length === 0 ? (

                        <p className="text-muted">

                            All specialisations allowed

                        </p>

                    ) : (

                        <ul className="criteria-list">

                            {specialisations.map(
                                specialisation => (

                                    <li

                                        key={
                                            specialisation.specialisationId
                                        }

                                        className="criteria-chip"

                                    >

                                        {formatSpecialisation(
                                            specialisation
                                        )}

                                    </li>
                                )
                            )}

                        </ul>
                    )}

                </div>

            </div>


            <p className="eligibility-note">

                Students must satisfy all applicable
                academic restrictions. Final eligibility
                and selection decisions are validated
                by the backend.

            </p>

        </section>
    );
}
