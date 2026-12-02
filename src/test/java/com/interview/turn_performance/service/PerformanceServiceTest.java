package com.interview.turn_performance.service;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.interview.turn_performance.exception.UnknownAirportException;
import com.interview.turn_performance.repository.TurnEventRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PerformanceServiceTest {

    @Mock
    private TurnEventRepository turnEventRepository;

    private final PerformanceService service = new PerformanceService(turnEventRepository);

    @Test
    void thatUnknownAirportExceptionIsThrownWhenAirportCodeIsNotFound() {
        final var airportCode = "XYZ";

        when(turnEventRepository.findAllByAirportCode(airportCode)).thenReturn(List.of());

        assertThatThrownBy(() -> service.getPerformanceForAirport(airportCode))
                .isInstanceOf(UnknownAirportException.class)
                .hasMessage("Unknown airport code: " + airportCode);
    }

}
