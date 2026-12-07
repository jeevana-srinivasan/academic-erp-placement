import {
    useEffect,
    useRef,
    useId
} from "react";

import { X } from "lucide-react";


export default function Modal({
    title,
    children,
    onClose,
    busy = false,
    wide = false
}) {

    const dialogRef = useRef(null);

    const titleId = useId();


    useEffect(() => {

        const dialog = dialogRef.current;

        if (!dialog.open) {
            dialog.showModal();
        }

        return () => {

            if (dialog.open) {
                dialog.close();
            }
        };

    }, []);


    function handleCancel(event) {

        event.preventDefault();

        if (!busy) {
            onClose();
        }
    }


    return (

        <dialog
            ref={dialogRef}
            className={
                wide
                    ? "modal modal-wide"
                    : "modal"
            }
            aria-labelledby={titleId}
            aria-busy={busy}
            onCancel={handleCancel}
        >

            <div className="modal-header">

                <h2 id={titleId}>{title}</h2>

                <button
                    type="button"
                    className="icon-button"
                    aria-label="Close dialog"
                    disabled={busy}
                    onClick={onClose}
                >
                    <X size={22} aria-hidden="true" />
                </button>

            </div>


            <div className="modal-body">

                {children}

            </div>

        </dialog>
    );
}