package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.StudyPackDTO;

// What the study pack service can do
public interface StudyPackService {

    StudyPackDTO createStudyPack(StudyPackDTO dto);

    List<StudyPackDTO> getAllStudyPacks();

    StudyPackDTO getStudyPackById(String id);

    StudyPackDTO updateStudyPack(String id, StudyPackDTO dto);

    void deleteStudyPack(String id);
}
