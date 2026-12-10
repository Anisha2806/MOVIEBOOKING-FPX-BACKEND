package com.example.MovieBooking.movie.service;

import com.example.MovieBooking.movie.dto.request.CreateMovieRR;
import com.example.MovieBooking.movie.dto.response.MovieRequestResponse;
import com.example.MovieBooking.movie.enums.MovieRequestStatus;

import java.util.List;

public interface MovieRequestService {

    MovieRequestResponse createRequest(
            CreateMovieRR request
    );

    MovieRequestResponse getRequestById(Long id);

    List<MovieRequestResponse> getMyRequests();

    List<MovieRequestResponse> getMyRequestsByStatus(
            MovieRequestStatus status
    );

    List<MovieRequestResponse> getAllRequests();

    List<MovieRequestResponse> getRequestsByStatus(
            MovieRequestStatus status
    );

    MovieRequestResponse approveRequest(
            Long requestId,
            String adminComment
    );

    MovieRequestResponse rejectRequest(
            Long requestId,
            String adminComment
    );
}