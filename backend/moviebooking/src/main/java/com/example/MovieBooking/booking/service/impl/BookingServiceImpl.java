//package com.example.MovieBooking.booking.service.impl;
//
//import com.example.MovieBooking.booking.dto.mapper.BookingMapper;
//import com.example.MovieBooking.booking.dto.request.CreateBookingRequest;
//import com.example.MovieBooking.booking.dto.response.BookingResponse;
//import com.example.MovieBooking.booking.entity.Booking;
//import com.example.MovieBooking.booking.entity.BookingSeat;
//import com.example.MovieBooking.booking.enums.BookingStatus;
//
//import com.example.MovieBooking.booking.repository.BookingRepository;
//import com.example.MovieBooking.booking.repository.BookingSeatRepository;
//import com.example.MovieBooking.booking.service.BookingService;
//import com.example.MovieBooking.exception.ResourceConflictException;
//import com.example.MovieBooking.exception.ResourceNotFoundException;
//import com.example.MovieBooking.show.entity.Show;
//import com.example.MovieBooking.show.enums.ShowStatus;
//import com.example.MovieBooking.show.repository.ShowRepository;
//import com.example.MovieBooking.showseat.entity.ShowSeat;
//import com.example.MovieBooking.showseat.enums.ShowSeatStatus;
//import com.example.MovieBooking.showseat.repository.ShowSeatRepository;
//import com.example.MovieBooking.user.entity.User;
//import com.example.MovieBooking.user.repository.UserRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//@Transactional
//public class BookingServiceImpl implements BookingService {
//
//    private final BookingRepository bookingRepository;
//    private final ShowRepository showRepository;
//    private final ShowSeatRepository showSeatRepository;
//    private final UserRepository userRepository;
//    private final BookingMapper bookingMapper;
//private final BookingSeatRepository bookingSeatRepository;
//    /*
//     * Seats remain locked for this amount of time
//     * while the customer completes payment.
//     */
//    private static final int LOCK_DURATION_MINUTES = 10;
//
//    /*
//     * Currently no convenience fee or tax calculation
//     * has been defined in the system.
//     */
//    private static final BigDecimal CONVENIENCE_FEE =
//            BigDecimal.ZERO;
//
//    private static final BigDecimal TAX =
//            BigDecimal.ZERO;
//
//
//
//    // CREATE BOOKING
//
//
//    @Override
//    public BookingResponse createBooking(
//            Long userId,
//            CreateBookingRequest request
//    ) {
//
//        log.info(
//                "Creating booking: userId={}, showId={}, seatCount={}",
//                userId,
//                request.showId(),
//                request.showSeatIds().size()
//        );
//
//
//
//        // FIND USER
//
//
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> {
//
//                    log.warn(
//                            "User not found while creating booking: userId={}",
//                            userId
//                    );
//
//                    return new ResourceNotFoundException(
//                            "User not found with id: " + userId
//                    );
//                });
//
//
//
//        // FIND SHOW
//
//
//        Show show = showRepository.findById(request.showId())
//                .orElseThrow(() -> {
//
//                    log.warn(
//                            "Show not found while creating booking: showId={}",
//                            request.showId()
//                    );
//
//                    return new ResourceNotFoundException(
//                            "Show not found with id: "
//                                    + request.showId()
//                    );
//                });
//
//
//
//        // VALIDATE SHOW STATUS
//
//
//        if (show.getStatus() != ShowStatus.SCHEDULED
//                && show.getStatus() != ShowStatus.OPEN) {
//
//            log.warn(
//                    "Booking not allowed for show: showId={}, status={}",
//                    show.getId(),
//                    show.getStatus()
//            );
//
//            throw new ResourceConflictException(
//                    "Booking is not allowed for this show"
//            );
//        }
//
//
//
//        // VALIDATE REQUEST
//
//
//        if (request.showSeatIds() == null
//                || request.showSeatIds().isEmpty()) {
//
//            throw new IllegalArgumentException(
//                    "At least one seat must be selected"
//            );
//        }
//
//
//        /*
//         * Prevent duplicate seat IDs in the same request.
//         *
//         * Example:
//         *
//         * [1, 2, 2, 3]
//         *
//         * should not be accepted.
//         */
//        Set<Long> uniqueSeatIds =
//                new HashSet<>(request.showSeatIds());
//
//        if (uniqueSeatIds.size()
//                != request.showSeatIds().size()) {
//
//            throw new ResourceConflictException(
//                    "Duplicate seats are not allowed"
//            );
//        }
//
//
//
//        // LOCK SHOW SEATS
//
//
//        LocalDateTime now =
//                LocalDateTime.now();
//
//
//        //it locks the seat for 10minutes till payment
//        LocalDateTime lockUntil =
//                now.plusMinutes(LOCK_DURATION_MINUTES);
//
//
//        List<ShowSeat> lockedSeats =
//                new ArrayList<>();
//
//
//        for (Long showSeatId : request.showSeatIds()) {
//
//            /*
//             * IMPORTANT:
//             *
//             * This query uses PESSIMISTIC_WRITE.
//             *
//             * Therefore another transaction trying to
//             * book the same ShowSeat has to wait until
//             * this transaction finishes.
//             */
//            ShowSeat showSeat =
//                    showSeatRepository
//                            .findByIdAndShowIdForUpdate(
//                                    showSeatId,
//                                    show.getId()
//                            )
//                            .orElseThrow(() -> {
//
//                                log.warn(
//                                        "Show seat not found: showSeatId={}, showId={}",
//                                        showSeatId,
//                                        show.getId()
//                                );
//
//                                return new ResourceNotFoundException(
//                                        "Show seat not found with id: "
//                                                + showSeatId
//                                );
//                            });
//
//
//            // CHECK CURRENT SEAT STATUS
//
//
//            if (showSeat.getStatus()
//                    == ShowSeatStatus.BLOCKED) {
//
//                throw new ResourceConflictException(
//                        "Seat is blocked: "
//                                + showSeat.getSeat().getSeatCode()
//                );
//            }
//
//
//            if (showSeat.getStatus()
//                    == ShowSeatStatus.BOOKED) {
//
//                throw new ResourceConflictException(
//                        "Seat is already booked: "
//                                + showSeat.getSeat().getSeatCode()
//                );
//            }
//
//
//            
//            // HANDLE EXISTING LOCK
//            
//
//            if (showSeat.getStatus()
//                    == ShowSeatStatus.LOCKED) {
//
//                /*
//                 * If the previous lock has not expired,
//                 * another customer currently owns the seat.
//                 */
//                if (showSeat.getLockUntil() != null
//                        && showSeat.getLockUntil()
//                        .isAfter(now)) {
//
//                    /*
//                     * Same user cannot create another booking
//                     * using a seat that they already locked.
//                     */
//                    if (userId.equals(
//                            showSeat.getLockedBy()
//                    )) {
//
//                        throw new ResourceConflictException(
//                                "Seat is already locked by you: "
//                                        + showSeat.getSeat().getSeatCode()
//                        );
//                    }
//
//                    throw new ResourceConflictException(
//                            "Seat is temporarily locked: "
//                                    + showSeat.getSeat().getSeatCode()
//                    );
//                }
//
//
//                /*
//                 * Lock has expired.
//                 *
//                 * We can safely reuse the seat.
//                 */
//                log.debug(
//                        "Expired seat lock detected: showSeatId={}",
//                        showSeatId
//                );
//
//                showSeat.setLockedBy(null);
//                showSeat.setLockUntil(null);
//                showSeat.setStatus(
//                        ShowSeatStatus.AVAILABLE
//                );
//            }
//
//
//            
//            // LOCK SEAT
//            
//
//            if (showSeat.getStatus()
//                    != ShowSeatStatus.AVAILABLE) {
//
//                throw new ResourceConflictException(
//                        "Seat is not available: "
//                                + showSeat.getSeat().getSeatCode()
//                );
//            }
//
//
//            showSeat.setStatus(
//                    ShowSeatStatus.LOCKED
//            );
//
//            showSeat.setLockedBy(userId);
//            showSeat.setLockUntil(lockUntil);
//
//            lockedSeats.add(showSeat);
//        }
//
//
//
//        // CALCULATE AMOUNTS
//
//
//        BigDecimal subtotal =
//                lockedSeats.stream()
//                        .map(ShowSeat::getPrice)
//                        .reduce(
//                                BigDecimal.ZERO,
//                                BigDecimal::add
//                        );
//
//
//        BigDecimal totalAmount =
//                subtotal
//                        .add(CONVENIENCE_FEE)
//                        .add(TAX);
//
//
//
//        // GET THEATER
//
//
//        /*
//         * Show
//         *   ↓
//         * Screen
//         *   ↓
//         * Theater
//         */
//        var theater =
//                show.getScreen().getTheater();
//
//        String sellerOrderNo =
//                "MOVIE-" + UUID.randomUUID();
//
//        // CREATE BOOKING
//
//
//        Booking booking = Booking.builder()
//                .bookingReference(
//                        generateBookingReference()
//                )
//                .user(user)
//                .show(show)
//                .subtotal(subtotal)
//                .convenienceFee(CONVENIENCE_FEE)
//                .tax(TAX)
//                .totalAmount(totalAmount)
//                .sellerOrderNo(sellerOrderNo)
//
//                /*
//                 * Copy theater cancellation policy
//                 * into booking snapshot.
//                 */
//                .cancellationAllowed(
//                        theater.getCancellationAllowed()
//                )
//                .cancellationDeadlineMinutes(
//                        theater.getCancellationDeadlineMinutes()
//                )
//                .refundPercentage(
//                        theater.getRefundPercentage()
//                )
//
//                .status(BookingStatus.PENDING)
//                .build();
//
//
//        Booking savedBooking =
//                bookingRepository.save(booking);
//
//
//
//
//        // CREATE BOOKING SEATS
//
//
//        List<BookingSeat> bookingSeats =
//                lockedSeats.stream()
//                        .map(showSeat ->
//                                BookingSeat.builder()
//                                        .booking(savedBooking)
//                                        .showSeat(showSeat)
//                                        .price(showSeat.getPrice())
//                                        .build()
//                        )
//                        .collect(Collectors.toList());
//
//
//        savedBooking.setBookingSeats(
//                bookingSeats
//        );
//
//
//
//        // SAVE
//
//
//        bookingRepository.save(savedBooking);
//
//
//
//        log.info(
//                "Booking created successfully: bookingId={}, reference={}, userId={}, showId={}, seatCount={}, total={}",
//                savedBooking.getId(),
//
//                savedBooking.getBookingReference(),
//                userId,
//                show.getId(),
//                lockedSeats.size(),
//                totalAmount
//        );
//
//
//        return bookingMapper.toResponse(
//                savedBooking,
//                bookingSeats
//        );
//    }
//
//
//
//    // GET BOOKING BY ID
//
//
//    @Override
//    @Transactional(readOnly = true)
//    public BookingResponse getBookingById(
//            Long id
//    ) {
//
//        log.debug(
//                "Fetching booking: bookingId={}",
//                id
//        );
//
//        Booking booking =
//                bookingRepository.findById(id)
//                        .orElseThrow(() ->
//                                new ResourceNotFoundException(
//                                        "Booking not found with id: "
//                                                + id
//                                )
//                        );
//
//        List<BookingSeat> bookingSeats =
//                bookingSeatRepository.findByBookingId(
//                        booking.getId()
//                );
//
//        return bookingMapper.toResponse(
//                booking,
//                bookingSeats
//        );
//    }
//
//
//
//    // GET BOOKING BY REFERENCE
//
//
//    @Override
//    @Transactional(readOnly = true)
//    public BookingResponse getBookingByReference(
//            String bookingReference
//    ) {
//
//        log.debug(
//                "Fetching booking by reference: {}",
//                bookingReference
//        );
//
//        Booking booking =
//                bookingRepository
//                        .findByBookingReference(
//                                bookingReference
//                        )
//                        .orElseThrow(() ->
//                                new ResourceNotFoundException(
//                                        "Booking not found with reference: "
//                                                + bookingReference
//                                )
//                        );
//        List<BookingSeat> bookingSeats =
//                bookingSeatRepository.findByBookingId(
//                        booking.getId()
//                );
//        return bookingMapper.toResponse(
//                booking,
//                bookingSeats
//        );
//    }
//
//
//
//    // GET USER BOOKINGS
//
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<BookingResponse> getBookingsByUserId(
//            Long userId
//    ) {
//
//        log.debug(
//                "Fetching bookings for userId={}",
//                userId
//        );
//
//        return bookingRepository
//                .findByUserId(userId)
//                .stream()
//                .map(booking -> {
//
//                    List<BookingSeat> bookingSeats =
//                            bookingSeatRepository.findByBookingId(
//                                    booking.getId()
//                            );
//
//                    return bookingMapper.toResponse(
//                            booking,
//                            bookingSeats
//                    );
//                })
//                .toList();
//    }
//
//
//
//
//    // BOOKING REFERENCE
//
//
//    private String generateBookingReference() {
//
//        return "BK-"
//                + UUID.randomUUID()
//                .toString()
//                .replace("-", "")
//                .substring(0, 20)
//                .toUpperCase();
//    }
//}

package com.example.MovieBooking.booking.service.impl;

import com.example.MovieBooking.booking.dto.mapper.BookingMapper;
import com.example.MovieBooking.booking.dto.request.CreateBookingRequest;
import com.example.MovieBooking.booking.dto.response.BookingResponse;
import com.example.MovieBooking.booking.dto.response.CancelBookingResponse;
import com.example.MovieBooking.booking.entity.Booking;
import com.example.MovieBooking.booking.entity.BookingSeat;
import com.example.MovieBooking.booking.enums.BookingStatus;

import com.example.MovieBooking.booking.repository.BookingRepository;
import com.example.MovieBooking.booking.repository.BookingSeatRepository;
import com.example.MovieBooking.booking.service.BookingService;
import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.payment.entity.Payment;
import com.example.MovieBooking.payment.enums.PaymentStatus;
import com.example.MovieBooking.payment.repository.PaymentRepository;
import com.example.MovieBooking.show.entity.Show;
import com.example.MovieBooking.show.enums.ShowStatus;
import com.example.MovieBooking.show.repository.ShowRepository;
import com.example.MovieBooking.showseat.entity.ShowSeat;
import com.example.MovieBooking.showseat.enums.ShowSeatStatus;
import com.example.MovieBooking.showseat.repository.ShowSeatRepository;
import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Comparator;
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final BookingSeatRepository bookingSeatRepository;
    private final PaymentRepository paymentRepository;
    /*
     * Seats remain locked for this amount of time
     * while the customer completes payment.
     */
    private static final int LOCK_DURATION_MINUTES = 10;
    private final Clock clock;

    /*
     * Currently no convenience fee or tax calculation
     * has been defined in the system.
     */
    private static final BigDecimal CONVENIENCE_FEE =
            BigDecimal.ZERO;

    private static final BigDecimal TAX =
            BigDecimal.ZERO;



    // CREATE BOOKING
   
@Transactional
    @Override
    public BookingResponse createBooking(
            Long userId,
            CreateBookingRequest request
    ) {

        log.info(
                "Creating booking: userId={}, showId={}, seatCount={}",
                userId,
                request.showId(),
                request.showSeatIds().size()
        );


        
        // FIND USER
        

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {

                    log.warn(
                            "User not found while creating booking: userId={}",
                            userId
                    );

                    return new ResourceNotFoundException(
                            "User not found with id: " + userId
                    );
                });


        
        // FIND SHOW
        

        Show show = showRepository.findById(request.showId())
                .orElseThrow(() -> {

                    log.warn(
                            "Show not found while creating booking: showId={}",
                            request.showId()
                    );

                    return new ResourceNotFoundException(
                            "Show not found with id: "
                                    + request.showId()
                    );
                });


        
        // VALIDATE SHOW STATUS
        

        if (show.getStatus() != ShowStatus.SCHEDULED
                && show.getStatus() != ShowStatus.OPEN) {

            log.warn(
                    "Booking not allowed for show: showId={}, status={}",
                    show.getId(),
                    show.getStatus()
            );

            throw new ResourceConflictException(
                    "Booking is not allowed for this show"
            );
        }


        
        // VALIDATE REQUEST
        

        if (request.showSeatIds() == null
                || request.showSeatIds().isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one seat must be selected"
            );
        }


     
        Set<Long> uniqueSeatIds =
                new HashSet<>(request.showSeatIds());

        if (uniqueSeatIds.size()
                != request.showSeatIds().size()) {

            throw new ResourceConflictException(
                    "Duplicate seats are not allowed"
            );
        }


        
        // LOCK SHOW SEATS
        

        LocalDateTime now =
                LocalDateTime.now();


        //it locks the seat for 10minutes till payment
        LocalDateTime lockUntil =
                now.plusMinutes(LOCK_DURATION_MINUTES);


        List<ShowSeat> lockedSeats =
                new ArrayList<>();


        List<Long> sortedSeatIds =
                request.showSeatIds()
                        .stream()
                        .distinct()
                        .sorted()
                        .toList();

        for (Long showSeatId : sortedSeatIds) {
            
            ShowSeat showSeat =
                    showSeatRepository
                            .findByIdAndShowIdForUpdate(
                                    showSeatId,
                                    show.getId()
                            )
                            .orElseThrow(() -> {

                                log.warn(
                                        "Show seat not found: showSeatId={}, showId={}",
                                        showSeatId,
                                        show.getId()
                                );

                                return new ResourceNotFoundException(
                                        "Show seat not found with id: "
                                                + showSeatId
                                );
                            });


            
            // CHECK CURRENT SEAT STATUS
            

            if (showSeat.getStatus()
                    == ShowSeatStatus.BLOCKED) {

                throw new ResourceConflictException(
                        "Seat is blocked: "
                                + showSeat.getSeat().getSeatCode()
                );
            }


            if (showSeat.getStatus()
                    == ShowSeatStatus.BOOKED) {

                throw new ResourceConflictException(
                        "Seat is already booked: "
                                + showSeat.getSeat().getSeatCode()
                );
            }


            
            // HANDLE EXISTING LOCK
            

            if (showSeat.getStatus()
                    == ShowSeatStatus.LOCKED) {

                /*
                 * If the previous lock has not expired,
                 * another customer currently owns the seat.
                 */
                if (showSeat.getLockUntil() != null
                        && showSeat.getLockUntil()
                        .isAfter(now)) {

                    /*
                     * Same user cannot create another booking
                     * using a seat that they already locked.
                     */
                    if (userId.equals(
                            showSeat.getLockedBy()
                    )) {

                        throw new ResourceConflictException(
                                "Seat is already locked by you: "
                                        + showSeat.getSeat().getSeatCode()
                        );
                    }

                    throw new ResourceConflictException(
                            "Seat is temporarily locked: "
                                    + showSeat.getSeat().getSeatCode()
                    );
                }


                /*
                 * Lock has expired.
                 *
                 * We can safely reuse the seat.
                 */
                log.debug(
                        "Expired seat lock detected: showSeatId={}",
                        showSeatId
                );

                showSeat.setLockedBy(null);
                showSeat.setLockUntil(null);
                showSeat.setStatus(
                        ShowSeatStatus.AVAILABLE
                );
            }


            
            // LOCK SEAT
            

            if (showSeat.getStatus()
                    != ShowSeatStatus.AVAILABLE) {

                throw new ResourceConflictException(
                        "Seat is not available: "
                                + showSeat.getSeat().getSeatCode()
                );
            }


            showSeat.setStatus(
                    ShowSeatStatus.LOCKED
            );

            showSeat.setLockedBy(userId);
            showSeat.setLockUntil(lockUntil);

            lockedSeats.add(showSeat);
        }


        
        // CALCULATE AMOUNTS
        

        BigDecimal subtotal =
                lockedSeats.stream()
                        .map(ShowSeat::getPrice)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );


        BigDecimal totalAmount =
                subtotal
                        .add(CONVENIENCE_FEE)
                        .add(TAX);

        var theater =
                show.getScreen().getTheater();

        String sellerOrderNo =
                "MOVIE-" + UUID.randomUUID().toString().replace("-","").substring(0,30);
        
        // CREATE BOOKING
        

        Booking booking = Booking.builder()
                .bookingReference(
                        generateBookingReference()
                )
                .user(user)
                .show(show)
                .subtotal(subtotal)
                .convenienceFee(CONVENIENCE_FEE)
                .tax(TAX)
                .totalAmount(totalAmount)
                .sellerOrderNo(sellerOrderNo)

                /*
                 * Copy theater cancellation policy
                 * into booking snapshot.
                 */
                .cancellationAllowed(
                        theater.getCancellationAllowed()
                )
                .cancellationDeadlineMinutes(
                        theater.getCancellationDeadlineMinutes()
                )
                .refundPercentage(
                        theater.getRefundPercentage()
                )

                .status(BookingStatus.PENDING)
                .build();


        Booking savedBooking =
                bookingRepository.save(booking);



        
        // CREATE BOOKING SEATS
        

        List<BookingSeat> bookingSeats =
                lockedSeats.stream()
                        .map(showSeat ->
                                BookingSeat.builder()
                                        .booking(savedBooking)
                                        .showSeat(showSeat)
                                        .price(showSeat.getPrice())
                                        .build()
                        )
                        .collect(Collectors.toList());


        savedBooking.setBookingSeats(
                bookingSeats
        );


        
        // SAVE
        

        bookingRepository.save(savedBooking);



        log.info(
                "Booking created successfully: bookingId={}, reference={}, userId={}, showId={}, seatCount={}, total={}",
                savedBooking.getId(),

                savedBooking.getBookingReference(),
                userId,
                show.getId(),
                lockedSeats.size(),
                totalAmount
        );


        return bookingMapper.toResponse(
                savedBooking,
                bookingSeats
        );
    }


   
    // GET BOOKING BY ID
  

    @Override
   // @Transactional(readOnly = true)
    public BookingResponse getBookingById(
            Long id
    ) {

        log.debug(
                "Fetching booking: bookingId={}",
                id
        );

        Booking booking =
                bookingRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Booking not found with id: "
                                                + id
                                )
                        );

        List<BookingSeat> bookingSeats =
                bookingSeatRepository.findByBookingId(
                        booking.getId()
                );

        return bookingMapper.toResponse(
                booking,
                bookingSeats
        );
    }

    // GET BOOKING BY REFERENCE
   
    @Override
    //@Transactional(readOnly = true)
    public BookingResponse getBookingByReference(
            String bookingReference
    ) {

        log.debug(
                "Fetching booking by reference: {}",
                bookingReference
        );

        Booking booking =
                bookingRepository
                        .findByBookingReference(
                                bookingReference
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Booking not found with reference: "
                                                + bookingReference
                                )
                        );
        List<BookingSeat> bookingSeats =
                bookingSeatRepository.findByBookingId(
                        booking.getId()
                );
        return bookingMapper.toResponse(
                booking,
                bookingSeats
        );
    }


     
    // GET USER BOOKINGS
     

    @Override
   // @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByUserId(
            Long userId
    ) {

        log.debug(
                "Fetching bookings for userId={}",
                userId
        );

        return bookingRepository
                .findByUserId(userId)
                .stream()
                .map(booking -> {

                    List<BookingSeat> bookingSeats =
                            bookingSeatRepository.findByBookingId(
                                    booking.getId()
                            );

                    return bookingMapper.toResponse(
                            booking,
                            bookingSeats
                    );
                })
                .toList();
    }



     
    // BOOKING REFERENCE
     

    private String generateBookingReference() {

        return "BK-"
                + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 20)
                .toUpperCase();
    }

