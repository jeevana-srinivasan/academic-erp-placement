import {
    CircleAlert,
    RefreshCw
} from "lucide-react";


export default function ErrorState({

    title = "Something went wrong",

    message = "Please try again.",

    onRetry

}) {

    return (

        <section className="error-state" role="alert">

            <CircleAlert

                size={40}

                className="text-danger"

                aria-hidden="true"

            />

            <h2>{title}</h2>

            <p className="text-muted">

                {message}

            </p>

            {onRetry && (

                <button

                    type="button"

                    className="btn btn-primary"

                    onClick={onRetry}

                >

                    <RefreshCw

                        size={16}

                        aria-hidden="true"

                    />

                    Try again

                </button>
            )}

        </section>
    );
}