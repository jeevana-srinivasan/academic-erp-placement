
import { useState } from "react";

import {

    getPlacements

} from "../api/placementApi.js";

import useAsyncData from
    "../hooks/useAsyncData.js";

import {

    calculatePlacementStatistics,

    filterAndSortPlacements

} from "../utils/placementUtils.js";

import LoadingSpinner from
    "../components/common/LoadingSpinner.jsx";

import ErrorState from
    "../components/common/ErrorState.jsx";

import EmptyState from
    "../components/common/EmptyState.jsx";

import PlacementStats from
    "../components/placement/PlacementStats.jsx";

import PlacementToolbar from
    "../components/placement/PlacementToolbar.jsx";

import PlacementCard from
    "../components/placement/PlacementCard.jsx";


export default function PlacementDashboardPage() {

    // Retrieve actual backend data.

    const {

        data,

        status,

        error,

        reload

    } = useAsyncData(getPlacements);


    // Dashboard filter state.

    const [search, setSearch] =
        useState("");

    const [availability, setAvailability] =
        useState("ALL");

    const [sortBy, setSortBy] =
        useState("DEFAULT");


    function resetFilters() {

        setSearch("");

        setAvailability("ALL");

        setSortBy("DEFAULT");
    }


    // Derive dashboard information.

    const placements = data ?? [];

    const statistics =
        calculatePlacementStatistics(placements);


    const visiblePlacements =
        filterAndSortPlacements(

            placements,

            {
                search,

                availability,

                sortBy
            }
        );


    return (

        <section className="page-section">

            {/* Page heading */}

            <div className="page-heading">

                <p className="eyebrow">

                    WORKSPACE / PLACEMENTS

                </p>

                <h1>Placement Dashboard</h1>

                <p className="text-muted">

                    View organization offers and manage
                    student selections.

                </p>

            </div>


            {/* Loading */}

            {status === "loading" && (

                <LoadingSpinner

                    message="Loading placement offers..."

                />
            )}


            {/* Error */}

            {status === "error" && (

                <ErrorState

                    title="Unable to load placement offers"

                    message={error?.message}

                    onRetry={reload}

                />
            )}


            {/* Successful response */}

            {status === "success" && (

                <>

                    <PlacementStats

                        statistics={statistics}

                    />


                    <PlacementToolbar

                        search={search}

                        onSearchChange={setSearch}

                        availability={availability}

                        onAvailabilityChange={
                            setAvailability
                        }

                        sortBy={sortBy}

                        onSortChange={setSortBy}

                        visibleCount={
                            visiblePlacements.length
                        }

                        totalCount={placements.length}

                        onReset={resetFilters}

                        onRefresh={reload}

                    />


                    {placements.length === 0 ? (

                        <EmptyState

                            title="No placement offers"

                            message="No organization offers are currently available."

                            actionLabel="Refresh"

                            onAction={reload}

                        />

                    ) : visiblePlacements.length === 0 ? (

                        <EmptyState

                            title="No matching offers"

                            message="Try a different search term or change the availability filter."

                            actionLabel="Reset filters"

                            onAction={resetFilters}

                        />

                    ) : (

                        <div className="placement-grid">

                            {visiblePlacements.map(
                                placement => (

                                    <PlacementCard

                                        key={
                                            placement.placementId
                                        }

                                        placement={placement}

                                    />
                                )
                            )}

                        </div>
                    )}

                </>
            )}

        </section>
    );
}
