package com.example.MovieBooking.theater.service;


import com.example.MovieBooking.exception.*;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.theater.dto.CreateTheaterRequest;
import com.example.MovieBooking.theater.dto.UpdateCancellationPolicyRequest;
import com.example.MovieBooking.theater.dto.UpdateTheaterRequest;
import com.example.MovieBooking.theater.dto.TheaterResponse;
import com.example.MovieBooking.theater.entity.Theater;
import com.example.MovieBooking.theater.enums.TheaterStatus;
import com.example.MovieBooking.theater.mapper.TheaterMapper;
import com.example.MovieBooking.theater.repository.TheaterRepository;

import com.example.MovieBooking.user.entity.Manager;
import com.example.MovieBooking.user.enums.Role;
import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.user.repository.ManagerRepository;
import com.example.MovieBooking.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j

public class TheaterServiceImpl implements TheaterService {

    private final TheaterRepository theaterRepository;
    private final ManagerRepository managerRepository;
    private final TheaterMapper theaterMapper;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;
    @Override
    @Transactional

    public TheaterResponse createTheater(
            CreateTheaterRequest request
    ) {

        String name = request.name().trim();
        String city = request.city().trim();

        if (theaterRepository
                .existsByNameIgnoreCaseAndCityIgnoreCase(
                        name,
                        city
                )) {

            throw new ResourceConflictException(
                    "A theater with this name already exists in this city"
            );
        }

        // 1. Create theater
        Theater theater =
                theaterMapper.toEntity(request);

        Theater savedTheater =
                theaterRepository.save(theater);

        // 2. Check manager email
        String email =
                request.manager()
                        .email()
                        .trim()
                        .toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {

            throw new ResourceConflictException(
                    "An account with this email already exists"
            );
        }

        // 3. Create User
        User user = User.builder()
                .firstName(
                        request.manager()
                                .firstName()
                                .trim()
                )
                .lastName(
                        request.manager()
                                .lastName()
                                .trim()
                )
                .email(email)
                .phone(
                        request.manager()
                                .phone()
                                .trim()
                )
                .password(
                        passwordEncoder.encode(
                                request.manager().password()
                        )
                )
                .role(Role.MANAGER)
                .enabled(true)
                .build();

        User savedUser =
                userRepository.save(user);

        // 4. Create Manager
        Manager manager = Manager.builder()
                .user(savedUser)
                .theater(savedTheater)
                .build();

        Manager savedManager =
                managerRepository.save(manager);

        // 5. Set manager on theater for response
        savedTheater.setManager(savedManager);

        log.info(
                "Theater and manager created successfully. Theater ID: {}, Manager ID: {}",
                savedTheater.getId(),
                savedManager.getId()
        );

        return theaterMapper.toResponse(savedTheater);
    }
    @Override
    public TheaterResponse getTheaterById(Long id) {


        Theater theater = findTheater(id);

        return theaterMapper.toResponse(theater);
    }



    @Override
    public List<TheaterResponse> getAllTheaters() {


        List<Theater> theaters =
                theaterRepository.findAll();

        if (theaters.isEmpty()) {

            log.warn("No theaters found in the database");

        }

        return theaters
                .stream()
                .map(theaterMapper::toResponse)
                .toList();
    }

    @Override
    public List<TheaterResponse> getActiveTheaters() {


        List<Theater> theaters =
                theaterRepository
                        .findByStatus(TheaterStatus.ACTIVE);

        if (theaters.isEmpty()) {

            log.warn("No active theaters found");

        } else {

            log.debug(
                    "Found {} active theaters",
                    theaters.size()
            );
        }

        return theaters
                .stream()
                .map(theaterMapper::toResponse)
                .toList();
    }
    @Override

    public List<TheaterResponse> getTheatersByCity(
            String city
    ) {
;

        String cityName = city.trim();



        List<Theater> theaters =
                theaterRepository
                        .findByCityIgnoreCase(cityName);

        if (theaters.isEmpty()) {

            log.warn(
                    "No theaters found in city: {}",
                    cityName
            );

        } else {

            log.debug(
                    "Found {} theaters in city: {}",
                    theaters.size(),
                    cityName
            );
        }


        return theaters
                .stream()
                .map(theaterMapper::toResponse)
                .toList();
    }


    @Override
    @Transactional
    public TheaterResponse updateTheater(
            Long id,
            UpdateTheaterRequest request
    ) {


        Theater theater = findTheater(id);


        theaterMapper.updateEntity(
                theater,
                request
        );



        log.debug(
                "Updated theater. ID: {}, Name: {}, City: {}",
                theater.getId(),
                theater.getName(),
                theater.getCity()
        );

        return theaterMapper.toResponse(theater);
    }

