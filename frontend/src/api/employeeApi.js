import { apiRequest } from "./apiClient.js";


/* Retrieve employees — ADMIN only */

export function getEmployees(signal) {

    return apiRequest(
        "/admin/employees",
        { signal }
    );
}


/* Enable or disable employee access — ADMIN only */

export function updateEmployeeAccess(

    employeeId,

    enabled

) {

    return apiRequest(

        `/admin/employees/${employeeId}/access`,

        {
            method: "PATCH",

            body: {
                enabled
            }
        }
    );
}