//    @Override
//    public CancelBookingResponse cancelBooking(
//            Long userId,
//            String bookingReference
//    ) {
//
//        log.info(
//                "Cancellation requested: userId={}, bookingReference={}",
//                userId,
//                bookingReference
//        );
//
//        /*
//         * Find booking.
//         */
//        Booking booking =
//                bookingRepository
//                        .findByBookingReference(bookingReference)
//                        .orElseThrow(() ->
//                                new ResourceNotFoundException(
//                                        "Booking not found with reference: "
//                                                + bookingReference
//                                )
//                        );
//
//        /*
//         * Verify ownership.
//         */
//        if (!booking.getUser().getId().equals(userId)) {
//
//            throw new ResourceConflictException(
//                    "You are not allowed to cancel this booking"
//            );
//        }
//
//        /*
//         * Only confirmed bookings can be cancelled.
//         */
//        if (booking.getStatus() != BookingStatus.CONFIRMED) {
//
//            throw new ResourceConflictException(
//                    "Only confirmed bookings can be cancelled"
//            );
//        }
//
//        /*
//         * Check whether cancellation is allowed.
//         */
//        if (!Boolean.TRUE.equals(
//                booking.getCancellationAllowed()
//        )) {
//
//            throw new ResourceConflictException(
//                    "Cancellation is not allowed for this booking"
//            );
//        }
//
//        /*
//         * Check cancellation deadline.
//         *
//         * Example:
//         *
//         * Show starts at 8:00 PM
//         * Deadline = 30 minutes
//         *
//         * Cancellation allowed until 7:30 PM.
//         */
//        LocalDateTime now =
//                LocalDateTime.now();
//
//        LocalDateTime cancellationDeadline =
//                booking.getShow()
//                        .getStartTime()
//                        .minusMinutes(
//                                booking.getCancellationDeadlineMinutes()
//                        );
//
//        if (now.isAfter(cancellationDeadline)) {
//
//            throw new ResourceConflictException(
//                    "Cancellation deadline has passed"
//            );
//        }
//
//        /*
//         * Calculate refund.
//         *
//         * Example:
//         *
//         * Booking = RM 100
//         * Refund percentage = 80%
//         *
//         * Refund = RM 80
//         */
//        BigDecimal refundPercentage =
//                booking.getRefundPercentage();
//
//        if (refundPercentage == null) {
//            refundPercentage = BigDecimal.ZERO;
//        }
//
//        BigDecimal refundAmount =
//                booking.getTotalAmount()
//                        .multiply(refundPercentage)
//                        .divide(
//                                BigDecimal.valueOf(100)
//                        )
//                        .setScale(
//                                2,
//                                java.math.RoundingMode.HALF_UP
//                        );
//
//        /*
//         * Find booking seats.
//         */
//        List<BookingSeat> bookingSeats =
//                bookingSeatRepository.findByBookingId(
//                        booking.getId()
//                );
//
//        /*
//         * Lock every ShowSeat before releasing it.
//         *
//         * This prevents another transaction from changing
//         * the same seat while cancellation is happening.
//         */
//
//
////        List<ShowSeat> lockedShowSeats =
////                new ArrayList<>();
//
//
//        for (BookingSeat bookingSeat : bookingSeats) {
//
//            ShowSeat showSeat =
//                    showSeatRepository
//                            .findByIdForUpdate(
//                                    bookingSeat
//                                            .getShowSeat()
//                                            .getId()
//                            )
//                            .orElseThrow(() ->
//                                    new IllegalStateException(
//                                            "Show seat not found: "
//                                                    + bookingSeat
//                                                    .getShowSeat()
//                                                    .getId()
//                                    )
//                            );
//
//            /*
//             * We expect the seat to belong to this booking
//             * and currently be BOOKED.
//             */
//            if (showSeat.getStatus()
//                    != ShowSeatStatus.BOOKED) {
//
//                throw new ResourceConflictException(
//                        "Seat is no longer booked: "
//                                + showSeat.getSeat().getSeatCode()
//                );
//            }
//
//
//            /*
//             * Store the already locked entity.
//             *
//             * This entity will be reused below when
//             * changing BOOKED -> AVAILABLE.
//             */
//         //   lockedShowSeats.add(showSeat);
//        }
//
//        /*
//         * Release seats.
//         *
//         * BOOKED -> AVAILABLE
//         */
////        for (BookingSeat bookingSeat : bookingSeats) {
////
////            ShowSeat showSeat =
////                    showSeatRepository
////                            .findByIdForUpdate(
////                                    bookingSeat
////                                            .getShowSeat()
////                                            .getId()
////                            )
////                            .orElseThrow(() ->
////                                    new IllegalStateException(
////                                            "Show seat not found"
////                                    )
////                            );
////
////            for (ShowSeat showSeat : lockedShowSeats) {
////            showSeat.setStatus(
////                    ShowSeatStatus.AVAILABLE
////            );
////
////            showSeat.setLockedBy(null);
////            showSeat.setLockUntil(null);
////        }
////}
//
//
//        List<ShowSeat> lockedShowSeats = new ArrayList<>();
//
//        for (BookingSeat bookingSeat : bookingSeats) {
//
//            Long showSeatId = bookingSeat.getShowSeat().getId();
//
//            ShowSeat showSeat =
//                    showSeatRepository
//                            .findByIdForUpdate(showSeatId)
//                            .orElseThrow(() ->
//                                    new IllegalStateException(
//                                            "Show seat not found: " + showSeatId
//                                    )
//                            );
//
//            /*
//             * A confirmed booking should own a BOOKED seat.
//             */
//            if (showSeat.getStatus() != ShowSeatStatus.BOOKED) {
//
//                throw new ResourceConflictException(
//                        "Seat is no longer booked: "
//                                + showSeat.getSeat().getSeatCode()
//                );
//            }
//
//            /*
//             * Keep the locked entity.
//             */
//            lockedShowSeats.add(showSeat);
//        }
//
//        /*
//         * Release all seats.
//         *
//         * BOOKED -> AVAILABLE
//         */
//        for (ShowSeat showSeat : lockedShowSeats) {
//
//            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
//            showSeat.setLockedBy(null);
//            showSeat.setLockUntil(null);
//        }
//        /*
//         * Cancel booking.
//         */
//        booking.setStatus(
//                BookingStatus.CANCELLED
//        );
//
//        bookingRepository.save(booking);
//
//        log.info(
//                "Booking cancelled successfully: bookingId={}, reference={}, userId={}, refundAmount={}",
//                booking.getId(),
//                booking.getBookingReference(),
//                userId,
//                refundAmount
//        );
//
//        return new CancelBookingResponse(
//                booking.getBookingReference(),
//                booking.getStatus(),
//                booking.getTotalAmount(),
//                refundPercentage,
//                refundAmount,
//                "Booking cancelled successfully. Refund amount: "
//                        + refundAmount
//        );
//    }

