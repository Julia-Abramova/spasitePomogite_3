package org.example.service;

import org.example.model.Mission;
import org.example.repository.MissionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MissionArchiveService {

    private final MissionRepository missionRepository;

    public MissionArchiveService(MissionRepository missionRepository) {
        this.missionRepository = missionRepository;
    }

    @Transactional(readOnly = true)
    public List<Mission> findAll() {
        return missionRepository.findAll(Sort.by(
                Sort.Order.desc("date"),
                Sort.Order.asc("missionId")
        ));
    }

    @Transactional(readOnly = true)
    public Mission findById(Long id) {
        return missionRepository.findById(id)
                .orElseThrow(() -> new MissionNotFoundException(id));
    }

    @Transactional
    public void deleteById(Long id) {
        Mission mission = findById(id);
        missionRepository.delete(mission);
    }
}
