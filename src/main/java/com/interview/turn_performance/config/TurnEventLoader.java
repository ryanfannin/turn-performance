package com.interview.turn_performance.config;

import com.interview.turn_performance.entity.TurnEvent;
import com.interview.turn_performance.repository.TurnEventRepository;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class TurnEventLoader implements ApplicationRunner {

    private final TurnEventRepository turnEventRepository;

    @Value("${app.events.location:classpath:events.json}")
    private Resource eventsResource;

    @Override
    public void run(final ApplicationArguments args) throws IOException {
        final List<EventRecord> records;
        try (InputStream in = eventsResource.getInputStream()) {
            records = JsonMapper.builder().build().readValue(in, new TypeReference<List<EventRecord>>() { });
        }

        // The provided file contains exact duplicate events, so keep one per eventId
        final var uniqueEvents = new LinkedHashMap<String, TurnEvent>();
        records.forEach(r -> uniqueEvents.putIfAbsent(r.eventId(), new TurnEvent(r.eventId(), r.flightNumber(),
                r.airportCode(), r.eventType(), r.state(), r.eventDateTime())));

        turnEventRepository.saveAll(uniqueEvents.values());
        log.info("Loaded {} turn events ({} duplicates ignored)", uniqueEvents.size(), records.size() - uniqueEvents.size());
    }

    private record EventRecord(String eventId, String flightNumber, String airportCode, String eventType,
                               String state, LocalDateTime eventDateTime) {

    }
}
