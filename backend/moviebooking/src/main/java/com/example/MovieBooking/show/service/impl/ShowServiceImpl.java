package com.example.MovieBooking.show.service.impl;

import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.movie.entity.Movie;
import com.example.MovieBooking.movie.repository.MovieRepository;
import com.example.MovieBooking.movie.enums.MovieStatus;
import com.example.MovieBooking.screen.entity.Screen;
import com.example.MovieBooking.screen.enums.ScreenStatus;
import com.example.MovieBooking.screen.repository.ScreenRepository;
import com.example.MovieBooking.seat.enums.SeatCategory;
import com.example.MovieBooking.show.dto.CreateShowRequest;
import com.example.MovieBooking.show.dto.UpdateShowRequest;
import com.example.MovieBooking.show.dto.ShowResponse;
import com.example.MovieBooking.show.entity.Show;
import com.example.MovieBooking.show.enums.ShowStatus;
import com.example.MovieBooking.show.mapper.ShowMapper;
import com.example.MovieBooking.show.repository.ShowRepository;
import com.example.MovieBooking.show.service.ShowService;
import com.example.MovieBooking.showseat.service.ShowSeatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ShowServiceImpl implements ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final ShowMapper showMapper;
    private final ShowSeatService showSeatService;

   
    // CREATE SHOW
   

