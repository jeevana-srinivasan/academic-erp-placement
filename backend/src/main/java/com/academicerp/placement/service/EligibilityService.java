
package com.academicerp.placement.service;

import com.academicerp.placement.entity.Placement;
import com.academicerp.placement.entity.PlacementFilter;
import com.academicerp.placement.entity.Student;

import com.academicerp.placement.service.model.EligibilityCriteria;
import com.academicerp.placement.service.model.EligibilityResult;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class EligibilityService {


    // --------------------------------------------------------
    // 1. Construct academic eligibility criteria
    // --------------------------------------------------------

    public EligibilityCriteria buildCriteria(
            Placement placement,
            List<PlacementFilter> filters
    ) {

        Set<Long> allowedDomainIds =
                new HashSet<>();

        Set<Long> allowedSpecialisationIds =
                new HashSet<>();

        for (PlacementFilter filter : filters) {

            if (filter.getDomain() != null) {

                allowedDomainIds.add(
                        filter.getDomain().getDomainId()
                );
            }

            if (filter.getSpecialisation() != null) {

                allowedSpecialisationIds.add(

                        filter.getSpecialisation()
                                .getSpecialisationId()
                );
            }
        }

        return new EligibilityCriteria(

                placement.getMinimumGrade(),

                allowedDomainIds,

                allowedSpecialisationIds
        );
    }


    // --------------------------------------------------------
    // 2. Evaluate all academic eligibility criteria
    // --------------------------------------------------------

    public EligibilityResult evaluate(
            Student student,
            EligibilityCriteria criteria
    ) {

        List<String> reasons =
                new ArrayList<>();

        evaluateGrade(
                student,
                criteria,
                reasons
        );

        evaluateDomain(
                student,
                criteria,
                reasons
        );

        evaluateSpecialisation(
                student,
                criteria,
                reasons
        );

        boolean eligible = reasons.isEmpty();

        return new EligibilityResult(
                eligible,
                reasons
        );
    }


    // --------------------------------------------------------
    // 3. Grade eligibility
    // --------------------------------------------------------

    private void evaluateGrade(
            Student student,
            EligibilityCriteria criteria,
            List<String> reasons
    ) {

        BigDecimal minimumGrade =
                criteria.minimumGrade();

        // No minimum grade restriction
        if (minimumGrade == null) {
            return;
        }

        BigDecimal cgpa = student.getCgpa();

        // Minimum grade exists but student CGPA is unavailable
        if (cgpa == null) {

            reasons.add(
                    "Student CGPA is unavailable"
            );

            return;
        }

        // Compare CGPA and minimum grade
        if (cgpa.compareTo(minimumGrade) < 0) {

            reasons.add(

                    "CGPA is below the minimum requirement of "

                            + minimumGrade.toPlainString()
            );
        }
    }


    // --------------------------------------------------------
    // 4. Domain eligibility
    // --------------------------------------------------------

    private void evaluateDomain(
            Student student,
            EligibilityCriteria criteria,
            List<String> reasons
    ) {

        Set<Long> allowedDomains =
                criteria.allowedDomainIds();

        // No domain restrictions
        if (allowedDomains.isEmpty()) {
            return;
        }

        if (student.getDomain() == null

                || student.getDomain().getDomainId() == null) {

            reasons.add(
                    "Student domain is unavailable"
            );

            return;
        }

        Long studentDomainId =
                student.getDomain().getDomainId();

        if (!allowedDomains.contains(studentDomainId)) {

            reasons.add(

                    "Student domain is not accepted for this placement"
            );
        }
    }


    // --------------------------------------------------------
    // 5. Specialisation eligibility
    // --------------------------------------------------------

    private void evaluateSpecialisation(
            Student student,
            EligibilityCriteria criteria,
            List<String> reasons
    ) {

        Set<Long> allowedSpecialisations =
                criteria.allowedSpecialisationIds();

        // No specialisation restrictions
        if (allowedSpecialisations.isEmpty()) {
            return;
        }

        if (student.getSpecialisation() == null

                || student.getSpecialisation()
                .getSpecialisationId() == null) {

            reasons.add(

                    "Student specialisation is unavailable"
            );

            return;
        }

        Long studentSpecialisationId =
                student.getSpecialisation()
                        .getSpecialisationId();

        if (!allowedSpecialisations.contains(
                studentSpecialisationId)) {

            reasons.add(

                    "Student specialisation is not accepted for this placement"
            );
        }
    }

}

