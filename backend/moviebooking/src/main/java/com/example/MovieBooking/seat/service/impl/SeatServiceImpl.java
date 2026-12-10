package com.example.MovieBooking.seat.service.impl;

import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.screen.entity.Screen;
import com.example.MovieBooking.screen.repository.ScreenRepository;
import com.example.MovieBooking.seat.dto.request.CreateSeatRequest;
import com.example.MovieBooking.seat.dto.request.UpdateSeatRequest;
import com.example.MovieBooking.seat.dto.response.SeatResponse;
import com.example.MovieBooking.seat.entity.Seat;
import com.example.MovieBooking.seat.enums.SeatCategory;
import com.example.MovieBooking.seat.enums.SeatStatus;
import com.example.MovieBooking.seat.mapper.SeatMapper;
import com.example.MovieBooking.seat.repository.SeatRepository;
import com.example.MovieBooking.seat.service.SeatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.MovieBooking.seat.dto.request.GenerateSeatsRequest;
import com.example.MovieBooking.seat.dto.request.SeatRowRequest;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SeatServiceImpl implements SeatService {

    private final SeatRepository seatRepository;
    private final ScreenRepository screenRepository;
    private final SeatMapper seatMapper;


   
    // CREATE SEAT
   

    @Override
    public SeatResponse createSeat(
            CreateSeatRequest request
    ) {

        log.debug(
                "Creating seat: screenId={}, rowLabel={}, seatNumber={}, seatCode={}",
                request.screenId(),
                request.rowLabel(),
                request.seatNumber(),
                request.seatCode()
        );

        Screen screen = screenRepository.findById(request.screenId())
                .orElseThrow(() -> {
                    log.warn(
                            "Screen not found while creating seat: screenId={}",
                            request.screenId()
                    );

                    return new ResourceNotFoundException(
                            "Screen not found with id: " + request.screenId()
                    );
                });

        String rowLabel = request.rowLabel()
                .trim()
                .toUpperCase();

        String seatCode = request.seatCode()
                .trim()
                .toUpperCase();
 
        // Check duplicate seat code
         

        if (seatRepository.existsByScreen_IdAndSeatCodeIgnoreCase(
                request.screenId(),
                seatCode
        )) {

            log.warn(
                    "Duplicate seat code: screenId={}, seatCode={}",
                    request.screenId(),
                    seatCode
            );

            throw new ResourceConflictException(
                    "Seat code already exists on this screen: " + seatCode
            );
        }
 
        // Check duplicate row + seat number
         

        if (seatRepository.existsByScreen_IdAndRowLabelIgnoreCaseAndSeatNumber(
                request.screenId(),
                rowLabel,
                request.seatNumber()
        )) {

            log.warn(
                    "Duplicate seat position: screenId={}, rowLabel={}, seatNumber={}",
                    request.screenId(),
                    rowLabel,
                    request.seatNumber()
            );

            throw new ResourceConflictException(
                    "Seat already exists at row "
                            + rowLabel
                            + " and seat number "
                            + request.seatNumber()
            );
        }


        Seat seat = seatMapper.toEntity(
                request,
                screen
        );

        Seat savedSeat = seatRepository.save(seat);

        log.info(
                "Seat created successfully: id={}, screenId={}, seatCode={}",
                savedSeat.getId(),
                request.screenId(),
                savedSeat.getSeatCode()
        );

        return seatMapper.toResponse(savedSeat);
    }


   
    // GET SEAT BY ID
   

    @Override
    @Transactional(readOnly = true)
    public SeatResponse getSeatById(
            Long id
    ) {

        log.debug(
                "Fetching seat by id: id={}",
                id
        );

        Seat seat = findSeatById(id);

        return seatMapper.toResponse(seat);
    }


   
    // GET ALL SEATS
   

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponse> getAllSeats() {

        log.debug("Fetching all seats");

        List<SeatResponse> seats = seatRepository.findAll()
                .stream()
                .map(seatMapper::toResponse)
                .toList();

        log.debug(
                "Successfully fetched {} seats",
                seats.size()
        );

        return seats;
    }


   
    // GET SEATS BY SCREEN
   

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByScreenId(
            Long screenId
    ) {

        log.debug(
                "Fetching seats for screen: screenId={}",
                screenId
        );

        validateScreenExists(screenId);

        List<SeatResponse> seats = seatRepository
                .findByScreen_Id(screenId)
                .stream()
                .map(seatMapper::toResponse)
                .toList();

        log.debug(
                "Successfully fetched {} seats for screenId={}",
                seats.size(),
                screenId
        );

        return seats;
    }


   
    // GET ACTIVE SEATS BY SCREEN
   

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponse> getActiveSeatsByScreenId(
            Long screenId
    ) {

        log.debug(
                "Fetching active seats for screen: screenId={}",
                screenId
        );

        validateScreenExists(screenId);

        List<SeatResponse> seats = seatRepository
                .findByScreen_IdAndStatus(
                        screenId,
                        SeatStatus.ACTIVE
                )
                .stream()
                .map(seatMapper::toResponse)
                .toList();

        log.debug(
                "Successfully fetched {} active seats for screenId={}",
                seats.size(),
                screenId
        );

        return seats;
    }


   
    // GET SEATS BY SCREEN AND CATEGORY
   

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByScreenAndCategory(
            Long screenId,
            SeatCategory category
    ) {

        log.debug(
                "Fetching seats by category: screenId={}, category={}",
                screenId,
                category
        );

        validateScreenExists(screenId);

        List<SeatResponse> seats = seatRepository
                .findByScreen_IdAndCategory(
                        screenId,
                        category
                )
                .stream()
                .map(seatMapper::toResponse)
                .toList();

        log.debug(
                "Successfully fetched {} seats: screenId={}, category={}",
                seats.size(),
                screenId,
                category
        );

        return seats;
    }


   
    // GET SEATS BY SCREEN AND STATUS
   

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByScreenAndStatus(
            Long screenId,
            SeatStatus status
    ) {

        log.debug(
                "Fetching seats by status: screenId={}, status={}",
                screenId,
                status
        );

        validateScreenExists(screenId);

        List<SeatResponse> seats = seatRepository
                .findByScreen_IdAndStatus(
                        screenId,
                        status
                )
                .stream()
                .map(seatMapper::toResponse)
                .toList();

        log.debug(
                "Successfully fetched {} seats: screenId={}, status={}",
                seats.size(),
                screenId,
                status
        );

        return seats;
    }


   
    // UPDATE SEAT
   

    @Override
    public SeatResponse updateSeat(
            Long id,
            UpdateSeatRequest request
    ) {

        log.debug(
                "Updating seat: id={}",
                id
        );

        Seat seat = findSeatById(id);

        String rowLabel = request.rowLabel()
                .trim()
                .toUpperCase();

        String seatCode = request.seatCode()
                .trim()
                .toUpperCase();

        Long screenId = seat.getScreen().getId();
 
        // Check duplicate seat code
         

        if (seatRepository
                .existsByScreen_IdAndSeatCodeIgnoreCaseAndIdNot(
                        screenId,
                        seatCode,
                        id
                )) {

            log.warn(
                    "Duplicate seat code during update: id={}, screenId={}, seatCode={}",
                    id,
                    screenId,
                    seatCode
            );

            throw new ResourceConflictException(
                    "Seat code already exists on this screen: " + seatCode
            );
        }
 
        // Check duplicate row + seat number
         

        if (seatRepository
                .existsByScreen_IdAndRowLabelIgnoreCaseAndSeatNumberAndIdNot(
                        screenId,
                        rowLabel,
                        request.seatNumber(),
                        id
                )) {

            log.warn(
                    "Duplicate seat position during update: id={}, screenId={}, rowLabel={}, seatNumber={}",
                    id,
                    screenId,
                    rowLabel,
                    request.seatNumber()
            );

            throw new ResourceConflictException(
                    "Seat already exists at row "
                            + rowLabel
                            + " and seat number "
                            + request.seatNumber()
            );
        }


        seatMapper.updateEntity(
                seat,
                request
        );

        Seat updatedSeat = seatRepository.save(seat);

        log.info(
                "Seat updated successfully: id={}, screenId={}, seatCode={}",
                updatedSeat.getId(),
                screenId,
                updatedSeat.getSeatCode()
        );

        return seatMapper.toResponse(updatedSeat);
    }


   
    // ACTIVATE SEAT
   

    @Override
    public void activateSeat(
            Long id
    ) {

        log.debug(
                "Activating seat: id={}",
                id
        );

        Seat seat = findSeatById(id);

        if (seat.getStatus() == SeatStatus.ACTIVE) {

            log.debug(
                    "Seat is already active: id={}",
                    id
            );

            return;
        }

        seat.setStatus(SeatStatus.ACTIVE);

        seatRepository.save(seat);

        log.info(
                "Seat activated successfully: id={}",
                id
        );
    }


   
    // BLOCK SEAT
   

    @Override
    public void blockSeat(
            Long id
    ) {

        log.debug(
                "Blocking seat: id={}",
                id
        );

        Seat seat = findSeatById(id);

        if (seat.getStatus() == SeatStatus.BLOCKED) {

            log.debug(
                    "Seat is already blocked: id={}",
                    id
            );

            return;
        }

        seat.setStatus(SeatStatus.BLOCKED);

        seatRepository.save(seat);

        log.info(
                "Seat blocked successfully: id={}",
                id
        );
    }


   
    // HELPER METHODS
   

    private Seat findSeatById(
            Long id
    ) {

        return seatRepository.findById(id)
                .orElseThrow(() -> {

                    log.warn(
                            "Seat not found: id={}",
                            id
                    );

                    return new ResourceNotFoundException(
                            "Seat not found with id: " + id
                    );
                });
    }


    private void validateScreenExists(
            Long screenId
    ) {

        if (!screenRepository.existsById(screenId)) {

            log.warn(
                    "Screen not found: screenId={}",
                    screenId
            );

            throw new ResourceNotFoundException(
                    "Screen not found with id: " + screenId
            );
        }
    }

    @Override
    public List<SeatResponse> generateSeats(
            Long theaterId,
            Long screenId,
            GenerateSeatsRequest request
    ) {

        log.debug(
                "Generating seats: theaterId={}, screenId={}, rows={}",
                theaterId,
                screenId,
                request.rows().size()
        );


       
        // VALIDATE SCREEN
       

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> {

                    log.warn(
                            "Screen not found: screenId={}",
                            screenId
                    );

                    return new ResourceNotFoundException(
                            "Screen not found with id: " + screenId
                    );
                });


       
        // VALIDATE SCREEN BELONGS TO THEATER
       

        if (!screen.getTheater().getId().equals(theaterId)) {

            log.warn(
                    "Screen does not belong to theater: theaterId={}, screenId={}",
                    theaterId,
                    screenId
            );

            throw new ResourceNotFoundException(
                    "Screen " + screenId
                            + " does not belong to theater "
                            + theaterId
            );
        }


       
        // PREVENT DUPLICATE ROWS IN REQUEST
       

        List<String> rowLabels = new ArrayList<>();

        for (SeatRowRequest row : request.rows()) {

            String rowLabel = row.rowLabel()
                    .trim()
                    .toUpperCase();

            if (rowLabels.contains(rowLabel)) {

                log.warn(
                        "Duplicate row in seat generation request: screenId={}, rowLabel={}",
                        screenId,
                        rowLabel
                );

                throw new ResourceConflictException(
                        "Duplicate row in request: " + rowLabel
                );
            }

            rowLabels.add(rowLabel);
        }


       
        // GENERATE SEATS
       

        List<Seat> seatsToCreate = new ArrayList<>();

        for (SeatRowRequest row : request.rows()) {

            String rowLabel = row.rowLabel()
                    .trim()
                    .toUpperCase();

            for (
                    int seatNumber = row.startSeat();
                    seatNumber <= row.endSeat();
                    seatNumber++
            ) {

                String seatCode =
                        rowLabel + seatNumber;


               
                // Check whether seat already exists
               

                if (seatRepository
                        .existsByScreen_IdAndSeatCodeIgnoreCase(
                                screenId,
                                seatCode
                        )) {

                    log.warn(
                            "Seat already exists: screenId={}, seatCode={}",
                            screenId,
                            seatCode
                    );

                    throw new ResourceConflictException(
                            "Seat already exists on this screen: "
                                    + seatCode
                    );
                }


               
                // Create Seat
               

                Seat seat = Seat.builder()
                        .screen(screen)
                        .rowLabel(rowLabel)
                        .seatNumber(seatNumber)
                        .seatCode(seatCode)
                        .category(row.category())
                        .status(SeatStatus.ACTIVE)
                        .build();

                seatsToCreate.add(seat);
            }
        }


       
        // SAVE ALL
       

        List<Seat> savedSeats =
                seatRepository.saveAll(seatsToCreate);


        log.info(
                "Successfully generated {} seats: theaterId={}, screenId={}",
                savedSeats.size(),
                theaterId,
                screenId
        );


       
        // RETURN RESPONSE
       

        return savedSeats.stream()
                .map(seatMapper::toResponse)
                .toList();
    }
}