export const EMPLOYEES = [

    {
        employeeId: 1,
        firstName: "Portal",
        lastName: "Admin",
        fullName: "Portal Admin",
        email: "admin@example.com",
        title: "Administrator",
        departmentId: 1,
        departmentName: "Administration",
        role: "ADMIN",
        accessEnabled: true,
        googleLinked: true
    },

    {
        employeeId: 2,
        firstName: "Outreach",
        lastName: "Employee",
        fullName: "Outreach Employee",
        email: "outreach@example.com",
        title: "Placement Officer",
        departmentId: 2,
        departmentName: "Outreach",
        role: "USER",
        accessEnabled: true,
        googleLinked: true
    },

    {
        employeeId: 3,
        firstName: "Meera",
        lastName: "Sharma",
        fullName: "Meera Sharma",
        email: "meera@example.com",
        title: "Employee",
        departmentId: 2,
        departmentName: "Outreach",
        role: "USER",
        accessEnabled: false,
        googleLinked: false
    },

    {
        employeeId: 4,
        firstName: "Arjun",
        lastName: "Rao",
        fullName: "Arjun Rao",
        email: "arjun@example.com",
        title: "Employee",
        departmentId: 3,
        departmentName: "Accounts",
        role: "USER",
        accessEnabled: false,
        googleLinked: false
    },

    {
        employeeId: 5,
        firstName: "Kavya",
        lastName: "Singh",
        fullName: "Kavya Singh",
        email: "kavya@example.com",
        title: "Employee",
        departmentId: 2,
        departmentName: "Outreach",
        role: "USER",
        accessEnabled: true,
        googleLinked: false
    }
];


export const ADMIN_EMPLOYEE = EMPLOYEES[0];

export const OUTREACH_EMPLOYEE = EMPLOYEES[1];