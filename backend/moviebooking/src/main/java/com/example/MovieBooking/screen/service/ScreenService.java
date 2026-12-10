package com.example.MovieBooking.screen.service;

import com.example.MovieBooking.screen.dto.request.CreateScreenRequest;
import com.example.MovieBooking.screen.dto.request.UpdateScreenRequest;
import com.example.MovieBooking.screen.dto.response.ScreenResponse;
import com.example.MovieBooking.screen.enums.AudioType;
import com.example.MovieBooking.screen.enums.ScreenStatus;
import com.example.MovieBooking.screen.enums.ScreenType;

import java.util.List;

public interface ScreenService {


        ScreenResponse createScreen(
                CreateScreenRequest request
        );

        ScreenResponse getScreenById(
                Long id
        );

        List<ScreenResponse> getAllScreens();

        List<ScreenResponse> getScreensByTheaterId(
                Long theaterId
        );

        List<ScreenResponse> getActiveScreensByTheaterId(
                Long theaterId
        );

        List<ScreenResponse> getScreensByTheaterAndType(
                Long theaterId,
                ScreenType screenType
        );

        List<ScreenResponse> getScreensByTheaterAndAudioType(
                Long theaterId,
                AudioType audioType
        );

        List<ScreenResponse> getScreensByTheaterAndTypeAndAudio(
                Long theaterId,
                ScreenType screenType,
                AudioType audioType
        );

        List<ScreenResponse> getScreensByTheaterFilters(
                Long theaterId,
                ScreenType screenType,
                AudioType audioType,
                ScreenStatus status
        );

        List<ScreenResponse> getScreensByStatus(
                ScreenStatus status
        );

        ScreenResponse updateScreen(
                Long id,
                UpdateScreenRequest request
        );

        void activateScreen(Long id);

        void deactivateScreen(Long id);

        List<Long> findTheaterIdsByFilters(
                ScreenType screenType,
                AudioType audioType,
                ScreenStatus status
        );
    }



