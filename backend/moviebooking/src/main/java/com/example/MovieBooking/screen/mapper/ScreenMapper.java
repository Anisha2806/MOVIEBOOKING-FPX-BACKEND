package com.example.MovieBooking.screen.mapper;


import com.example.MovieBooking.screen.dto.request.CreateScreenRequest;
import com.example.MovieBooking.screen.dto.request.UpdateScreenRequest;
import com.example.MovieBooking.screen.dto.response.ScreenResponse;
import com.example.MovieBooking.screen.entity.Screen;
import com.example.MovieBooking.theater.entity.Theater;
import org.springframework.stereotype.Component;

@Component
public class ScreenMapper {
    public Screen toEntity(
            CreateScreenRequest request,
            Theater theater
    ) {

        return Screen.builder()
               // .theaterId(request.theaterId())
                .theater(theater)
                .name(request.name().trim())
                .capacity(request.capacity())
                .screenType(request.screenType())
                .audioType(request.audioType())
                .build();
    }

    public void updateEntity(
            Screen screen,
            UpdateScreenRequest request
    ) {

        screen.setName(
                request.name().trim()
        );

        screen.setCapacity(
                request.capacity()
        );

        screen.setScreenType(
                request.screenType()
        );

        screen.setAudioType(
                request.audioType()
        );
    }


    public ScreenResponse toResponse(
            Screen screen
    ) {

        return new ScreenResponse(
                screen.getId(),
               // screen.getTheaterId(),
                screen.getTheater().getId(),
                screen.getName(),
                screen.getCapacity(),
                screen.getScreenType(),
                screen.getAudioType(),
                screen.getStatus(),
                screen.getCreatedAt(),
                screen.getUpdatedAt()
        );
    }
}


