package org.example.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.model.Mission;
import org.example.service.MissionArchiveService;
import org.example.service.MissionImportService;
import org.example.service.MissionReportService;
import org.example.web.dto.ApiErrorDto;
import org.example.web.dto.MissionDetailsDto;
import org.example.web.dto.MissionReportDto;
import org.example.web.dto.MissionSummaryDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/missions")
@Tag(name = "Missions", description = "Операции с архивом миссий")
public class MissionApiController {

    private final MissionArchiveService archiveService;
    private final MissionImportService importService;
    private final MissionReportService reportService;

    public MissionApiController(
            MissionArchiveService archiveService,
            MissionImportService importService,
            MissionReportService reportService
    ) {
        this.archiveService = archiveService;
        this.importService = importService;
        this.reportService = reportService;
    }

    @GetMapping
    @Operation(
            summary = "Получить список миссий",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Список миссий получен")
            }
    )
    public List<MissionSummaryDto> list() {
        return archiveService.findAll().stream()
                .map(MissionSummaryDto::from)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить миссию по ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Миссия найдена"),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Миссия не найдена",
                            content = @Content(schema = @Schema(implementation = ApiErrorDto.class))
                    )
            }
    )
    public MissionDetailsDto get(@PathVariable Long id) {
        return MissionDetailsDto.from(archiveService.findById(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Загрузить файл миссии",
            description = "Поддерживаются JSON, YAML, XML, TXT и файлы без расширения",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Миссия сохранена"),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Файл не выбран, формат не поддержан или данные некорректны",
                            content = @Content(schema = @Schema(implementation = ApiErrorDto.class))
                    )
            }
    )
    public MissionDetailsDto upload(
            @Parameter(description = "Файл миссии", required = true)
            @RequestParam("file") MultipartFile file
    ) {
        Mission mission = importService.importMission(file);
        return MissionDetailsDto.from(mission);
    }

    @GetMapping("/{id}/report")
    @Operation(
            summary = "Сформировать отчет по миссии",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Отчет сформирован"),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Некорректный формат отчета",
                            content = @Content(schema = @Schema(implementation = ApiErrorDto.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Миссия не найдена",
                            content = @Content(schema = @Schema(implementation = ApiErrorDto.class))
                    )
            }
    )
    public MissionReportDto report(
            @PathVariable Long id,
            @Parameter(description = "Формат отчета: text или json")
            @RequestParam(defaultValue = "text") String format
    ) {
        Mission mission = archiveService.findById(id);
        String normalizedFormat = reportService.normalizeFormat(format);
        String report = reportService.createReport(id, normalizedFormat);
        return new MissionReportDto(id, mission.getMissionId(), normalizedFormat, report);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Удалить миссию из архива",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Миссия удалена"),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Миссия не найдена",
                            content = @Content(schema = @Schema(implementation = ApiErrorDto.class))
                    )
            }
    )
    public void delete(@PathVariable Long id) {
        archiveService.deleteById(id);
    }
}
