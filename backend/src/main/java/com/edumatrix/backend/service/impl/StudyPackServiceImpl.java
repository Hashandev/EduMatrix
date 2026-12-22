package com.edumatrix.backend.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.StudyPackDTO;
import com.edumatrix.backend.model.StudyPack;
import com.edumatrix.backend.repository.CourseClassRepository;
import com.edumatrix.backend.repository.StudyPackRepository;
import com.edumatrix.backend.service.StudyPackService;

// Logic for study packs (add, list, edit, delete)
@Service
public class StudyPackServiceImpl implements StudyPackService {

    private final StudyPackRepository studyPackRepository;
    private final CourseClassRepository courseClassRepository;

    public StudyPackServiceImpl(StudyPackRepository studyPackRepository,
                                CourseClassRepository courseClassRepository) {
        this.studyPackRepository = studyPackRepository;
        this.courseClassRepository = courseClassRepository;
    }

    // Save a new study pack
    @Override
    public StudyPackDTO createStudyPack(StudyPackDTO dto) {
        checkClassExists(dto.getClassId());

        StudyPack studyPack = new StudyPack();
        copyFields(dto, studyPack);
        studyPack.setCreatedAt(Instant.now());

        StudyPack saved = studyPackRepository.save(studyPack);
        return convertToDTO(saved);
    }

    // Get every study pack
    @Override
    public List<StudyPackDTO> getAllStudyPacks() {
        return studyPackRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get one study pack
    @Override
    public StudyPackDTO getStudyPackById(String id) {
        return convertToDTO(findStudyPackOrThrow(id));
    }

    // Change a study pack
    @Override
    public StudyPackDTO updateStudyPack(String id, StudyPackDTO dto) {
        StudyPack existing = findStudyPackOrThrow(id);
        checkClassExists(dto.getClassId());
        copyFields(dto, existing);

        StudyPack updated = studyPackRepository.save(existing);
        return convertToDTO(updated);
    }

    // Delete a study pack
    @Override
    public void deleteStudyPack(String id) {
        findStudyPackOrThrow(id);
        studyPackRepository.deleteById(id);
    }

    // ---------- Helper methods ----------

    private StudyPack findStudyPackOrThrow(String id) {
        return studyPackRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Study pack not found with id: " + id));
    }

    // A study pack must belong to a real class
    private void checkClassExists(String classId) {
        if (!courseClassRepository.existsById(classId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found with id: " + classId);
        }
    }

    private void copyFields(StudyPackDTO dto, StudyPack studyPack) {
        studyPack.setTitle(dto.getTitle());
        studyPack.setClassId(dto.getClassId());
        studyPack.setDescription(dto.getDescription());
        studyPack.setPrice(dto.getPrice());
        studyPack.setImageId(dto.getImageId());
    }

    private StudyPackDTO convertToDTO(StudyPack studyPack) {
        return new StudyPackDTO(
                studyPack.getId(),
                studyPack.getTitle(),
                studyPack.getClassId(),
                studyPack.getDescription(),
                studyPack.getPrice(),
                studyPack.getImageId()
        );
    }
}
