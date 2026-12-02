package com.interview.turn_performance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "sla_definition")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SlaDefinitionEntity {

    @Id
    @Column(name = "airport_code", length = 3)
    private String airportCode;

    @Column(name = "target_turn_minutes", nullable = false)
    private int targetTurnMinutes;
}
