package com.example.MovieBooking.showseat.service.impl;

import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.seat.entity.Seat;
import com.example.MovieBooking.seat.enums.SeatCategory;
import com.example.MovieBooking.seat.enums.SeatStatus;
import com.example.MovieBooking.seat.repository.SeatRepository;
import com.example.MovieBooking.show.entity.Show;
import com.example.MovieBooking.show.repository.ShowRepository;
import com.example.MovieBooking.showseat.dto.response.ShowSeatResponse;
import com.example.MovieBooking.showseat.entity.ShowSeat;
import com.example.MovieBooking.showseat.enums.ShowSeatStatus;
import com.example.MovieBooking.showseat.mapper.ShowSeatMapper;
import com.example.MovieBooking.showseat.repository.ShowSeatRepository;
import com.example.MovieBooking.showseat.service.ShowSeatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ShowSeatServiceImpl
        implements ShowSeatService {

    private final ShowSeatRepository showSeatRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final ShowSeatMapper showSeatMapper;


   
    // GENERATE SHOW SEATS
   

    @Override
    public void generateShowSeats(
            Long showId,
            Map<SeatCategory, BigDecimal> seatPrices
    ) {

        log.debug(
                "Generating show seats: showId={}",
                showId
        );


       
        // FIND SHOW
       

        Show show = showRepository.findById(showId)
                .orElseThrow(() -> {

                    log.warn(
                            "Show not found while generating seats: showId={}",
                            showId
                    );

                    return new ResourceNotFoundException(
                            "Show not found with id: " + showId
                    );
                });


       
        // PREVENT DUPLICATE GENERATION
       

        if (!showSeatRepository
                .findByShowId(showId)
                .isEmpty()) {

            log.warn(
                    "Show seats already exist: showId={}",
                    showId
            );

            throw new ResourceConflictException(
                    "Show seats already generated for show: "
                            + showId
            );
        }


       
        // GET SCREEN ID FROM SHOW
       

        Long screenId = show.getScreen().getId();


       
        // GET SEATS FOR SCREEN
       

        List<Seat> seats =
                seatRepository.findByScreen_Id(screenId);


        if (seats.isEmpty()) {

            log.warn(
                    "No seats found for screen: screenId={}",
                    screenId
            );

            throw new ResourceNotFoundException(
                    "No seats found for screen: " + screenId
            );
        }


       
        // GENERATE SHOW SEATS
       

        List<ShowSeat> showSeats = seats.stream()

                .filter(seat ->
                        seat.getStatus() == SeatStatus.ACTIVE
                )

                .map(seat -> {

                    BigDecimal price =
                            seatPrices.get(
                                    seat.getCategory()
                            );


                    if (price == null) {

                        throw new IllegalArgumentException(
                                "Price not provided for seat category: "
                                        + seat.getCategory()
                        );
                    }


                    return ShowSeat.builder()
                            .show(show)
                            .seat(seat)
                            .price(price)
                            .status(
                                    ShowSeatStatus.AVAILABLE
                            )
                            .lockedBy(null)
                            .lockUntil(null)
                            .build();
                })

                .toList();


       
        // VALIDATE ACTIVE SEATS
       

        if (showSeats.isEmpty()) {

            throw new IllegalStateException(
                    "No active seats available for this screen"
            );
        }


       
        // SAVE SHOW SEATS
       

        showSeatRepository.saveAll(showSeats);


        log.info(
                "Successfully generated {} show seats for showId={}",
                showSeats.size(),
                showId
        );
    }


   
    // GET SHOW SEATS
   

    @Override
    @Transactional(readOnly = true)
    public List<ShowSeatResponse> getSeatsByShowId(
            Long showId
    ) {

        log.debug(
                "Fetching show seats: showId={}",
                showId
        );


       
        // VALIDATE SHOW
       

        if (!showRepository.existsById(showId)) {

            log.warn(
                    "Show not found while fetching seats: showId={}",
                    showId
            );

            throw new ResourceNotFoundException(
                    "Show not found with id: " + showId
            );
        }


       
        // FETCH SHOW SEATS
       

        List<ShowSeatResponse> seats =
                showSeatRepository
                        .findByShowId(showId)
                        .stream()
                        .map(showSeatMapper::toResponse)
                        .toList();


        log.debug(
                "Successfully fetched {} show seats for showId={}",
                seats.size(),
                showId
        );


        return seats;
    }
}