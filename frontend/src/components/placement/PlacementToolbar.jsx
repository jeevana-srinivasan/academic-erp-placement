
import {
    Search,
    RefreshCw
} from "lucide-react";


export default function PlacementToolbar({

    search,

    onSearchChange,

    availability,

    onAvailabilityChange,

    sortBy,

    onSortChange,

    visibleCount,

    totalCount,

    onReset,

    onRefresh

}) {

    return (

        <section

            className="card placement-toolbar"

            aria-label="Placement filters"

        >

            <div className="toolbar-heading">

                <div>

                    <h2>Placement offers</h2>

                    <p

                        className="text-muted"

                        aria-live="polite"

                    >

                        Showing {visibleCount} of {totalCount} offers

                    </p>

                </div>


                <button

                    type="button"

                    className="btn btn-secondary"

                    onClick={onRefresh}

                >

                    <RefreshCw

                        size={17}

                        aria-hidden="true"

                    />

                    Refresh

                </button>

            </div>


            <div className="toolbar-controls">

                <div className="form-field">

                    <label htmlFor="placement-search">

                        Search offers

                    </label>

                    <div className="search-field">

                        <Search

                            size={18}

                            aria-hidden="true"

                        />

                        <input

                            id="placement-search"

                            type="search"

                            placeholder="Organization or profile"

                            value={search}

                            onChange={event =>

                                onSearchChange(
                                    event.target.value
                                )
                            }

                        />

                    </div>

                </div>


                <div className="form-field">

                    <label htmlFor="availability">

                        Availability

                    </label>

                    <select

                        id="availability"

                        value={availability}

                        onChange={event =>

                            onAvailabilityChange(
                                event.target.value
                            )
                        }

                    >

                        <option value="ALL">

                            All offers

                        </option>

                        <option value="OPEN">

                            Open offers

                        </option>

                        <option value="FULL">

                            Intake full

                        </option>

                    </select>

                </div>


                <div className="form-field">

                    <label htmlFor="placement-sort">

                        Sort by

                    </label>

                    <select

                        id="placement-sort"

                        value={sortBy}

                        onChange={event =>

                            onSortChange(
                                event.target.value
                            )
                        }

                    >

                        <option value="DEFAULT">

                            Default order

                        </option>

                        <option value="NAME">

                            Organization A–Z

                        </option>

                        <option value="REMAINING">

                            Highest remaining intake

                        </option>

                        <option value="CGPA">

                            Highest minimum CGPA

                        </option>

                    </select>

                </div>


                <button

                    type="button"

                    className="btn btn-secondary"

                    onClick={onReset}

                >

                    Clear filters

                </button>

            </div>

        </section>
    );
}
