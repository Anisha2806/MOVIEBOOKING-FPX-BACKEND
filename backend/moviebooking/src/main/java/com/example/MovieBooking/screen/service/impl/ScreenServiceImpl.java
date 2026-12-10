package com.example.MovieBooking.screen.service.impl;

import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.screen.dto.request.CreateScreenRequest;
import com.example.MovieBooking.screen.dto.request.UpdateScreenRequest;
import com.example.MovieBooking.screen.dto.response.ScreenResponse;
import com.example.MovieBooking.screen.entity.Screen;
import com.example.MovieBooking.screen.enums.AudioType;
import com.example.MovieBooking.screen.enums.ScreenStatus;
import com.example.MovieBooking.screen.enums.ScreenType;
import com.example.MovieBooking.screen.mapper.ScreenMapper;
import com.example.MovieBooking.screen.repository.ScreenRepository;
import com.example.MovieBooking.screen.service.ScreenService;
import com.example.MovieBooking.theater.entity.Theater;
import com.example.MovieBooking.theater.repository.TheaterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//
//public class ScreenServiceImpl implements ScreenService {
//
//    private final ScreenMapper screenMapper;
//    private final ScreenRepository screenRepository;
//    private final TheaterRepository theaterRepository;
//    //private final RestTemplate restTemplate;
//
////    private void validateTheater(Long theaterId){
////        String url = "http://localhost:8080/theaters/" + theaterId;
////        log.debug( "Validating theater through Theater Service. Theater ID: {}", theaterId );
////        try {
////            restTemplate.getForObject( url, Object.class );
////        } catch (RestClientException exception) {
////            log.warn( "Theater validation failed. Theater ID: {}", theaterId);
////            throw new RuntimeException( "Theater not found or Theater Service is unavailable" );
////        }
////    }
//
//
//
//    @Override
//    @Transactional
//    public ScreenResponse createScreen(
//            CreateScreenRequest request
//    ) {
//
//        Theater theaterId = request.theaterId();
//
//        log.debug(
//                "Creating screen. Theater ID: {}, Screen name: {}",
//                theaterId,
//                request.name()
//        );
//
//        // Find theater directly from database
//        Theater theater =
//                theaterRepository
//                        .findById(theaterId)
//                        .orElseThrow(() ->
//                                new ResourceNotFoundException(
//                                        "Theater not found with id: "
//                                                + theaterId
//                                )
//                        );
//
//
//        // Check duplicate screen name
//        if (screenRepository
//                .existsByTheaterIdAndNameIgnoreCase(
//                        theaterId,
//                        request.name().trim()
//                )) {
//
//            log.warn(
//                    "Screen creation rejected. Screen '{}' already exists in theater ID: {}",
//                    request.name(),
//                    theaterId
//            );
//
//            throw new ResourceConflictException(
//                    "A screen with this name already exists in this theater"
//            );
//        }
//
//
//        Screen screen =
//                screenMapper.toEntity(
//                        request,
//                        theater
//                );
//
//
//        Screen savedScreen =
//                screenRepository.save(screen);
//
//
//        log.info(
//                "Screen created successfully. Screen ID: {}, Theater ID: {}",
//                savedScreen.getId(),
//                theaterId
//        );
//
//
//        return screenMapper.toResponse(
//                savedScreen
//        );
//    }
//
//
//    @Override
//    public ScreenResponse getScreenById( Long id ) {
//        Screen screen = findScreen(id);
//        return screenMapper.toResponse(screen); }
//    @Override
//    public List<ScreenResponse> getAllScreens() {
//        List<Screen> screens = screenRepository.findAll();
//        log.debug( "Found {} screens", screens.size() );
//        return screens .stream() .map(screenMapper::toResponse) .toList();
//    }
//
//    @Override
//    public List<ScreenResponse> getScreensByTheaterId( Long theaterId ) {
//        validateTheater(theaterId);
//        List<Screen> screens = screenRepository .findByTheaterId(theaterId);
//        log.debug( "Found {} screens for theater ID: {}", screens.size(), theaterId );
//        return screens .stream() .map(screenMapper::toResponse) .toList();
//    }
//
//    @Override
//    public List<ScreenResponse> getActiveScreensByTheaterId( Long theaterId ) {
//        validateTheater(theaterId);
//        List<Screen> screens = screenRepository .findByTheaterIdAndStatus( theaterId, ScreenStatus.ACTIVE );
//        return screens .stream() .map(screenMapper::toResponse) .toList();
//    }
//    @Override
//    public List<ScreenResponse> getScreensByTheaterAndType( Long theaterId, ScreenType screenType ) {
//        validateTheater(theaterId);
//        List<Screen> screens = screenRepository .findByTheaterIdAndScreenType( theaterId, screenType );
//        return screens .stream() .map(screenMapper::toResponse) .toList();
//    }
//
//    @Override
//    public List<ScreenResponse> getScreensByTheaterAndAudioType(
//            Long theaterId,
//            AudioType audioType
//    ) {
//
//        validateTheater(theaterId);
//
//        List<ScreenResponse> screens =
//                screenRepository
//                        .findByTheaterIdAndAudioType(
//                                theaterId,
//                                audioType
//                        )
//                        .stream()
//                        .map(screenMapper::toResponse)
//                        .toList();
//
//        return screens;
//    }
//
//    @Override
//
//    public List<ScreenResponse> getScreensByTheaterAndTypeAndAudio(
//            Long theaterId,
//            ScreenType screenType,
//            AudioType audioType
//    ) {
//
//        validateTheater(theaterId);
//
//        List<Screen> screens =
//                screenRepository
//                        .findByTheaterIdAndScreenTypeAndAudioType(
//                                theaterId,
//                                screenType,
//                                audioType
//                        );
//
//        return screens
//                .stream()
//                .map(screenMapper::toResponse)
//                .toList();
//    }
//
//
//    @Override
//
//    public List<ScreenResponse> getScreensByTheaterFilters(
//            Long theaterId,
//            ScreenType screenType,
//            AudioType audioType,
//            ScreenStatus status
//    ) {
//
//        validateTheater(theaterId);
//
//        List<Screen> screens =
//                screenRepository
//                        .findByTheaterIdAndScreenTypeAndAudioTypeAndStatus(
//                                theaterId,
//                                screenType,
//                                audioType,
//                                status
//                        );
//
//        return screens
//                .stream()
//                .map(screenMapper::toResponse)
//                .toList();
//    }
//
//    @Override
//    public List<ScreenResponse> getScreensByStatus( ScreenStatus status ) {
//        List<Screen> screens = screenRepository.findByStatus(status);
//        return screens .stream() .map(screenMapper::toResponse) .toList();
//    }
//    @Override
//    @Transactional
//    public ScreenResponse updateScreen(
//            Long id,
//            UpdateScreenRequest request
//    ) {
//
//        Screen screen = findScreen(id);
//
//        String newName = request.name().trim();
//
//
//        // Check duplicate name only if name changed
//
//        if (!screen.getName().equalsIgnoreCase(newName)
//                && screenRepository.existsByTheaterIdAndNameIgnoreCase(
//                screen.getTheaterId(),
//                newName
//        )) {
//
//            log.warn(
//                    "Screen update rejected. Screen '{}' already exists in theater ID: {}",
//                    newName,
//                    screen.getTheaterId()
//            );
//
//            throw new ResourceConflictException(
//                    "A screen with this name already exists in this theater"
//            );
//        }
//
//
//        // Update entity using mapper
//
//
//        screenMapper.updateEntity(screen, request);
//
//        log.info(
//                "Screen updated successfully. Screen ID: {}",
//                id
//        );
//
//        return screenMapper.toResponse(screen);
//    }
//
//
//    // ACTIVATE SCREEN
//       @Override
//    @Transactional
//    public void activateScreen(Long id) {
//
//        Screen screen = findScreen(id);
//
//        if (screen.getStatus() == ScreenStatus.ACTIVE) {
//
//            log.warn(
//                    "Screen activation skipped. Screen ID: {} is already ACTIVE",
//                    id
//            );
//
//            return;
//        }
//
//        ScreenStatus oldStatus = screen.getStatus();
//
//        screen.setStatus(ScreenStatus.ACTIVE);
//
//        log.info(
//                "Screen activated successfully. Screen ID: {}, Old status: {}, New status: ACTIVE",
//                id,
//                oldStatus
//        );
//    }
//
//
//    // DEACTIVATE SCREEN
//
//    @Override
//    @Transactional
//    public void deactivateScreen(Long id) {
//
//        Screen screen = findScreen(id);
//
//        if (screen.getStatus() == ScreenStatus.INACTIVE) {
//
//            log.warn(
//                    "Screen deactivation skipped. Screen ID: {} is already INACTIVE",
//                    id
//            );
//
//            return;
//        }
//
//        ScreenStatus oldStatus = screen.getStatus();
//
//        screen.setStatus(ScreenStatus.INACTIVE);
//
//        log.info(
//                "Screen deactivated successfully. Screen ID: {}, Old status: {}, New status: INACTIVE",
//                id,
//                oldStatus
//        );
//    }
//    private Screen findScreen(Long id) {
//
//        log.debug(
//                "Searching for screen. Screen ID: {}",
//                id
//        );
//
//        return screenRepository
//                .findById(id)
//                .orElseThrow(() -> {
//
//                    log.warn(
//                            "Screen not found. Screen ID: {}",
//                            id
//                    );
//
//                    return new ResourceNotFoundException(
//                            "Screen not found with id: " + id
//                    );
//                });
//    }
//
//    @Override
//
//    public List<Long> findTheaterIdsByFilters(
//            ScreenType screenType,
//            AudioType audioType,
//            ScreenStatus status
//    ) {
//
//        log.debug(
//                "Finding theater IDs by filters. ScreenType: {}, AudioType: {}, Status: {}",
//                screenType,
//                audioType,
//                status
//        );
//
//        List<Long> theaterIds =
//                screenRepository.findTheaterIdsByFilters(
//                        screenType,
//                        audioType,
//                        status
//                );
//
//        log.debug(
//                "Found {} theaters matching screen filters",
//                theaterIds.size()
//        );
//
//        return theaterIds;
//    }
//}
//

