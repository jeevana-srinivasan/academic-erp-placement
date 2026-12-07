import {
    useCallback,
    useEffect,
    useRef
} from "react";

import { ExternalLink } from "lucide-react";

import {
    getStudentCv
} from "../../api/placementApi.js";

import useAsyncData from "../../hooks/useAsyncData.js";

import Modal from "../common/Modal.jsx";

import LoadingSpinner from "../common/LoadingSpinner.jsx";

import ErrorState from "../common/ErrorState.jsx";


function PdfPreview({ blob, studentName }) {

    const frameRef = useRef(null);

    const linkRef = useRef(null);


    useEffect(() => {

        const objectUrl = URL.createObjectURL(blob);

        const frame = frameRef.current;

        const link = linkRef.current;

        frame.src = objectUrl;

        link.href = objectUrl;


        return () => {

            frame.removeAttribute("src");

            link.removeAttribute("href");

            URL.revokeObjectURL(objectUrl);
        };

    }, [blob]);


    return (

        <div className="pdf-preview">

            <div className="pdf-toolbar">

                <p className="text-muted">

                    CV — {studentName}

                </p>

                <a
                    ref={linkRef}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="btn btn-secondary"
                    aria-label={`Open CV of ${studentName} in a new tab`}
                >

                    <ExternalLink
                        size={17}
                        aria-hidden="true"
                    />

                    Open PDF in new tab

                </a>

            </div>


            <iframe
                ref={frameRef}
                className="pdf-frame"
                title={`CV of ${studentName}`}
            />

        </div>
    );
}


export default function CvDialog({
    placementId,
    student,
    onClose
}) {

    const studentId = student.studentId;

    const loader = useCallback(

        signal => getStudentCv(
            placementId,
            studentId,
            signal
        ),

        [placementId, studentId]
    );


    const {
        data: pdf,
        status,
        error,
        reload
    } = useAsyncData(loader);


    return (

        <Modal
            title="Student CV"
            wide
            onClose={onClose}
        >

            {status === "loading" && (

                <LoadingSpinner
                    message="Retrieving CV..."
                />
            )}


            {status === "error" && (

                <ErrorState
                    title={
                        error?.status === 404
                            ? "CV unavailable"
                            : "Unable to retrieve CV"
                    }
                    message={error?.message}
                    onRetry={
                        error?.status === 404
                            ? undefined
                            : reload
                    }
                />
            )}


            {status === "success" && pdf && (

                <PdfPreview
                    blob={pdf}
                    studentName={student.fullName}
                />
            )}

        </Modal>
    );
}