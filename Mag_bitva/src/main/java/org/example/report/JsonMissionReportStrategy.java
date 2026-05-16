package org.example.report;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.model.Mission;

public class JsonMissionReportStrategy implements MissionReportStrategy {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Override
    public String createReport(Mission mission) {
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(mission);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Не удалось сформировать JSON-отчёт", e);
        }
    }
}
