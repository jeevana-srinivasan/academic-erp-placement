import {

    calculatePercentage

} from "../../utils/formatters.js";


export default function IntakeProgress({

    intake,

    selectedCount,

    remainingIntake,

    intakeFull

}) {

    const percentage = calculatePercentage(

        selectedCount,

        intake
    );


    return (

        <div className="intake-progress">

            <div className="intake-progress-label">

                <span>Intake utilization</span>

                <strong>

                    {selectedCount} / {intake}

                </strong>

            </div>


            <div

                className="progress-track"

                role="progressbar"

                aria-label="Intake utilization"

                aria-valuemin={0}

                aria-valuemax={100}

                aria-valuenow={Math.round(percentage)}

                aria-valuetext={
                    `${selectedCount} of ${intake} positions filled`
                }

            >

                <div

                    className={

                        intakeFull

                            ? "progress-fill progress-full"

                            : "progress-fill"
                    }

                    style={{
                        width: `${percentage}%`
                    }}

                />

            </div>


            <p className="intake-remaining">

                {remainingIntake} positions remaining

            </p>

        </div>
    );
}