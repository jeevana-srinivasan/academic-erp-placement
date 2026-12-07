import StatusBadge from "../common/StatusBadge.jsx";

import {
    getApplicationLabel,
    getApplicationTone
} from "../../utils/studentUtils.js";


export function EligibilityStatus({ eligible }) {

    return (

        <StatusBadge tone={eligible ? "success" : "danger"}>

            {eligible ? "Eligible" : "Ineligible"}

        </StatusBadge>
    );
}


export function ApplicationStatus({ status }) {

    return (

        <StatusBadge tone={getApplicationTone(status)}>

            {getApplicationLabel(status)}

        </StatusBadge>
    );
}


export function PlacedStatus({ placed }) {

    return (

        <StatusBadge tone={placed ? "warning" : "neutral"}>

            {placed ? "Already placed" : "Not placed"}

        </StatusBadge>
    );
}