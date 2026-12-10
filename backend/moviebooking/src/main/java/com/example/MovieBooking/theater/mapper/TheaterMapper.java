package com.example.MovieBooking.theater.mapper;
import com.example.MovieBooking.theater.dto.CreateTheaterRequest;
import com.example.MovieBooking.theater.dto.TheaterResponse;
import com.example.MovieBooking.theater.dto.UpdateCancellationPolicyRequest;
import com.example.MovieBooking.theater.dto.UpdateTheaterRequest;
import com.example.MovieBooking.theater.entity.Theater;
import com.example.MovieBooking.user.entity.Manager;
import com.example.MovieBooking.user.entity.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TheaterMapper {


    public Theater toEntity(CreateTheaterRequest request) {

        return Theater.builder()
                .name(request.name().trim())
                .address(request.address().trim())
                .city(request.city().trim())
                .state(request.state().trim())
                .postalCode(request.postalCode().trim())
                .phone(request.phone().trim())
                .description(
                        request.description() != null
                                ? request.description().trim()
                                : null
                )
                .cancellationAllowed(
                        request.cancellationAllowed() != null
                                ? request.cancellationAllowed()
                                : true
                )
                .cancellationDeadlineMinutes(
                        request.cancellationDeadlineMinutes() != null
                                ? request.cancellationDeadlineMinutes()
                                : 120
                )
                .refundPercentage(
                        request.refundPercentage() != null
                                ? request.refundPercentage()
                                : BigDecimal.valueOf(100.00)
                )
                .build();
    }
    public void updateEntity(
            Theater theater,
            UpdateTheaterRequest request
    ) {

        theater.setName(request.name().trim());
        theater.setAddress(request.address().trim());
        theater.setCity(request.city().trim());
        theater.setState(request.state().trim());
        theater.setPostalCode(request.postalCode().trim());
        theater.setPhone(request.phone().trim());

        theater.setDescription(
                request.description() != null
                        ? request.description().trim()
                        : null
        );
    }
    public void updateCancellationPolicy(
            Theater theater,
            UpdateCancellationPolicyRequest request
    ) {

        theater.setCancellationAllowed(
                request.cancellationAllowed()
        );

        theater.setCancellationDeadlineMinutes(
                request.cancellationDeadlineMinutes()
        );

        theater.setRefundPercentage(
                request.refundPercentage()
        );
    }
    public TheaterResponse toResponse(Theater theater) {

        return new TheaterResponse(
                theater.getId(),
                theater.getName(),
                theater.getAddress(),
                theater.getCity(),
                theater.getState(),
                theater.getPostalCode(),
                theater.getPhone(),
                theater.getDescription(),
                theater.getStatus(),

                theater.getManager() != null
                        ? theater.getManager().getId()
                        : null,

                theater.getManager() != null
                        ? theater.getManager()
                          .getUser()
                          .getFirstName()
                          + " "
                          + theater.getManager()
                            .getUser()
                            .getLastName()
                        : null,

                theater.getCancellationAllowed(),
                theater.getCancellationDeadlineMinutes(),
                theater.getRefundPercentage(),
                theater.getCreatedAt(),
                theater.getUpdatedAt()
        );
    }
}
