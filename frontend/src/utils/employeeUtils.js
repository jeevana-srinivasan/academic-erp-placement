export function calculateEmployeeStatistics(employees) {

    return {
        total: employees.length,

        enabled: employees.filter(
            employee => employee.accessEnabled
        ).length,

        disabled: employees.filter(
            employee => !employee.accessEnabled
        ).length,

        admins: employees.filter(
            employee => employee.role === "ADMIN"
        ).length
    };
}


export function filterEmployees(
    employees,
    {
        search = "",
        access = "ALL",
        role = "ALL"
    } = {}
) {

    const query = search.trim().toLowerCase();

    return employees.filter(employee => {

        const searchableText = [
            employee.fullName,
            employee.email,
            employee.departmentName,
            employee.title
        ]
            .filter(Boolean)
            .join(" ")
            .toLowerCase();

        const matchesSearch =
            searchableText.includes(query);

        const matchesAccess =
            access === "ALL" ||

            (
                access === "ENABLED" &&
                employee.accessEnabled
            ) ||

            (
                access === "DISABLED" &&
                !employee.accessEnabled
            );

        const matchesRole =
            role === "ALL" ||
            employee.role === role;

        return (
            matchesSearch &&
            matchesAccess &&
            matchesRole
        );

    }).sort((a, b) =>
        a.employeeId - b.employeeId
    );
}


export function getAccessRestriction(
    employee,
    currentEmployeeId
) {

    if (employee.accessEnabled) {

        if (
            String(employee.employeeId) ===
            String(currentEmployeeId)
        ) {

            return "You cannot disable your own account.";
        }

        return "";
    }


    if (employee.role === "ADMIN") {
        return "";
    }


    if (
        employee.role === "USER" &&
        employee.departmentName === "Outreach"
    ) {
        return "";
    }


    return "Only authorized Outreach users or administrators can be enabled.";
}


export function getEmployeeInitials(employee) {

    return [
        employee.firstName?.charAt(0),
        employee.lastName?.charAt(0)
    ]
        .filter(Boolean)
        .join("")
        .toUpperCase() || "E";
}