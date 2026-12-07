import {
    Users,
    ShieldCheck,
    ShieldOff,
    UserCog
} from "lucide-react";

import StatCard from "../common/StatCard.jsx";


export default function EmployeeStats({ statistics }) {

    return (

        <section
            className="statistics-grid"
            aria-label="Employee statistics"
        >

            <StatCard
                label="Total employees"
                value={statistics.total}
                icon={<Users size={22} />}
                description="Registered employee records"
            />

            <StatCard
                label="Access enabled"
                value={statistics.enabled}
                icon={<ShieldCheck size={22} />}
                description="Accounts enabled in the portal"
            />

            <StatCard
                label="Access disabled"
                value={statistics.disabled}
                icon={<ShieldOff size={22} />}
                description="Accounts without application access"
            />

            <StatCard
                label="Administrators"
                value={statistics.admins}
                icon={<UserCog size={22} />}
                description="Employees with the Admin role"
            />

        </section>
    );
}