    @Override
    @Transactional
    public TheaterResponse updateCancellationPolicy(
            Long id,
            UpdateCancellationPolicyRequest request
    ) {

        Theater theater = findTheater(id);

        log.debug(
                "Current cancellation policy. Theater ID: {}, Allowed: {}, Deadline: {}, Refund: {}%",
                id,
                theater.getCancellationAllowed(),
                theater.getCancellationDeadlineMinutes(),
                theater.getRefundPercentage()
        );

              theaterMapper.updateCancellationPolicy(
                theater,
                request
        );

        log.info(
                "Cancellation policy updated successfully. Theater ID: {}",
                id
        );



        return theaterMapper.toResponse(theater);
    }

//
//     @Override
//
//    public TheaterResponse updateManager(
//            Long theaterId,
//            Long managerId
//    ) {
//        Theater theater = findTheater(theaterId);
//
//        // Validate new manager
//        User newManager =
//                getValidManager(managerId);
//
//        // Same manager already assigned
//        if (theater.getManager() != null &&
//                theater.getManager()
//                        .getId()
//                        .equals(managerId)) {
//
//            log.warn(
//                    "Manager update skipped. Manager ID: {} is already assigned to theater ID: {}",
//                    managerId,
//                    theaterId
//            );
//
//            return theaterMapper.toResponse(theater);
//        }
//
//        Long oldManagerId =
//                theater.getManager() != null
//                        ? theater.getManager().getId()
//                        : null;
//
//        theater.setManager(newManager);
//
//        log.info(
//                "Theater manager updated successfully. Theater ID: {}, Old manager ID: {}, New manager ID: {}",
//                theaterId,
//                oldManagerId,
//                managerId
//        );
//
//
//        return theaterMapper.toResponse(theater);
//    }

    @Override

    public void activateTheater(Long id) {

        Theater theater = findTheater(id);

        if (theater.getStatus() == TheaterStatus.ACTIVE) {

            log.warn(
                    "Theater activation skipped. Theater ID: {} is already ACTIVE",
                    id
            );

            return;
        }

        TheaterStatus oldStatus =
                theater.getStatus();

        theater.setStatus(
                TheaterStatus.ACTIVE
        );

        log.info(
                "Theater activated successfully. Theater ID: {}, Old status: {}, New status: ACTIVE",
                id,
                oldStatus
        );
    }

    @Override
    public void deactivateTheater(Long id) {

        log.trace(
                "Entering deactivateTheater(). Theater ID: {}",
                id
        );

        log.info(
                "Deactivating theater. Theater ID: {}",
                id
        );

        Theater theater = findTheater(id);

        if (theater.getStatus() == TheaterStatus.INACTIVE) {

            log.warn(
                    "Theater deactivation skipped. Theater ID: {} is already INACTIVE",
                    id
            );

            return;
        }

        TheaterStatus oldStatus =
                theater.getStatus();

        theater.setStatus(
                TheaterStatus.INACTIVE
        );

        log.info(
                "Theater deactivated successfully. Theater ID: {}, Old status: {}, New status: INACTIVE",
                id,
                oldStatus
        );

        log.trace(
                "Exiting deactivateTheater(). Theater ID: {}",
                id
        );

        theaterRepository.save(theater);
    }

    @Override
@Transactional
    public void suspendTheater(Long id) {

        log.trace(
                "Entering suspendTheater(). Theater ID: {}",
                id
        );

        log.info(
                "Suspending theater. Theater ID: {}",
                id
        );

        Theater theater = findTheater(id);

        if (theater.getStatus() == TheaterStatus.SUSPENDED) {

            log.warn(
                    "Theater suspension skipped. Theater ID: {} is already SUSPENDED",
                    id
            );

            return;
        }

        TheaterStatus oldStatus =
                theater.getStatus();

        theater.setStatus(
                TheaterStatus.SUSPENDED
        );

        log.info(
                "Theater suspended successfully. Theater ID: {}, Old status: {}, New status: SUSPENDED",
                id,
                oldStatus
        );

        log.trace(
                "Exiting suspendTheater(). Theater ID: {}",
                id
        );
    }

 
    // FIND THEATER 

    private Theater findTheater(Long id) {

        log.debug(
                "Searching for theater. Theater ID: {}",
                id
        );

        return theaterRepository
                .findById(id)
                .orElseThrow(() -> {

                    log.warn(
                            "Theater not found. Theater ID: {}",
                            id
                    );

                    return new ResourceNotFoundException(
                            "Theater not found with id: " + id
                    );
                });
    }

 
    // VALIDATE MANAGER 

//    private Manager getValidManager(Long managerId) {
//
//        log.trace(
//                "Entering getValidManager(). Manager ID: {}",
//                managerId
//        );
//
//        log.debug(
//                "Validating manager. Manager ID: {}",
//                managerId
//        );
//
//        Manager manager =
//                managerRepository
//                        .findById(managerId)
//                        .orElseThrow(() -> {
//
//                            log.warn(
//                                    "Manager validation failed. Manager not found. Manager ID: {}",
//                                    managerId
//                            );
//
//                            return new ResourceNotFoundException(
//                                    "Manager not found with id: " + managerId
//                            );
//                        });
//
//
//        if (!manager.getUser().isEnabled()) {
//
//            log.warn(
//                    "Manager validation failed. Manager ID: {} is disabled",
//                    managerId
//            );
//
//            throw new ResourceConflictException(
//                    "Selected manager is disabled"
//            );
//        }
//
//
//
//        // Manager already assigned to another theater
//        theaterRepository
//                .findByManagerId(managerId)
//                .ifPresent(theater -> {
//
//                    log.warn(
//                            "Manager assignment rejected. Manager ID: {} is already assigned to theater ID: {}",
//                            managerId,
//                            theater.getId()
//                    );
//
//                    throw new ResourceConflictException(
//                            "This manager is already assigned to a theater"
//                    );
//                });
//
//        log.debug(
//                "Manager validation successful. Manager ID: {}",
//                managerId
//        );
//
//        log.trace(
//                "Exiting getValidManager(). Manager ID: {}",
//                managerId
//        );
//
//        return manager;
//    }
}