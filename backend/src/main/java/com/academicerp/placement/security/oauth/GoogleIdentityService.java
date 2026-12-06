package com.academicerp.placement.security.oauth;

import com.academicerp.placement.entity.Employee;

import com.academicerp.placement.enums.ErrorCode;

import com.academicerp.placement.repository.EmployeeRepository;

import com.academicerp.placement.security.EmployeeAccessValidator;
import com.academicerp.placement.security.EmployeeSecurityException;
import org.springframework.dao.DataIntegrityViolationException;

import com.academicerp.placement.security.model.EmployeeIdentity;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class GoogleIdentityService {

    private final EmployeeRepository employeeRepository;

    private final EmployeeAccessValidator accessValidator;


    @Transactional
    public EmployeeIdentity authenticateGoogleIdentity(
            String email,
            Boolean emailVerified,
            String subject
    ) {

        // 1. Require verified Google email

        if (!Boolean.TRUE.equals(emailVerified)

                || email == null

                || email.isBlank()) {

            throw new EmployeeSecurityException(

                    ErrorCode.GOOGLE_EMAIL_NOT_VERIFIED,

                    403,

                    "A verified Google email is required"
            );
        }


        // 2. Require a valid Google subject

        if (subject == null

                || subject.isBlank()

                || subject.length() > 255) {

            throw new EmployeeSecurityException(

                    ErrorCode.GOOGLE_AUTHENTICATION_FAILED,

                    401,

                    "Google identity is invalid"
            );
        }


        // 3. Normalize the verified email

        String normalizedEmail = email

                .strip()

                .toLowerCase(Locale.ROOT);


        // 4. Retrieve and lock registered employee

        Employee employee = employeeRepository

                .findByEmailForUpdate(normalizedEmail)

                .orElseThrow(() ->

                        new EmployeeSecurityException(

                                ErrorCode.EMPLOYEE_NOT_REGISTERED,

                                403,

                                "Google account is not authorized"
                        )
                );


        // 5. Validate current employee permissions

        accessValidator.validateAccess(employee);


        // 6. Associate Google identity on first login

        if (employee.getGoogleSubject() == null) {

            employee.setGoogleSubject(subject);

            try {

                employeeRepository.flush();

            } catch (DataIntegrityViolationException exception) {

                throw new EmployeeSecurityException(

                        ErrorCode.GOOGLE_IDENTITY_MISMATCH,

                        403,

                        "Google identity could not be linked to this employee"
                );
            }

        } else if (!subject.equals(
                employee.getGoogleSubject()
        )) {

            // 7. Prevent identity reassignment

            throw new EmployeeSecurityException(

                    ErrorCode.GOOGLE_IDENTITY_MISMATCH,

                    403,

                    "Google identity does not match the linked account"
            );
        }


        // 8. Return the required application identity

        return accessValidator.toIdentity(employee);
    }

}
