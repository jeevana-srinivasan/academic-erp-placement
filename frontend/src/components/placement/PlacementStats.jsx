import {
    BriefcaseBusiness,
    Users,
    UserCheck,
    ChartNoAxesCombined
} from "lucide-react";

import StatCard from "../common/StatCard.jsx";


export default function PlacementStats({

    statistics

}) {

    return (

        <section

            className="statistics-grid"

            aria-label="Placement statistics"

        >

            <StatCard

                label="Placement offers"

                value={statistics.totalOffers}

                icon={<BriefcaseBusiness size={22} />}

                description="Organization opportunities"

            />


            <StatCard

                label="Total intake"

                value={statistics.totalIntake}

                icon={<Users size={22} />}

                description="Available placement capacity"

            />


            <StatCard

                label="Selected students"

                value={statistics.selectedCount}

                icon={<UserCheck size={22} />}

                description="Confirmed selections"

            />


            <StatCard

                label="Remaining intake"

                value={statistics.remainingIntake}

                icon={<ChartNoAxesCombined size={22} />}

                description="Positions yet to be filled"

            />

        </section>
    );
}