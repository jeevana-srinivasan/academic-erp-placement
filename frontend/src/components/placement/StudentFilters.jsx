
import { useState } from "react";

import { Search, FilterX } from "lucide-react";

import {
    DEFAULT_STUDENT_FILTERS,
    validateStudentFilters,
    normalizeStudentFilters
} from "../../utils/studentUtils.js";

import {
    formatDomain
} from "../../utils/formatters.js";


export default function StudentFilters({
    filters,
    domains,
    specialisations,
    onApply
}) {

    const [draft, setDraft] = useState(filters);

    const [errors, setErrors] = useState({});


    function updateField(key, value) {

        setDraft(previous => ({
            ...previous,
            [key]: value
        }));

        setErrors(previous => ({
            ...previous,
            [key]: undefined
        }));
    }


    function handleSubmit(event) {

        event.preventDefault();

        const validationErrors =
            validateStudentFilters(draft);

        setErrors(validationErrors);

        if (Object.keys(validationErrors).length > 0) {
            return;
        }

        onApply(normalizeStudentFilters(draft));
    }


    function resetFilters() {

        const reset = {
            ...DEFAULT_STUDENT_FILTERS
        };

        setDraft(reset);

        setErrors({});

        onApply(reset);
    }


    function renderInput(
        key,
        label,
        options = {}
    ) {

        const {
            type = "text",
            placeholder,
            ...attributes
        } = options;

        return (

            <div className="form-field">

                <label htmlFor={`student-${key}`}>
                    {label}
                </label>

                <input
                    {...attributes}
                    id={`student-${key}`}
                    type={type}
                    placeholder={placeholder}
                    value={draft[key]}
                    aria-invalid={Boolean(errors[key])}
                    aria-describedby={
                        errors[key]
                            ? `student-${key}-error`
                            : undefined
                    }
                    onChange={event =>
                        updateField(key, event.target.value)
                    }
                />

                {errors[key] && (

                    <span
                        id={`student-${key}-error`}
                        className="field-error"
                        role="alert"
                    >
                        {errors[key]}
                    </span>
                )}

            </div>
        );
    }


    function renderSelect(key, label, options) {

        return (

            <div className="form-field">

                <label htmlFor={`student-${key}`}>
                    {label}
                </label>

                <select
                    id={`student-${key}`}
                    value={draft[key]}
                    onChange={event =>
                        updateField(key, event.target.value)
                    }
                >

                    {options.map(option => (

                        <option
                            key={option.value}
                            value={option.value}
                        >
                            {option.label}
                        </option>
                    ))}

                </select>

            </div>
        );
    }


    return (

        <form
            className="student-filter-form"
            onSubmit={handleSubmit}
            noValidate
        >

            <div className="student-view-options">

                {[
                    { value: "ALL", label: "All relevant" },
                    { value: "ELIGIBLE", label: "Eligible" },
                    { value: "APPLICANTS", label: "Applicants" }
                ].map(option => (

                    <button
                        key={option.value}
                        type="button"
                        aria-pressed={
                            draft.view === option.value
                        }
                        className={
                            draft.view === option.value
                                ? "student-view active-view"
                                : "student-view"
                        }
                        onClick={() =>
                            updateField("view", option.value)
                        }
                    >
                        {option.label}
                    </button>
                ))}

            </div>


            <div className="student-filter-grid">

                {renderInput(
                    "search",
                    "Search students",
                    {
                        type: "search",
                        placeholder: "Name or roll number",
                        maxLength: 100
                    }
                )}

                {renderInput(
                    "minCgpa",
                    "Minimum CGPA",
                    {
                        type: "number",
                        min: 0,
                        max: 10,
                        step: 0.01
                    }
                )}

                {renderInput(
                    "maxCgpa",
                    "Maximum CGPA",
                    {
                        type: "number",
                        min: 0,
                        max: 10,
                        step: 0.01
                    }
                )}

                {renderSelect(
                    "domainId",
                    "Domain",
                    [
                        { value: "", label: "All domains" },
                        ...domains.map(domain => ({
                            value: String(domain.domainId),
                            label: formatDomain(domain)
                        }))
                    ]
                )}

                {renderSelect(
                    "specialisationId",
                    "Specialisation",
                    [
                        {
                            value: "",
                            label: "All specialisations"
                        },
                        ...specialisations.map(spec => ({
                            value: String(spec.specialisationId),
                            label: spec.name
                        }))
                    ]
                )}

                {renderSelect(
                    "applicationStatus",
                    "Application status",
                    [
                        { value: "", label: "All statuses" },
                        { value: "APPLIED", label: "Applied" },
                        { value: "SELECTED", label: "Selected" },
                        {
                            value: "NOT_SELECTED",
                            label: "Not selected"
                        },
                        {
                            value: "NOT_APPLIED",
                            label: "Not applied"
                        }
                    ]
                )}

                {renderSelect(
                    "eligible",
                    "Academic eligibility",
                    [
                        { value: "", label: "All students" },
                        { value: "true", label: "Eligible" },
                        { value: "false", label: "Ineligible" }
                    ]
                )}

                {renderSelect(
                    "placed",
                    "Placement status",
                    [
                        { value: "", label: "All students" },
                        { value: "true", label: "Already placed" },
                        { value: "false", label: "Not placed" }
                    ]
                )}

                {renderInput(
                    "graduationYear",
                    "Graduation year",
                    {
                        type: "number",
                        min: 1900,
                        max: 2100,
                        step: 1
                    }
                )}

            </div>


            <div className="student-filter-actions">

                <button
                    type="submit"
                    className="btn btn-primary"
                >
                    <Search size={17} aria-hidden="true" />
                    Apply filters
                </button>

                <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={resetFilters}
                >
                    <FilterX size={17} aria-hidden="true" />
                    Reset filters
                </button>

            </div>

        </form>
    );
}
