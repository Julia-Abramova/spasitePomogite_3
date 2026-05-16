package org.example;

import org.example.model.Mission;
import org.example.repository.MissionRepository;
import org.example.service.MissionImportException;
import org.example.service.MissionImportService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MissionImportServiceTest {

    private final MissionRepository missionRepository = mock(MissionRepository.class);
    private final MissionImportService importService = new MissionImportService(missionRepository);

    @Test
    void importsTxtMissionAndSavesIt() {
        MockMultipartFile file = txtFile("M-IMPORT");
        when(missionRepository.findByMissionId("M-IMPORT")).thenReturn(Optional.empty());
        when(missionRepository.save(any(Mission.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Mission result = importService.importMission(file);

        assertThat(result.getMissionId()).isEqualTo("M-IMPORT");
        assertThat(result.getCurse().getName()).isEqualTo("Jogo");
        ArgumentCaptor<Mission> missionCaptor = ArgumentCaptor.forClass(Mission.class);
        verify(missionRepository).save(missionCaptor.capture());
        assertThat(missionCaptor.getValue().getMissionId()).isEqualTo("M-IMPORT");
        assertThat(missionCaptor.getValue().getId()).isNull();
    }

    @Test
    void reusesExistingDatabaseIdWhenMissionIdAlreadyExists() {
        MockMultipartFile file = txtFile("M-EXISTING");
        Mission existing = new Mission();
        existing.setId(42L);
        existing.setMissionId("M-EXISTING");
        when(missionRepository.findByMissionId("M-EXISTING")).thenReturn(Optional.of(existing));
        when(missionRepository.save(any(Mission.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Mission result = importService.importMission(file);

        assertThat(result.getId()).isEqualTo(42L);
        assertThat(result.getMissionId()).isEqualTo("M-EXISTING");
        ArgumentCaptor<Mission> missionCaptor = ArgumentCaptor.forClass(Mission.class);
        verify(missionRepository).save(missionCaptor.capture());
        assertThat(missionCaptor.getValue().getId()).isEqualTo(42L);
    }

    @Test
    void rejectsEmptyUpload() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "empty.txt",
                "text/plain",
                new byte[0]
        );

        assertThatThrownBy(() -> importService.importMission(file))
                .isInstanceOf(MissionImportException.class);
        verify(missionRepository, never()).save(any(Mission.class));
    }

    private MockMultipartFile txtFile(String missionId) {
        return new MockMultipartFile(
                "file",
                "mission.txt",
                "text/plain",
                TestMissionFactory.txtMission(missionId).getBytes(StandardCharsets.UTF_8)
        );
    }
}
