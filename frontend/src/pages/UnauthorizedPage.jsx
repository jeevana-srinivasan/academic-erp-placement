import {
    ShieldAlert,
    ArrowLeft
} from "lucide-react";

import { Link } from "react-router-dom";


export default function UnauthorizedPage() {

    return (

        <main className="centered-page">

            <section className="card message-card">

                <ShieldAlert

                    size={52}

                    className="text-danger"

                    aria-hidden="true"

                />

                <p className="eyebrow">403 — FORBIDDEN</p>

                <h1>Access denied</h1>

                <p className="text-muted">

                    Your employee role does not permit
                    access to this page.

                </p>

                <Link

                    to="/placements"

                    className="btn btn-primary"

                >

                    <ArrowLeft

                        size={18}

                        aria-hidden="true"

                    />

                    Return to placements

                </Link>

            </section>

        </main>
    );
}