@Transactional
@Override
public CancelBookingResponse cancelBooking(
        Long userId,
        String bookingReference
) {

    log.info(
            "Cancellation requested: userId={}, bookingReference={}",
            userId,
            bookingReference
    );

    /*
     * 1. Find booking
     */
    Booking booking =
            bookingRepository
                    .findByBookingReferenceForUpdate(bookingReference)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Booking not found with reference: "
                                            + bookingReference
                            )
                    );

    /*
     * 2. Verify ownership
     */
    if (!booking.getUser().getId().equals(userId)) {

        throw new ResourceConflictException(
                "You are not allowed to cancel this booking"
        );
    }

    /*
     * 3. Only CONFIRMED bookings can be cancelled.
     */
    if (booking.getStatus() != BookingStatus.CONFIRMED) {

        throw new ResourceConflictException(
                "Only confirmed bookings can be cancelled"
        );
    }

    /*
     * 4. Check whether cancellation is allowed
     *    according to the theater policy.
     */
    if (!Boolean.TRUE.equals(
            booking.getCancellationAllowed()
    )) {

        throw new ResourceConflictException(
                "Cancellation is not allowed for this booking"
        );
    }

    /*
     * 5. Check cancellation deadline.
     *
     * Example:
     *
     * Show starts      = 8:00 PM
     * Deadline minutes = 30
     *
     * Cancellation allowed until 7:30 PM.
     */

    LocalDateTime now = LocalDateTime.now(clock);

    LocalDateTime cancellationDeadline =
            booking.getShow()
                    .getStartTime()
                    .minusMinutes(
                            booking.getCancellationDeadlineMinutes()
                    );

    if (now.isAfter(cancellationDeadline)) {

        throw new ResourceConflictException(
                "Cancellation deadline has passed"
        );
    }

    /*
     * 6. Calculate refund amount.
     *
     * Example:
     *
     * Total amount      = RM 100
     * Refund percentage = 80%
     *
     * Refund amount = RM 80
     */
    BigDecimal refundPercentage =
            booking.getRefundPercentage();

    if (refundPercentage == null) {
        refundPercentage = BigDecimal.ZERO;
    }

    BigDecimal refundAmount =
            booking.getTotalAmount()
                    .multiply(refundPercentage)
                    .divide(
                            BigDecimal.valueOf(100),
                            2,
                            java.math.RoundingMode.HALF_UP
                    );

    Payment payment =
            paymentRepository
                    .findByBookingId(booking.getId())
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Payment not found for booking"
                            )
                    );

    if (payment.getStatus() != PaymentStatus.SUCCESS) {
        throw new ResourceConflictException(
                "Booking does not have a successful payment"
        );
    }

    /*
     * 7. Find all seats belonging to this booking.
     */
    List<BookingSeat> bookingSeats =
            bookingSeatRepository.findByBookingId(
                    booking.getId()
            );

    if (bookingSeats.isEmpty()) {

        throw new IllegalStateException(
                "Booking has no seats"
        );
    }

    /*
     * 8. Sort booking seats by ShowSeat ID.
     *
     * IMPORTANT:
     *
     * Every flow that locks multiple ShowSeat rows
     * must use the same deterministic order.
     *
     * This prevents transactions from acquiring
     * multiple seat locks in different orders,
     * which can cause database deadlocks.
     */
    List<BookingSeat> sortedBookingSeats =
            bookingSeats.stream()
                    .sorted(
                            Comparator.comparing(
                                    bookingSeat ->
                                            bookingSeat
                                                    .getShowSeat()
                                                    .getId()
                            )
                    )
                    .toList();

    /*
     * 9. Lock every ShowSeat.
     *
     * IMPORTANT:
     *
     * We lock ALL seats first and validate ALL seats
     * before changing any seat.
     *
     * This prevents partial cancellation.
     */
    List<ShowSeat> lockedShowSeats =
            new ArrayList<>();

    for (BookingSeat bookingSeat : sortedBookingSeats) {

        Long showSeatId =
                bookingSeat.getShowSeat().getId();

        ShowSeat showSeat =
                showSeatRepository
                        .findByIdForUpdate(showSeatId)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Show seat not found: "
                                                + showSeatId
                                )
                        );

        /*
         * A confirmed booking must still own a BOOKED seat.
         */
        if (showSeat.getStatus()
                != ShowSeatStatus.BOOKED) {

            throw new ResourceConflictException(
                    "Seat is no longer booked: "
                            + showSeat.getSeat().getSeatCode()
            );
        }

        /*
         * Keep the locked entity.
         */
        lockedShowSeats.add(showSeat);
    }

    /*
     * 10. Release all seats.
     *
     * BOOKED -> AVAILABLE
     */
    for (ShowSeat showSeat : lockedShowSeats) {

        showSeat.setStatus(
                ShowSeatStatus.AVAILABLE
        );

        showSeat.setLockedBy(null);
        showSeat.setLockUntil(null);
    }

    /*
     * 11. Record refund.
     *
     * Current integration is a mock refund, so we treat
     * the refund as immediately successful.
     *
     * With a real Mobi refund API, REFUNDED should only
     * be set after Mobi confirms the refund.
     */
    payment.setRefundAmount(refundAmount);
    payment.setStatus(PaymentStatus.REFUNDED);

    paymentRepository.save(payment);

    booking.setStatus(BookingStatus.CANCELLED);
    bookingRepository.save(booking);
    /*
     * 12. Cancel booking.
     */
    booking.setStatus(
            BookingStatus.CANCELLED
    );

    bookingRepository.save(booking);

    /*
     * 13. Log cancellation and refund.
     */
    log.info(
            "Booking cancelled and refund recorded successfully: " +
                    "bookingId={}, reference={}, userId={}, " +
                    "paymentId={}, refundAmount={}, paymentStatus={}",
            booking.getId(),
            booking.getBookingReference(),
            userId,
            payment.getId(),
            refundAmount,
            payment.getStatus()
    );

    /*
     * 14. Return cancellation result.
     */
    return new CancelBookingResponse(
            booking.getBookingReference(),
            booking.getStatus(),
            booking.getTotalAmount(),
            refundPercentage,
            refundAmount,
            "Booking cancelled successfully. Refund amount: "
                    + refundAmount
    );

}}