package com.interview.turn_performance.service;

import com.interview.turn_performance.dto.SlaDefinition;
import com.interview.turn_performance.repository.SlaDefinitionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SlaService {

    private final SlaDefinitionRepository slaDefinitionRepository;

    public List<SlaDefinition> getSlas() {
        return slaDefinitionRepository.findAll().stream()
                .map(sla -> new SlaDefinition(sla.getAirportCode(), sla.getTargetTurnMinutes()))
                .toList();
    }

}
