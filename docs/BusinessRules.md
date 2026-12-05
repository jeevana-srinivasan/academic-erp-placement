# Placement Student Selection — Business Rules

## 1. Objective

Define the eligibility, application, filtering and selection rules for Academic ERP Use Case 8.6.

## 2. Authorization

- Admin and authorized Outreach employees can access placement functionality.
- Employee access management is restricted to Admin.
- Unregistered, disabled or unauthorized employees must be denied access.

## 3. Academic Eligibility

A student is academically eligible if all applicable criteria are satisfied:

- Student CGPA is greater than or equal to Placement.minimum_grade.
- Student domain belongs to the accepted domain set.
- Student specialisation belongs to the accepted specialisation set.

Eligibility = GradeOK AND DomainOK AND SpecialisationOK.

Multiple values within the same criterion use OR.

Different criteria use AND.

Stored Students.cgpa and Students.specialisation represent academic information supplied by other Academic ERP modules.

Eligibility is calculated dynamically.

## 4. Placement Filters

The existing Placement_Filter table from the Academic ERP UML will be retained.

Each filter record represents exactly one accepted domain or specialisation.

- A domain filter contains a domain ID and a NULL specialisation.
- A specialisation filter contains a specialisation ID and a NULL domain.
- Both attributes cannot be NULL.
- Both attributes cannot be populated simultaneously.
- Duplicate filters for the same placement are prohibited.

No domain filter records indicate unrestricted domains.

No specialisation filter records indicate unrestricted specialisations.

Placement.minimum_grade = NULL indicates no minimum grade restriction.

## 5. Application Status

Placement_Student.acceptance will support:

- APPLIED: Application submitted and awaiting selection.
- SELECTED: Student successfully selected for the offer.
- NOT_SELECTED: Application is no longer selectable because the student was selected for another offer.

NOT_APPLIED is a derived display status indicating that an application record does not exist.

INELIGIBLE is a derived eligibility result and is not a stored application status.

The student-facing application submission functionality is outside the scope of Use Case 8.6.

Applications will be populated through SQL seed scripts.

## 6. Placement Selection

A student can be selected only if:

1. The requesting employee is authenticated and authorized.
2. The placement and student exist.
3. The student has applied for the placement.
4. The application status is APPLIED.
5. The student satisfies all academic eligibility criteria.
6. The student has not already been placed.
7. The placement has remaining intake.

A student may apply to multiple placement offers but may be selected for only one.

## 7. Selection Updates

Successful selection must atomically:

- Set the selected application's acceptance to SELECTED.
- Set Students.placement_id to the selected placement ID.
- Set the student's other APPLIED applications to NOT_SELECTED.

Existing application records must not be deleted.

All updates must execute within one transaction.

## 8. Maximum Intake

Placement.intake represents the maximum number of students that can be selected for a placement offer.

- Maximum intake is mandatory for every placement offer.
- Intake must be a positive integer.
- NULL, zero and negative intake values are invalid.
- Unlimited intake is not supported.
- Selected count is calculated from applications whose acceptance is SELECTED.
- Remaining intake = Maximum intake - Selected count.
- Remaining intake is calculated dynamically and is not stored separately.
- Selection must be rejected when selected count is greater than or equal to maximum intake.
- Attempts to exceed maximum intake return HTTP 409 Conflict.
- Concurrent selection requests must not cause maximum intake to be exceeded.

The database will enforce intake validity using a NOT NULL constraint and a CHECK constraint requiring intake to be greater than zero.

## 9. Student Listing and Filtering

The displayed student population is the union of academically eligible students and applicants for the placement.

The interface will provide views for:

- All relevant students.
- Academically eligible students.
- Applicants.

Supported filters include:

- Student name.
- Roll number.
- Minimum and maximum CGPA.
- Domain.
- Specialisation.
- Application status.
- Academic eligibility.
- Placement status.
- Graduation year.

User-selected filters only narrow displayed results and cannot override placement eligibility requirements.

## 10. Database Integrity

The database design must enforce:

- Primary keys and foreign keys.
- Unique student roll numbers and email addresses.
- Unique employee email addresses.
- Unique application per student-placement combination.
- At most one SELECTED application per student.
- Valid CGPA values.
- Valid intake values.
- Valid application statuses.
- Valid and non-duplicate placement filters.

## 11. Transaction and Concurrency Rules

- Lock relevant placement and student records.
- Use a consistent locking order.
- Recheck eligibility, application status and remaining intake within the transaction.
- Prevent simultaneous selections from exceeding intake.
- Prevent simultaneous selections of the same student for different offers.
- Roll back all changes if selection fails.

## 12. Exception Handling

Refer to ExceptionHandling.md for the complete error-handling convention.

Eligibility violations return HTTP 422.

Conflicts involving application state, existing placement or maximum intake return HTTP 409.

Expected failures must not produce unexpected HTTP 500 responses.

## 13. Design Assumptions

- Domain and specialisation filters represent independent sets rather than specific domain-specialisation pairs.
- Only eligible applicants can be selected.
- Each student can have only one final placement.
- Remaining pending applications become NOT_SELECTED after selection.
- NULL eligibility criteria indicate no restrictions.
- NULL intake represents unlimited intake.
- The Academic ERP UML is preserved wherever possible.
- Supporting data from other Academic ERP modules is populated through SQL scripts.