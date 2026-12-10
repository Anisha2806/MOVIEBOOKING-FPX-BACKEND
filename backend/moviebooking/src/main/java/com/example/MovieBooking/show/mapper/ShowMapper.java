package com.example.MovieBooking.show.mapper;

import com.example.MovieBooking.movie.entity.Movie;
import com.example.MovieBooking.screen.entity.Screen;
import com.example.MovieBooking.show.dto.CreateShowRequest;
import com.example.MovieBooking.show.dto.UpdateShowRequest;
import com.example.MovieBooking.show.dto.ShowResponse;
import com.example.MovieBooking.show.entity.Show;
import org.springframework.stereotype.Component;

@Component
public class ShowMapper {

    public Show toEntity(
            CreateShowRequest request,
            Movie movie,
            Screen screen
    ) {

        return Show.builder()
                .movie(movie)
                .screen(screen)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .build();
    }


    public void updateEntity(
            Show show,
            UpdateShowRequest request,
            Movie movie
    ) {

        show.setMovie(movie);
        show.setStartTime(request.startTime());
        show.setEndTime(request.endTime());
    }


    public ShowResponse toResponse(
            Show show
    ) {

        return new ShowResponse(
                show.getId(),
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getScreen().getTheater().getId(),
                show.getScreen().getId(),
                show.getScreen().getName(),
                show.getStartTime(),
                show.getEndTime(),
                show.getStatus(),
                show.getCreatedAt(),
                show.getUpdatedAt()
        );
    }
}