package com.roomio.authentication.service;

import com.roomio.authentication.dto.RegistrationRequest;
import com.roomio.authentication.dto.RegistrationResponse;
import com.roomio.authentication.repository.OwnerProfileRepository;
import com.roomio.authentication.repository.StudentProfileRepository;
import com.roomio.authentication.repository.UserRepository;
import com.roomio.owner.entity.OwnerProfile;
import com.roomio.owner.enums.OwnerVerificationStatus;
import com.roomio.role.entity.Role;
import com.roomio.role.enums.RoleName;
import com.roomio.role.repository.RoleRepository;
import com.roomio.student.entity.StudentProfile;
import com.roomio.user.entity.User;
import com.roomio.user.enums.UserStatus;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Locale;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentProfileRepository studentRepository;
    private final OwnerProfileRepository ownerRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;

    public RegistrationService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            StudentProfileRepository studentRepository,
            OwnerProfileRepository ownerRepository,
            PasswordEncoder passwordEncoder,
            EmailVerificationService emailVerificationService) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.studentRepository = studentRepository;
        this.ownerRepository = ownerRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
    }

    @Transactional
    public RegistrationResponse register(RegistrationRequest request) {

        String email = request.getEmail().trim()
                .toLowerCase(Locale.ROOT);

        // 1. Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        // 2. Allow only Student and Owner
        if (request.getRole() != RoleName.ROLE_STUDENT
                && request.getRole() != RoleName.ROLE_OWNER) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid registration role"
            );
        }

        // 3. Validate role-specific details
        if (request.getRole() == RoleName.ROLE_OWNER
                && request.getOwnerType() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Owner type is required"
            );
        }

        // 4. Find selected role
        Role role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Default role not found"
                ));

        // 5. Create User
        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPhone(request.getPhone());
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        user.setEmailVerified(false);
        user.setAccountStatus(UserStatus.PENDING);

        user.setRoles(new HashSet<>());
        user.getRoles().add(role);

        User savedUser = userRepository.save(user);

        // 6. Create appropriate profile
        if (request.getRole() == RoleName.ROLE_STUDENT) {

            StudentProfile student = new StudentProfile();

            student.setUser(savedUser);
            student.setCollegeName(request.getCollegeName());
            student.setCourse(request.getCourse());
            student.setStudyYear(request.getStudyYear());

            studentRepository.save(student);

        } else {

            OwnerProfile owner = new OwnerProfile();

            owner.setUser(savedUser);
            owner.setOwnerType(request.getOwnerType());
            owner.setBusinessName(request.getBusinessName());
            owner.setAddress(request.getAddress());
            owner.setVerificationStatus(
                    OwnerVerificationStatus.PENDING
            );

            ownerRepository.save(owner);
        }

        // 7. Send verification email
        emailVerificationService.sendVerificationEmail(savedUser);

        // 8. Return safe response
        return new RegistrationResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                request.getRole(),
                "Registration successful"
        );
    }
}
