package com.interview.turn_performance.service;


import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.interview.turn_performance.dto.SlaDefinition;
import com.interview.turn_performance.entity.SlaDefinitionEntity;
import com.interview.turn_performance.repository.SlaDefinitionRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class SlaServiceTest {

    @Mock
    SlaDefinitionRepository slaDefinitionRepository;

    @Test
    void testThatSlaServiceReturnsSlaDefinition() {
        final var service = new SlaService(slaDefinitionRepository);

        when(slaDefinitionRepository.findAll()).thenReturn(List.of(
                new SlaDefinitionEntity("LGW", 40),
                new SlaDefinitionEntity("LTN", 35)
        ));

        final var actual = service.getSlas();
        assertThat(actual).containsExactlyInAnyOrder(
                new SlaDefinition("LGW", 40),
                new SlaDefinition("LTN", 35)
        );
    }

    @Test
    void testThatSlaServiceReturnsEmptyListWhenNoSlaDefinitions() {
        final var service = new SlaService(slaDefinitionRepository);

        when(slaDefinitionRepository.findAll()).thenReturn(List.of());

        final var actual = service.getSlas();
        assertThat(actual).isEmpty();
    }

}
