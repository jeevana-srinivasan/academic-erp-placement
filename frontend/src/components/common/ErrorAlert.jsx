import {
    CircleAlert,
    X
} from "lucide-react";


export default function ErrorAlert({

    message,

    onDismiss

}) {

    if (!message) {
        return null;
    }

    return (

        <div className="error-alert" role="alert">

            <CircleAlert

                size={20}

                aria-hidden="true"

            />

            <p>{message}</p>

            {onDismiss && (

                <button

                    type="button"

                    className="icon-button"

                    aria-label="Dismiss error"

                    onClick={onDismiss}

                >

                    <X size={18} aria-hidden="true" />

                </button>
            )}

        </div>
    );
}