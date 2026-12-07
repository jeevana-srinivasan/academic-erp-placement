export default function StatCard({

    label,

    value,

    icon,

    description

}) {

    return (

        <article className="card stat-card">

            <div className="stat-top">

                <p className="stat-label">

                    {label}

                </p>

                {icon && (

                    <div

                        className="stat-icon"

                        aria-hidden="true"

                    >

                        {icon}

                    </div>
                )}

            </div>


            <p className="stat-value">

                {value}

            </p>


            {description && (

                <p className="stat-description">

                    {description}

                </p>
            )}

        </article>
    );
}