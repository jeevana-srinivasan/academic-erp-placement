import { FileQuestion } from "lucide-react";

import { Link } from "react-router-dom";


export default function NotFoundPage() {

    return (

        <main className="centered-page">

            <section className="card message-card">

                <FileQuestion

                    size={52}

                    className="text-muted"

                    aria-hidden="true"

                />

                <p className="eyebrow">404 — NOT FOUND</p>

                <h1>Page not found</h1>

                <p className="text-muted">

                    The page you requested does not exist.

                </p>

                <Link

                    to="/"

                    className="btn btn-primary"

                >

                    Return to home

                </Link>

            </section>

        </main>
    );
}