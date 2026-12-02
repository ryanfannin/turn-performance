package com.interview.turn_performance.service;


import com.interview.turn_performance.dto.AirportPerformanceDetail;
import com.interview.turn_performance.entity.TurnEvent;
import com.interview.turn_performance.exception.UnknownAirportException;
import com.interview.turn_performance.repository.TurnEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PerformanceService {

    private final TurnEventRepository turnEventRepository;

    public AirportPerformanceDetail getPerformanceForAirport(String airportCode) {

        final var turnEvents = turnEventRepository.findAllById(
                turnEventRepository.findAllByAirportCode(airportCode)
                        .stream()
                        .map(TurnEvent::getEventId)
                        .toList()
        );

        if (turnEvents.isEmpty()) {
            throw new UnknownAirportException(airportCode);
        }

        throw new UnsupportedOperationException("Not implemented yet");
    }

}
