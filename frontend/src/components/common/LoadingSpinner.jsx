import { LoaderCircle } from "lucide-react";


export default function LoadingSpinner({

    message = "Loading...",

    fullPage = false

}) {

    return (

        <div

            className={
                fullPage
                    ? "loading-state loading-full-page"
                    : "loading-state"
            }

            role="status"

            aria-live="polite"

        >

            <LoaderCircle

                className="loading-icon"

                size={32}

                aria-hidden="true"

            />

            <p>{message}</p>

        </div>
    );
}