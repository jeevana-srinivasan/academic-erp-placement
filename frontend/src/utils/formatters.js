export function formatCgpa(value) {

    if (
        value === null ||
        value === undefined ||
        value === ""
    ) {
        return "—";
    }

    const number = Number(value);

    return Number.isFinite(number)
        ? number.toFixed(2)
        : "—";
}


export function formatMinimumGrade(value) {

    if (
        value === null ||
        value === undefined
    ) {
        return "No minimum";
    }

    return formatCgpa(value);
}


export function formatDomain(domain) {

    if (!domain) {
        return "—";
    }

    return domain.batch == null

        ? domain.program

        : `${domain.program} — ${domain.batch}`;
}


export function formatSpecialisation(specialisation) {

    return specialisation?.name || "—";
}


export function calculatePercentage(part, total) {

    if (!Number.isFinite(total) || total <= 0) {
        return 0;
    }

    const percentage = (part / total) * 100;

    if (!Number.isFinite(percentage)) {
        return 0;
    }

    return Math.min(
        100,
        Math.max(0, percentage)
    );
}