//    @Override
//    public ShowResponse createShow(
//            Long theaterId,
//            Long screenId,
//            CreateShowRequest request
//    ) {
//
//        log.debug(
//                "Creating show: theaterId={}, screenId={}, movieId={}, startTime={}, endTime={}",
//                theaterId,
//                screenId,
//                request.movieId(),
//                request.startTime(),
//                request.endTime()
//        );
//
//
//        // ---------------------------------------------------------
//        // Validate time
//        // ---------------------------------------------------------
//
//        validateShowTime(
//                request.startTime(),
//                request.endTime()
//        );
//
//
//        // ---------------------------------------------------------
//        // Find screen
//        // ---------------------------------------------------------
//
//        Screen screen = screenRepository.findById(screenId)
//                .orElseThrow(() -> {
//
//                    log.warn(
//                            "Screen not found while creating show: screenId={}",
//                            screenId
//                    );
//
//                    return new ResourceNotFoundException(
//                            "Screen not found with id: " + screenId
//                    );
//                });
//
//
//        // ---------------------------------------------------------
//        // Validate screen belongs to theater
//        // ---------------------------------------------------------
//
//        if (!screen.getTheater().getId().equals(theaterId)) {
//
//            log.warn(
//                    "Screen does not belong to theater: theaterId={}, screenId={}",
//                    theaterId,
//                    screenId
//            );
//
//            throw new ResourceNotFoundException(
//                    "Screen " + screenId
//                            + " does not belong to theater "
//                            + theaterId
//            );
//        }
//
//
//        // ---------------------------------------------------------
//        // Validate screen status
//        // ---------------------------------------------------------
//
//        if (screen.getStatus() != ScreenStatus.ACTIVE) {
//
//            log.warn(
//                    "Cannot create show on inactive screen: screenId={}, status={}",
//                    screenId,
//                    screen.getStatus()
//            );
//
//            throw new IllegalStateException(
//                    "Cannot create show on an inactive screen"
//            );
//        }
//
//
//        // ---------------------------------------------------------
//        // Find movie
//        // ---------------------------------------------------------
//
//        Movie movie = movieRepository.findById(request.movieId())
//                .orElseThrow(() -> {
//
//                    log.warn(
//                            "Movie not found while creating show: movieId={}",
//                            request.movieId()
//                    );
//
//                    return new ResourceNotFoundException(
//                            "Movie not found with id: "
//                                    + request.movieId()
//                    );
//                });
//
//
//        // ---------------------------------------------------------
//        // Validate movie status
//        // ---------------------------------------------------------
//
//        if (movie.getStatus() != MovieStatus.ACTIVE) {
//
//            log.warn(
//                    "Cannot create show for inactive movie: movieId={}, status={}",
//                    movie.getId(),
//                    movie.getStatus()
//            );
//
//            throw new IllegalStateException(
//                    "Cannot create show for an inactive movie"
//            );
//        }
//
//
//        // ---------------------------------------------------------
//        // Validate movie release date
//        // ---------------------------------------------------------
//
//        if (movie.getReleaseDate()
//                .isAfter(request.startTime())) {
//
//            log.warn(
//                    "Show scheduled before movie release: movieId={}, releaseDate={}, startTime={}",
//                    movie.getId(),
//                    movie.getReleaseDate(),
//                    request.startTime()
//            );
//
//            throw new IllegalStateException(
//                    "Show cannot be scheduled before the movie release date"
//            );
//        }
//
//
//        // ---------------------------------------------------------
//        // Check overlapping show
//        // ---------------------------------------------------------
//
//        if (showRepository.existsOverlappingShow(
//                screenId,
//                request.startTime(),
//                request.endTime()
//        )) {
//
//            log.warn(
//                    "Overlapping show found: screenId={}, startTime={}, endTime={}",
//                    screenId,
//                    request.startTime(),
//                    request.endTime()
//            );
//
//            throw new ResourceConflictException(
//                    "Another show is already scheduled on this screen during the selected time"
//            );
//        }
//
//
//        // ---------------------------------------------------------
//        // Create show
//        // ---------------------------------------------------------
//
//        Show show = showMapper.toEntity(
//                request,
//                movie,
//                screen
//        );
//
//
//        // Status defaults to SCHEDULED
//        show.setStatus(ShowStatus.SCHEDULED);
//
//
//        Show savedShow = showRepository.save(show);
//
//
//        log.info(
//                "Show created successfully: id={}, movieId={}, screenId={}, startTime={}",
//                savedShow.getId(),
//                movie.getId(),
//                screenId,
//                savedShow.getStartTime()
//        );
//
//
//        return showMapper.toResponse(savedShow);
//    }
    @Override
    public ShowResponse createShow(
            Long theaterId,
            Long screenId,
            CreateShowRequest request
    ) {

        log.debug(
                "Creating show: theaterId={}, screenId={}, movieId={}, startTime={}, endTime={}",
                theaterId,
                screenId,
                request.movieId(),
                request.startTime(),
                request.endTime()
        );


       
        // VALIDATE SHOW TIME
       

        validateShowTime(
                request.startTime(),
                request.endTime()
        );


       
        // FIND SCREEN
       

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> {

                    log.warn(
                            "Screen not found while creating show: screenId={}",
                            screenId
                    );

                    return new ResourceNotFoundException(
                            "Screen not found with id: " + screenId
                    );
                });


       
        // VALIDATE SCREEN BELONGS TO THEATER
       

        validateScreenBelongsToTheater(
                screen,
                theaterId
        );


       
        // VALIDATE SCREEN STATUS
       

        if (screen.getStatus() != ScreenStatus.ACTIVE) {

            log.warn(
                    "Cannot create show on inactive screen: screenId={}, status={}",
                    screenId,
                    screen.getStatus()
            );

            throw new IllegalStateException(
                    "Cannot create show on an inactive screen"
            );
        }


       
        // FIND MOVIE
       

        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> {

                    log.warn(
                            "Movie not found while creating show: movieId={}",
                            request.movieId()
                    );

                    return new ResourceNotFoundException(
                            "Movie not found with id: "
                                    + request.movieId()
                    );
                });


       
        // VALIDATE MOVIE STATUS
       

        if (movie.getStatus() != MovieStatus.ACTIVE) {

            log.warn(
                    "Cannot create show for inactive movie: movieId={}, status={}",
                    movie.getId(),
                    movie.getStatus()
            );

            throw new IllegalStateException(
                    "Cannot create show for an inactive movie"
            );
        }


       
        // VALIDATE MOVIE RELEASE DATE
       

        if (movie.getReleaseDate()
                .isAfter(request.startTime())) {

            log.warn(
                    "Show scheduled before movie release: movieId={}, releaseDate={}, startTime={}",
                    movie.getId(),
                    movie.getReleaseDate(),
                    request.startTime()
            );

            throw new IllegalStateException(
                    "Show cannot be scheduled before the movie release date"
            );
        }


       
        // CHECK OVERLAPPING SHOW
       

        if (showRepository.existsOverlappingShow(
                screenId,
                request.startTime(),
                request.endTime()
        )) {

            log.warn(
                    "Overlapping show found: screenId={}, startTime={}, endTime={}",
                    screenId,
                    request.startTime(),
                    request.endTime()
            );

            throw new ResourceConflictException(
                    "Another show is already scheduled on this screen during the selected time"
            );
        }


       
        // VALIDATE SEAT PRICES
       

        validateSeatPrices(
                request.seatPrices()
        );


       
        // CREATE SHOW
       

        Show show = showMapper.toEntity(
                request,
                movie,
                screen
        );


        show.setStatus(
                ShowStatus.SCHEDULED
        );


        Show savedShow =
                showRepository.save(show);


       
        // GENERATE SHOW SEATS
       

        showSeatService.generateShowSeats(
                savedShow.getId(),
                request.seatPrices()
        );


        log.info(
                "Show created successfully with seats: showId={}, movieId={}, screenId={}",
                savedShow.getId(),
                movie.getId(),
                screenId
        );


        return showMapper.toResponse(
                savedShow
        );
    }

   
    // GET SHOW BY ID
   

    @Override
    @Transactional(readOnly = true)
    public ShowResponse getShowById(
            Long id
    ) {

        log.debug(
                "Fetching show: id={}",
                id
        );

        Show show = findShowById(id);

        return showMapper.toResponse(show);
    }


   
    // GET ALL SHOWS
   

    @Override
    @Transactional(readOnly = true)
    public List<ShowResponse> getAllShows() {

        log.debug("Fetching all shows");

        List<ShowResponse> shows = showRepository.findAll()
                .stream()
                .map(showMapper::toResponse)
                .toList();

        log.debug(
                "Successfully fetched {} shows",
                shows.size()
        );

        return shows;
    }


   
    // GET SHOWS BY SCREEN
   

    @Override
    @Transactional(readOnly = true)
    public List<ShowResponse> getShowsByScreenId(
            Long theaterId,
            Long screenId
    ) {

        log.debug(
                "Fetching shows: theaterId={}, screenId={}",
                theaterId,
                screenId
        );


        Screen screen = findScreenById(screenId);


        // ---------------------------------------------------------
        // Validate screen belongs to theater
        // ---------------------------------------------------------

        validateScreenBelongsToTheater(
                screen,
                theaterId
        );


        List<ShowResponse> shows = showRepository
                .findByScreenId(screenId)
                .stream()
                .map(showMapper::toResponse)
                .toList();


        log.debug(
                "Successfully fetched {} shows for screenId={}",
                shows.size(),
                screenId
        );

        return shows;
    }


   
    // GET SHOWS BY MOVIE
   

    @Override
    @Transactional(readOnly = true)
    public List<ShowResponse> getShowsByMovieId(
            Long movieId
    ) {

        log.debug(
                "Fetching shows for movieId={}",
                movieId
        );


        validateMovieExists(movieId);


        List<ShowResponse> shows = showRepository
                .findByMovieId(movieId)
                .stream()
                .map(showMapper::toResponse)
                .toList();


        log.debug(
                "Successfully fetched {} shows for movieId={}",
                shows.size(),
                movieId
        );

        return shows;
    }


   
    // GET SHOWS BY SCREEN AND STATUS
   

    @Override
    @Transactional(readOnly = true)
    public List<ShowResponse> getShowsByScreenAndStatus(
            Long theaterId,
            Long screenId,
            ShowStatus status
    ) {

        log.debug(
                "Fetching shows: theaterId={}, screenId={}, status={}",
                theaterId,
                screenId,
                status
        );


        Screen screen = findScreenById(screenId);


        validateScreenBelongsToTheater(
                screen,
                theaterId
        );


        List<ShowResponse> shows = showRepository
                .findByScreenIdAndStatus(
                        screenId,
                        status
                )
                .stream()
                .map(showMapper::toResponse)
                .toList();


        log.debug(
                "Successfully fetched {} shows",
                shows.size()
        );

        return shows;
    }


   
    // UPDATE SHOW
   

    @Override
    public ShowResponse updateShow(
            Long id,
            UpdateShowRequest request
    ) {

        log.debug(
                "Updating show: id={}",
                id
        );


        Show show = findShowById(id);


        // ---------------------------------------------------------
        // Validate current status
        // ---------------------------------------------------------

        if (show.getStatus() == ShowStatus.STARTED
                || show.getStatus() == ShowStatus.COMPLETED
                || show.getStatus() == ShowStatus.CANCELLED
                || show.getStatus() == ShowStatus.SOLD_OUT) {

            throw new IllegalStateException(
                    "Show cannot be updated in its current status: "
                            + show.getStatus()
            );
        }


        // ---------------------------------------------------------
        // Validate time
        // ---------------------------------------------------------

        validateShowTime(
                request.startTime(),
                request.endTime()
        );


        // ---------------------------------------------------------
        // Find movie
        // ---------------------------------------------------------

        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> {

                    log.warn(
                            "Movie not found while updating show: movieId={}",
                            request.movieId()
                    );

                    return new ResourceNotFoundException(
                            "Movie not found with id: "
                                    + request.movieId()
                    );
                });


        // ---------------------------------------------------------
        // Validate movie status
        // ---------------------------------------------------------

        if (movie.getStatus() != MovieStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Cannot assign an inactive movie to a show"
            );
        }


        // ---------------------------------------------------------
        // Validate movie release date
        // ---------------------------------------------------------

        if (movie.getReleaseDate()
                .isAfter(request.startTime())) {

            throw new IllegalStateException(
                    "Show cannot be scheduled before the movie release date"
            );
        }


        // ---------------------------------------------------------
        // Check overlapping shows
        // ---------------------------------------------------------

        if (showRepository.existsOverlappingShowForUpdate(
                show.getScreen().getId(),
                id,
                request.startTime(),
                request.endTime()
        )) {

            log.warn(
                    "Overlapping show found while updating: showId={}, screenId={}",
                    id,
                    show.getScreen().getId()
            );

            throw new ResourceConflictException(
                    "Another show is already scheduled on this screen during the selected time"
            );
        }


        // ---------------------------------------------------------
        // Update
        // ---------------------------------------------------------

        showMapper.updateEntity(
                show,
                request,
                movie
        );


        Show updatedShow = showRepository.save(show);


        log.info(
                "Show updated successfully: id={}",
                id
        );


        return showMapper.toResponse(updatedShow);
    }


   
    // OPEN SHOW
   

    @Override
    public void openShow(
            Long id
    ) {

        log.debug(
                "Opening show: id={}",
                id
        );


        Show show = findShowById(id);


        if (show.getStatus() != ShowStatus.SCHEDULED) {

            throw new IllegalStateException(
                    "Only scheduled shows can be opened"
            );
        }


        show.setStatus(ShowStatus.OPEN);

        showRepository.save(show);


        log.info(
                "Show opened successfully: id={}",
                id
        );
    }


   
    // CANCEL SHOW
   

    @Override
    public void cancelShow(
            Long id
    ) {

        log.debug(
                "Cancelling show: id={}",
                id
        );


        Show show = findShowById(id);


        if (show.getStatus() == ShowStatus.STARTED
                || show.getStatus() == ShowStatus.COMPLETED
                || show.getStatus() == ShowStatus.CANCELLED) {

            throw new IllegalStateException(
                    "Show cannot be cancelled in its current status: "
                            + show.getStatus()
            );
        }


        show.setStatus(ShowStatus.CANCELLED);

        showRepository.save(show);


        log.info(
                "Show cancelled successfully: id={}",
                id
        );
    }


   
    // START SHOW
   

    @Override
    public void startShow(
            Long id
    ) {

        log.debug(
                "Starting show: id={}",
                id
        );


        Show show = findShowById(id);


        if (show.getStatus() != ShowStatus.OPEN) {

            throw new IllegalStateException(
                    "Only open shows can be started"
            );
        }


        show.setStatus(ShowStatus.STARTED);

        showRepository.save(show);


        log.info(
                "Show started successfully: id={}",
                id
        );
    }


   
    // COMPLETE SHOW
   

    @Override
    public void completeShow(
            Long id
    ) {

        log.debug(
                "Completing show: id={}",
                id
        );


        Show show = findShowById(id);


        if (show.getStatus() != ShowStatus.STARTED) {

            throw new IllegalStateException(
                    "Only started shows can be completed"
            );
        }


        show.setStatus(ShowStatus.COMPLETED);

        showRepository.save(show);


        log.info(
                "Show completed successfully: id={}",
                id
        );
    }


   
    // HELPER METHODS
   

    private Show findShowById(
            Long id
    ) {

        return showRepository.findById(id)
                .orElseThrow(() -> {

                    log.warn(
                            "Show not found: id={}",
                            id
                    );

                    return new ResourceNotFoundException(
                            "Show not found with id: " + id
                    );
                });
    }


    private Screen findScreenById(
            Long screenId
    ) {

        return screenRepository.findById(screenId)
                .orElseThrow(() -> {

                    log.warn(
                            "Screen not found: screenId={}",
                            screenId
                    );

                    return new ResourceNotFoundException(
                            "Screen not found with id: " + screenId
                    );
                });
    }


    private void validateScreenBelongsToTheater(
            Screen screen,
            Long theaterId
    ) {

        if (!screen.getTheater().getId().equals(theaterId)) {

            log.warn(
                    "Screen does not belong to theater: theaterId={}, screenId={}",
                    theaterId,
                    screen.getId()
            );

            throw new ResourceNotFoundException(
                    "Screen " + screen.getId()
                            + " does not belong to theater "
                            + theaterId
            );
        }
    }


    private void validateMovieExists(
            Long movieId
    ) {

        if (!movieRepository.existsById(movieId)) {

            log.warn(
                    "Movie not found: movieId={}",
                    movieId
            );

            throw new ResourceNotFoundException(
                    "Movie not found with id: " + movieId
            );
        }
    }


    private void validateShowTime(
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {

        if (!endTime.isAfter(startTime)) {

            log.warn(
                    "Invalid show time: startTime={}, endTime={}",
                    startTime,
                    endTime
            );

            throw new IllegalArgumentException(
                    "End time must be after start time"
            );
        }


        if (!startTime.isAfter(LocalDateTime.now())) {

            log.warn(
                    "Show start time is not in the future: startTime={}",
                    startTime
            );

            throw new IllegalArgumentException(
                    "Show start time must be in the future"
            );
        }
    }

    private void validateSeatPrices(
            Map<SeatCategory, BigDecimal> seatPrices
    ) {

        if (seatPrices == null || seatPrices.isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one seat price must be provided"
            );
        }


        for (Map.Entry<SeatCategory, BigDecimal> entry
                : seatPrices.entrySet()) {

            if (entry.getValue() == null) {

                throw new IllegalArgumentException(
                        "Price cannot be null for seat category: "
                                + entry.getKey()
                );
            }


            if (entry.getValue().compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Price must be greater than zero for seat category: "
                                + entry.getKey()
                );
            }
        }
    }
}