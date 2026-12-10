package com.example.MovieBooking.show.service;


import com.example.MovieBooking.show.dto.CreateShowRequest;
import com.example.MovieBooking.show.dto.UpdateShowRequest;
import com.example.MovieBooking.show.dto.ShowResponse;
import com.example.MovieBooking.show.enums.ShowStatus;

import java.util.List;

public interface ShowService {

    ShowResponse createShow(
            Long theaterId,
            Long screenId,
            CreateShowRequest request
    );

    ShowResponse getShowById(
            Long id
    );

    List<ShowResponse> getAllShows();

    List<ShowResponse> getShowsByScreenId(
            Long theaterId,
            Long screenId
    );

    List<ShowResponse> getShowsByMovieId(
            Long movieId
    );

    List<ShowResponse> getShowsByScreenAndStatus(
            Long theaterId,
            Long screenId,
            ShowStatus status
    );

    ShowResponse updateShow(
            Long id,
            UpdateShowRequest request
    );

    void openShow(
            Long id
    );

    void cancelShow(
            Long id
    );

    void startShow(
            Long id
    );

    void completeShow(
            Long id
    );
}