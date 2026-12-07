import {
    RefreshCw,
    Search
} from "lucide-react";


export default function EmployeeToolbar({
    filters,
    onFilterChange,
    onReset,
    onRefresh,
    visibleCount,
    totalCount
}) {

    return (

        <section
            className="card employee-toolbar"
            aria-label="Employee filters"
        >

            <div className="toolbar-heading">

                <div>

                    <h2>Employee records</h2>

                    <p
                        className="text-muted"
                        aria-live="polite"
                    >
                        Showing {visibleCount} of {totalCount} employees
                    </p>

                </div>

                <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={onRefresh}
                >
                    <RefreshCw size={17} aria-hidden="true" />
                    Refresh
                </button>

            </div>


            <div className="toolbar-controls">

                <div className="form-field">

                    <label htmlFor="employee-search">
                        Search employees
                    </label>

                    <div className="search-field">

                        <Search size={18} aria-hidden="true" />

                        <input
                            id="employee-search"
                            type="search"
                            placeholder="Name, email or department"
                            value={filters.search}
                            onChange={event =>
                                onFilterChange(
                                    "search",
                                    event.target.value
                                )
                            }
                        />

                    </div>

                </div>


                <div className="form-field">

                    <label htmlFor="employee-access">
                        Access status
                    </label>

                    <select
                        id="employee-access"
                        value={filters.access}
                        onChange={event =>
                            onFilterChange(
                                "access",
                                event.target.value
                            )
                        }
                    >

                        <option value="ALL">
                            All employees
                        </option>

                        <option value="ENABLED">
                            Enabled
                        </option>

                        <option value="DISABLED">
                            Disabled
                        </option>

                    </select>

                </div>


                <div className="form-field">

                    <label htmlFor="employee-role">
                        Role
                    </label>

                    <select
                        id="employee-role"
                        value={filters.role}
                        onChange={event =>
                            onFilterChange(
                                "role",
                                event.target.value
                            )
                        }
                    >

                        <option value="ALL">
                            All roles
                        </option>

                        <option value="ADMIN">
                            Administrator
                        </option>

                        <option value="USER">
                            Normal User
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