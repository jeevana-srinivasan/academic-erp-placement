export function calculatePlacementStatistics(placements) {

    return placements.reduce(

        (statistics, placement) => ({

            totalOffers:
                statistics.totalOffers + 1,

            totalIntake:
                statistics.totalIntake + placement.intake,

            selectedCount:
                statistics.selectedCount +
                placement.selectedCount,

            remainingIntake:
                statistics.remainingIntake +
                placement.remainingIntake

        }),

        {
            totalOffers: 0,
            totalIntake: 0,
            selectedCount: 0,
            remainingIntake: 0
        }
    );
}


export function filterAndSortPlacements(

    placements,

    {
        search = "",
        availability = "ALL",
        sortBy = "DEFAULT"
    } = {}

) {

    const query = search.trim().toLowerCase();


    const filtered = placements.filter(placement => {

        const searchableText =

            `${placement.organisationName} ${placement.profile}`

                .toLowerCase();


        const matchesSearch =
            searchableText.includes(query);


        const matchesAvailability =

            availability === "ALL" ||

            (
                availability === "OPEN" &&
                !placement.intakeFull
            ) ||

            (
                availability === "FULL" &&
                placement.intakeFull
            );


        return matchesSearch && matchesAvailability;
    });


    switch (sortBy) {

        case "NAME":

            return filtered.sort((a, b) =>

                a.organisationName.localeCompare(
                    b.organisationName
                ) ||

                a.profile.localeCompare(b.profile)
            );


        case "REMAINING":

            return filtered.sort((a, b) =>

                b.remainingIntake - a.remainingIntake ||

                a.placementId - b.placementId
            );


        case "CGPA":

            return filtered.sort((a, b) =>

                (b.minimumGrade ?? -1) -

                (a.minimumGrade ?? -1) ||

                a.placementId - b.placementId
            );


        default:

            return filtered.sort(

                (a, b) =>
                    a.placementId - b.placementId
            );
    }
}