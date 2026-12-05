package com.academicerp.placement.service.model;

public record PlacementStatistics(

        long applicantCount,

        long eligibleCount,

        long selectedCount,

        long remainingIntake,

        boolean intakeFull

) {
}