@Service
@RequiredArgsConstructor
@Slf4j
public class ScreenServiceImpl implements ScreenService {

    private final ScreenMapper screenMapper;
    private final ScreenRepository screenRepository;
    private final TheaterRepository theaterRepository;


    @Override
    @Transactional
    public ScreenResponse createScreen(
            CreateScreenRequest request
    ) {

        Long theaterId = request.theaterId();

        log.debug(
                "Creating screen. Theater ID: {}, Screen name: {}",
                theaterId,
                request.name()
        );

        // Find theater directly from database
        Theater theater =
                theaterRepository
                        .findById(theaterId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Theater not found with id: "
                                                + theaterId
                                )
                        );


        // Check duplicate screen name
        if (screenRepository
                .existsByTheaterIdAndNameIgnoreCase(
                        theaterId,
                        request.name().trim()
                )) {

            log.warn(
                    "Screen creation rejected. Screen '{}' already exists in theater ID: {}",
                    request.name(),
                    theaterId
            );

            throw new ResourceConflictException(
                    "A screen with this name already exists in this theater"
            );
        }


        Screen screen =
                screenMapper.toEntity(
                        request,
                        theater
                );


        Screen savedScreen =
                screenRepository.save(screen);


        log.info(
                "Screen created successfully. Screen ID: {}, Theater ID: {}",
                savedScreen.getId(),
                theaterId
        );


