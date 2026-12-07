import { Inbox } from "lucide-react";


export default function EmptyState({

    title = "No records found",

    message,

    actionLabel,

    onAction

}) {

    return (

        <section className="card empty-state">

            <Inbox
                size={44}
                aria-hidden="true"
            />

            <h2>{title}</h2>

            {message && (

                <p className="text-muted">

                    {message}

                </p>
            )}

            {actionLabel && onAction && (

                <button

                    type="button"

                    className="btn btn-secondary"

                    onClick={onAction}

                >

                    {actionLabel}

                </button>
            )}

        </section>
    );
}