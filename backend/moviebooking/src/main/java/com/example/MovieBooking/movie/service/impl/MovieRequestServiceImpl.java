package com.example.MovieBooking.movie.service.impl;

import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.movie.dto.request.CreateMovieRR;
import com.example.MovieBooking.movie.dto.response.MovieRequestResponse;
import com.example.MovieBooking.movie.entity.Movie;
import com.example.MovieBooking.movie.entity.MovieRequest;
import com.example.MovieBooking.movie.enums.MovieRequestStatus;
import com.example.MovieBooking.movie.enums.MovieStatus;
import com.example.MovieBooking.movie.mapper.MovieRequestMapper;
import com.example.MovieBooking.movie.repository.MovieRepository;
import com.example.MovieBooking.movie.repository.MovieRequestRepository;
import com.example.MovieBooking.movie.service.MovieRequestService;
import com.example.MovieBooking.theater.entity.Theater;
import com.example.MovieBooking.user.entity.Manager;
import com.example.MovieBooking.user.enums.Role;
import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.user.repository.ManagerRepository;
import com.example.MovieBooking.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j

public class MovieRequestServiceImpl implements MovieRequestService {

    private final MovieRequestRepository movieRequestRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final MovieRequestMapper movieRequestMapper;
    private final ManagerRepository managerRepository;

    @Override
    @Transactional
    public MovieRequestResponse createRequest(
            CreateMovieRR request
    ) {

        User user = getCurrentUser();

        log.debug(
                "Create movie request received: {}",
                request
        );

        if (user.getRole() != Role.MANAGER) {

            log.warn(
                    "Movie request creation rejected. User ID: {}, role: {}",
                    user.getId(),
                    user.getRole()
            );

            throw new ResourceConflictException(
                    "Only managers can create movie requests"
            );
        }

        Manager manager =
                managerRepository
                        .findByUserId(user.getId())
                        .orElseThrow(() -> {

                            log.warn(
                                    "Manager record not found for User ID: {}",
                                    user.getId()
                            );

                            return new ResourceNotFoundException(
                                    "Manager profile not found"
                            );
                        });

        Theater theater = manager.getTheater();

        if (theater == null) {

            log.warn(
                    "Movie request creation rejected. Manager ID: {} is not assigned to a theatre",
                    manager.getId()
            );

            throw new ResourceNotFoundException(
                    "Manager is not assigned to a theatre"
            );
        }

        log.debug(
                "Manager {} is assigned to theatre {}",
                manager.getId(),
                theater.getId()
        );

        boolean exists =
                movieRequestRepository
                        .existsByManagerIdAndTheaterIdAndTitleIgnoreCaseAndStatus(
                                manager.getId(),
                                theater.getId(),
                                request.title().trim(),
                                MovieRequestStatus.PENDING
                        );

        if (exists) {

            log.warn(
                    "Duplicate movie request rejected. Manager ID: {}, theatre ID: {}, title: {}",
                    manager.getId(),
                    theater.getId(),
                    request.title()
            );

            throw new ResourceConflictException(
                    "A pending request for this movie already exists"
            );
        }

        MovieRequest movieRequest =
                movieRequestMapper.toEntity(
                        request,
                        manager,
                        theater
                );

        MovieRequest savedRequest =
                movieRequestRepository.save(movieRequest);

        log.info(
                "Movie request created successfully. Request ID: {}, manager ID: {}, title: {}",
                savedRequest.getId(),
                manager.getId(),
                savedRequest.getTitle()
        );

        return movieRequestMapper.toResponse(savedRequest);
    }
    @Override
    public MovieRequestResponse getRequestById(Long id) {

        MovieRequest request = findRequest(id);

        log.debug(
                "Movie request found. Request ID: {}, status: {}",
                request.getId(),
                request.getStatus()
        );

          return movieRequestMapper.toResponse(request);
    }

    @Override
    public List<MovieRequestResponse> getMyRequests() {


        User manager = getCurrentUser();

        List<MovieRequest> requests =
                movieRequestRepository
                        .findByManagerId(manager.getId());

        log.debug(
                "Found {} movie requests for manager ID: {}",
                requests.size(),
                manager.getId()
        );

        if (requests.isEmpty()) {

            log.warn(
                    "No movie requests found for manager ID: {}",
                    manager.getId()
            );
        }

        return requests
                .stream()
                .map(movieRequestMapper::toResponse)
                .toList();
    }

    @Override
    public List<MovieRequestResponse> getMyRequestsByStatus(
            MovieRequestStatus status
    ) {

        log.trace(
                "Entering getMyRequestsByStatus(). Status: {}",
                status
        );

        User manager = getCurrentUser();

        List<MovieRequest> requests =
                movieRequestRepository
                        .findByManagerIdAndStatus(
                                manager.getId(),
                                status
                        );

        log.debug(
                "Found {} movie requests for manager ID: {} with status: {}",
                requests.size(),
                manager.getId(),
                status
        );

        if (requests.isEmpty()) {

            log.warn(
                    "No movie requests found for manager ID: {}, status: {}",
                    manager.getId(),
                    status
            );
        }

        log.trace("Exiting getMyRequestsByStatus()");

        return requests
                .stream()
                .map(movieRequestMapper::toResponse)
                .toList();
    }


     
    // GET ALL REQUESTS
     

