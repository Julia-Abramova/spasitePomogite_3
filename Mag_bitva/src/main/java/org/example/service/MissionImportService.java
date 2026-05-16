package org.example.service;

import org.example.model.ConcreteMissionBuilder;
import org.example.model.Director;
import org.example.model.Mission;
import org.example.model.RawMissionData;
import org.example.parsers.MissionParseException;
import org.example.parsers.MissionParserChain;
import org.example.repository.MissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class MissionImportService {

    private final MissionRepository missionRepository;

    public MissionImportService(MissionRepository missionRepository) {
        this.missionRepository = missionRepository;
    }

    @Transactional
    public Mission importMission(MultipartFile file) {
        validateFile(file);

        String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "mission";
        Path tempDir = null;
        Path tempFile = null;
        try {
            tempDir = Files.createTempDirectory("mission-upload-");
            tempFile = tempDir.resolve(safeFilename(originalFilename));
            file.transferTo(tempFile);

            RawMissionData rawData = MissionParserChain.parse(tempFile.toFile());
            Mission mission = new Director(new ConcreteMissionBuilder()).constructMission(rawData);
            validateMission(mission);

            missionRepository.findByMissionId(mission.getMissionId())
                    .ifPresent(existing -> mission.setId(existing.getId()));

            return missionRepository.save(mission);
        } catch (MissionParseException e) {
            throw new MissionImportException("Не удалось разобрать файл миссии: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new MissionImportException("Не удалось обработать загруженный файл", e);
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                }
            }
            if (tempDir != null) {
                try {
                    Files.deleteIfExists(tempDir);
                } catch (IOException ignored) {
                }
            }
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new MissionImportException("Файл миссии не выбран или пуст");
        }
    }

    private void validateMission(Mission mission) {
        if (mission.getMissionId() == null || mission.getMissionId().isBlank()) {
            throw new MissionImportException("В файле миссии отсутствует missionId");
        }
    }

    private String safeFilename(String filename) {
        String normalized = filename.replace('\\', '/');
        String safe = Path.of(normalized).getFileName().toString();
        if (safe.isBlank()) {
            return "mission";
        }
        return safe;
    }
}
