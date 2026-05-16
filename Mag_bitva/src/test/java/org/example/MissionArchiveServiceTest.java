package org.example;

import org.example.model.Mission;
import org.example.repository.MissionRepository;
import org.example.service.MissionArchiveService;
import org.example.service.MissionNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MissionArchiveServiceTest {

    private final MissionRepository missionRepository = mock(MissionRepository.class);
    private final MissionArchiveService archiveService = new MissionArchiveService(missionRepository);

    @Test
    void findAllRequestsMissionsSortedByDateAndMissionId() {
        Mission mission = TestMissionFactory.mission();
        when(missionRepository.findAll(any(Sort.class))).thenReturn(List.of(mission));

        List<Mission> result = archiveService.findAll();

        assertThat(result).containsExactly(mission);
        ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
        verify(missionRepository).findAll(sortCaptor.capture());
        assertThat(sortCaptor.getValue().getOrderFor("date").isDescending()).isTrue();
        assertThat(sortCaptor.getValue().getOrderFor("missionId").isAscending()).isTrue();
    }

    @Test
    void findByIdReturnsMissionFromRepository() {
        Mission mission = TestMissionFactory.mission();
        when(missionRepository.findById(1L)).thenReturn(Optional.of(mission));

        Mission result = archiveService.findById(1L);

        assertThat(result).isSameAs(mission);
    }

    @Test
    void findByIdThrowsWhenMissionIsMissing() {
        when(missionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> archiveService.findById(99L))
                .isInstanceOf(MissionNotFoundException.class);
    }

    @Test
    void deleteByIdDeletesExistingMission() {
        Mission mission = TestMissionFactory.mission();
        when(missionRepository.findById(1L)).thenReturn(Optional.of(mission));

        archiveService.deleteById(1L);

        verify(missionRepository).delete(mission);
    }
}
