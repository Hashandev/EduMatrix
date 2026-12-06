package com.edumatrix.backend.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.ResultDTO;
import com.edumatrix.backend.model.Result;
import com.edumatrix.backend.repository.CourseClassRepository;
import com.edumatrix.backend.repository.ResultRepository;
import com.edumatrix.backend.repository.UserRepository;
import com.edumatrix.backend.service.ResultService;

// Logic for "My Performance" (exam marks)
@Service
public class ResultServiceImpl implements ResultService {

    private final ResultRepository resultRepository;
    private final UserRepository userRepository;
    private final CourseClassRepository courseClassRepository;

    public ResultServiceImpl(ResultRepository resultRepository,
                             UserRepository userRepository,
                             CourseClassRepository courseClassRepository) {
        this.resultRepository = resultRepository;
        this.userRepository = userRepository;
        this.courseClassRepository = courseClassRepository;
    }

    // Admin adds a mark for a student
    @Override
    public ResultDTO addResult(ResultDTO dto) {
        // The student and the class must exist
        if (!userRepository.existsById(dto.getUserId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found with id: " + dto.getUserId());
        }
        if (!courseClassRepository.existsById(dto.getClassId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found with id: " + dto.getClassId());
        }

        Result result = new Result();
        result.setUserId(dto.getUserId());
        result.setClassId(dto.getClassId());
        result.setExamName(dto.getExamName());
        result.setMarks(dto.getMarks());
        // If no date is given, use today
        result.setExamDate(dto.getExamDate() != null ? dto.getExamDate() : LocalDate.now());

        Result saved = resultRepository.save(result);
        return convertToDTO(saved);
    }

    // Marks of one student
    @Override
    public List<ResultDTO> getMyResults(String userId) {
        return resultRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Marks of every student
    @Override
    public List<ResultDTO> getAllResults() {
        return resultRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Delete a mark (for example, if it was typed wrong)
    @Override
    public void deleteResult(String id) {
        if (!resultRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Result not found with id: " + id);
        }
        resultRepository.deleteById(id);
    }

    // ---------- Helper methods ----------

    // Model -> DTO, and add the class title
    private ResultDTO convertToDTO(Result result) {
        String classTitle = courseClassRepository.findById(result.getClassId())
                .map(courseClass -> courseClass.getTitle())
                .orElse("Deleted class");

        return new ResultDTO(
                result.getId(),
                result.getUserId(),
                result.getClassId(),
                classTitle,
                result.getExamName(),
                result.getMarks(),
                result.getExamDate()
        );
    }
}
