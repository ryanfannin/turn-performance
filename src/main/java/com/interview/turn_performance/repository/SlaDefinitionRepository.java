package com.interview.turn_performance.repository;

import com.interview.turn_performance.entity.SlaDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SlaDefinitionRepository extends JpaRepository<SlaDefinition, String> {

    SlaDefinition findByAirportCode(String airportCode);

}
