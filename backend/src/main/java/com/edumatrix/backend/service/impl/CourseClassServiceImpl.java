package com.edumatrix.backend.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.CourseClassDTO;
import com.edumatrix.backend.model.CourseClass;
import com.edumatrix.backend.repository.CourseClassRepository;
import com.edumatrix.backend.service.CourseClassService;

// Logic for classes (add, list, edit, delete)
@Service
public class CourseClassServiceImpl implements CourseClassService {

    private final CourseClassRepository courseClassRepository;

    public CourseClassServiceImpl(CourseClassRepository courseClassRepository) {
        this.courseClassRepository = courseClassRepository;
    }

    // Save a new class
    @Override
    public CourseClassDTO createClass(CourseClassDTO dto) {
        CourseClass courseClass = new CourseClass();
        copyFields(dto, courseClass);
        courseClass.setCreatedAt(Instant.now());

        CourseClass saved = courseClassRepository.save(courseClass);
        return convertToDTO(saved);
    }

    // Get every class
    @Override
    public List<CourseClassDTO> getAllClasses() {
        return courseClassRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get one class by its id
    @Override
    public CourseClassDTO getClassById(String id) {
        return convertToDTO(findClassOrThrow(id));
    }

    // Change an existing class
    @Override
    public CourseClassDTO updateClass(String id, CourseClassDTO dto) {
        CourseClass existing = findClassOrThrow(id);
        copyFields(dto, existing);

        CourseClass updated = courseClassRepository.save(existing);
        return convertToDTO(updated);
    }

    // Delete a class
    @Override
    public void deleteClass(String id) {
        findClassOrThrow(id);
        courseClassRepository.deleteById(id);
    }

    // ---------- Helper methods ----------

    // Find a class or answer 404
    private CourseClass findClassOrThrow(String id) {
        return courseClassRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Class not found with id: " + id));
    }

    // Copy the editable fields from the DTO into the model
    private void copyFields(CourseClassDTO dto, CourseClass courseClass) {
        courseClass.setTitle(dto.getTitle());
        courseClass.setSubject(dto.getSubject());
        courseClass.setTeacher(dto.getTeacher());
        courseClass.setDescription(dto.getDescription());
        courseClass.setMonthlyFee(dto.getMonthlyFee());
    }

    // Model -> DTO
    private CourseClassDTO convertToDTO(CourseClass courseClass) {
        return new CourseClassDTO(
                courseClass.getId(),
                courseClass.getTitle(),
                courseClass.getSubject(),
                courseClass.getTeacher(),
                courseClass.getDescription(),
                courseClass.getMonthlyFee()
        );
    }
}
