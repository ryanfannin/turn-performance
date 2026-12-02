package com.interview.turn_performance.repository;

import com.interview.turn_performance.entity.TurnEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TurnEventRepository extends JpaRepository<TurnEvent, String> {

}