    @Override
    public List<MovieRequestResponse> getAllRequests() {



        List<MovieRequest> requests =
                movieRequestRepository.findAll();

        log.debug(
                "Found {} movie requests",
                requests.size()
        );

        if (requests.isEmpty()) {

            log.warn("No movie requests found");
        }

        log.trace("Exiting getAllRequests()");

        return requests
                .stream()
                .map(movieRequestMapper::toResponse)
                .toList();
    }


     
    // GET REQUESTS BY STATUS
     

    @Override
    public List<MovieRequestResponse> getRequestsByStatus(
            MovieRequestStatus status
    ) {



        List<MovieRequest> requests =
                movieRequestRepository
                        .findByStatus(status);


        if (requests.isEmpty()) {

            log.warn(
                    "No movie requests found with status: {}",
                    status
            );
        }

        log.trace("Exiting getRequestsByStatus()");

        return requests
                .stream()
                .map(movieRequestMapper::toResponse)
                .toList();
    }


     
    // APPROVE REQUEST
     

    @Override
    @Transactional
    public MovieRequestResponse approveRequest(
            Long requestId,
            String adminComment
    ) {

        log.trace(
                "Entering approveRequest(). Request ID: {}",
                requestId
        );

        User admin = getCurrentUser();

         if (admin.getRole() != Role.ADMIN) {

            log.warn(
                    "Movie request approval rejected. User ID: {}, role: {}, request ID: {}",
                    admin.getId(),
                    admin.getRole(),
                    requestId
            );

            throw new ResourceConflictException(
                    "Only admins can approve movie requests"
            );
        }

        MovieRequest request = findRequest(requestId);

        log.debug(
                "Movie request found for approval. Request ID: {}, current status: {}",
                requestId,
                request.getStatus()
        );

        // Negative scenario: request is not pending
        if (request.getStatus() != MovieRequestStatus.PENDING) {

            log.warn(
                    "Movie request approval rejected. Request ID: {}, current status: {}",
                    requestId,
                    request.getStatus()
            );

            throw new ResourceNotFoundException(
                    "Only pending requests can be approved"
            );
        }

        Movie movie = Movie.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .language(request.getLanguage())
                .genre(request.getGenre())
                .durationMinutes(request.getDurationMinutes())
                .certification(request.getCertification())
                .releaseDate(request.getReleaseDate().atStartOfDay())
                .posterUrl(request.getPosterUrl())
                .trailerUrl(request.getTrailerUrl())
                .status(MovieStatus.ACTIVE)
                .build();

        Movie savedMovie = movieRepository.save(movie);


        request.setStatus(MovieRequestStatus.APPROVED);
        request.setAdmin(admin);
        request.setAdminComment(adminComment);
        request.setReviewedAt(LocalDateTime.now());

        return movieRequestMapper.toResponse(request);
    }


     
    // REJECT REQUEST
     

    @Override
    @Transactional
    public MovieRequestResponse rejectRequest(
            Long requestId,
            String adminComment
    ) {

        log.trace(
                "Entering rejectRequest(). Request ID: {}",
                requestId
        );

        User admin = getCurrentUser();


              if (admin.getRole() != Role.ADMIN) {

            log.warn(
                    "Movie request rejection rejected. User ID: {}, role: {}, request ID: {}",
                    admin.getId(),
                    admin.getRole(),
                    requestId
            );

            throw new ResourceConflictException(
                    "Only admins can reject movie requests"
            );
        }

        MovieRequest request = findRequest(requestId);

        log.debug(
                "Movie request found for rejection. Request ID: {}, current status: {}",
                requestId,
                request.getStatus()
        );
        if (request.getStatus() != MovieRequestStatus.PENDING) {

            log.warn(
                    "Movie request rejection rejected. Request ID: {}, current status: {}",
                    requestId,
                    request.getStatus()
            );

            throw new ResourceNotFoundException(
                    "Only pending requests can be rejected"
            );
        }

        request.setStatus(MovieRequestStatus.REJECTED);
        request.setAdmin(admin);
        request.setAdminComment(adminComment);
        request.setReviewedAt(LocalDateTime.now());

        log.info(
                "Movie request rejected successfully. Request ID: {}, admin ID: {}",
                requestId,
                admin.getId()
        );

        log.trace(
                "Exiting rejectRequest(). Request ID: {}",
                requestId
        );

        return movieRequestMapper.toResponse(request);
    }


     
    // FIND REQUEST
     

    private MovieRequest findRequest(Long id) {

        log.debug(
                "Searching for movie request with ID: {}",
                id
        );

        return movieRequestRepository.findById(id)
                .orElseThrow(() -> {

                    log.warn(
                            "Movie request not found. Request ID: {}",
                            id
                    );

                    return new ResourceNotFoundException(
                            "Movie request not found with id: " + id
                    );
                });
    }


     
    // GET CURRENT USER
     

    private User getCurrentUser() {

        log.trace("Getting currently authenticated user");

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        log.debug(
                "Authenticated user email: {}",
                email
        );

        return userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> {

                    log.error(
                            "Authenticated user not found in database. Email: {}",
                            email
                    );

                    return new ResourceNotFoundException(
                            "Current user not found"
                    );
                });
    }
}