        return screenMapper.toResponse(
                savedScreen
        );
    }


    @Override
    public ScreenResponse getScreenById(
            Long id
    ) {

        Screen screen = findScreen(id);

        return screenMapper.toResponse(screen);
    }


    @Override
    public List<ScreenResponse> getAllScreens() {

        return screenRepository
                .findAll()
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }


    @Override
    public List<ScreenResponse> getScreensByTheaterId(
            Long theaterId
    ) {

        findTheater(theaterId);

        return screenRepository
                .findByTheaterId(theaterId)
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }


    @Override
    public List<ScreenResponse> getActiveScreensByTheaterId(
            Long theaterId
    ) {

        findTheater(theaterId);

        return screenRepository
                .findByTheaterIdAndStatus(
                        theaterId,
                        ScreenStatus.ACTIVE
                )
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }


    @Override
    public List<ScreenResponse> getScreensByTheaterAndType(
            Long theaterId,
            ScreenType screenType
    ) {

        findTheater(theaterId);

        return screenRepository
                .findByTheaterIdAndScreenType(
                        theaterId,
                        screenType
                )
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }


    @Override
    public List<ScreenResponse> getScreensByTheaterAndAudioType(
            Long theaterId,
            AudioType audioType
    ) {

        findTheater(theaterId);

        return screenRepository
                .findByTheaterIdAndAudioType(
                        theaterId,
                        audioType
                )
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }


    @Override
    public List<ScreenResponse> getScreensByTheaterAndTypeAndAudio(
            Long theaterId,
            ScreenType screenType,
            AudioType audioType
    ) {

        findTheater(theaterId);

        return screenRepository
                .findByTheaterIdAndScreenTypeAndAudioType(
                        theaterId,
                        screenType,
                        audioType
                )
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }


    @Override
    public List<ScreenResponse> getScreensByTheaterFilters(
            Long theaterId,
            ScreenType screenType,
            AudioType audioType,
            ScreenStatus status
    ) {

        findTheater(theaterId);

        return screenRepository
                .findByTheaterIdAndScreenTypeAndAudioTypeAndStatus(
                        theaterId,
                        screenType,
                        audioType,
                        status
                )
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }


    @Override
    public List<ScreenResponse> getScreensByStatus(
            ScreenStatus status
    ) {

        return screenRepository
                .findByStatus(status)
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }


    @Override
    @Transactional
    public ScreenResponse updateScreen(
            Long id,
            UpdateScreenRequest request
    ) {

        Screen screen = findScreen(id);

        String newName =
                request.name().trim();


        if (!screen.getName().equalsIgnoreCase(newName)
                && screenRepository
                .existsByTheaterIdAndNameIgnoreCase(
                        screen.getTheater().getId(),
                        newName
                )) {

            throw new ResourceConflictException(
                    "A screen with this name already exists in this theater"
            );
        }


        screenMapper.updateEntity(
                screen,
                request
        );


        return screenMapper.toResponse(screen);
    }


    @Override
    @Transactional
    public void activateScreen(Long id) {

        Screen screen = findScreen(id);

        if (screen.getStatus() ==
                ScreenStatus.ACTIVE) {
            return;
        }

        screen.setStatus(
                ScreenStatus.ACTIVE
        );
    }


    @Override
    @Transactional
    public void deactivateScreen(Long id) {

        Screen screen = findScreen(id);

        if (screen.getStatus() ==
                ScreenStatus.INACTIVE) {
            return;
        }

        screen.setStatus(
                ScreenStatus.INACTIVE
        );
    }


    private Screen findScreen(Long id) {

        return screenRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Screen not found with id: " + id
                        )
                );
    }


    private Theater findTheater(Long theaterId) {

        return theaterRepository
                .findById(theaterId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Theater not found with id: "
                                        + theaterId
                        )
                );
    }


    @Override
    public List<Long> findTheaterIdsByFilters(
            ScreenType screenType,
            AudioType audioType,
            ScreenStatus status
    ) {

        return screenRepository
                .findTheaterIdsByFilters(
                        screenType,
                        audioType,
                        status
                );
    }
}