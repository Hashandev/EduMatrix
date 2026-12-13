package com.edumatrix.backend.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.CourseClassDTO;
import com.edumatrix.backend.model.ClassContent;
import com.edumatrix.backend.model.ClassStatus;
import com.edumatrix.backend.model.CourseClass;
import com.edumatrix.backend.repository.ClassContentRepository;
import com.edumatrix.backend.repository.CourseClassRepository;
import com.edumatrix.backend.repository.StoredFileRepository;
import com.edumatrix.backend.repository.TopicRepository;
import com.edumatrix.backend.service.CourseClassService;

// Logic for classes (add, list, edit, delete)
@Service
public class CourseClassServiceImpl implements CourseClassService {

    private final CourseClassRepository courseClassRepository;
    private final TopicRepository topicRepository;
    private final ClassContentRepository classContentRepository;
    private final StoredFileRepository storedFileRepository;

    public CourseClassServiceImpl(CourseClassRepository courseClassRepository,
                                  TopicRepository topicRepository,
                                  ClassContentRepository classContentRepository,
                                  StoredFileRepository storedFileRepository) {
        this.courseClassRepository = courseClassRepository;
        this.topicRepository = topicRepository;
        this.classContentRepository = classContentRepository;
        this.storedFileRepository = storedFileRepository;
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

    // Classes for students: everything except drafts
    @Override
    public List<CourseClassDTO> getAllClasses() {
        return courseClassRepository.findByStatusNot(ClassStatus.DRAFT)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Classes for the admin: every class
    @Override
    public List<CourseClassDTO> getAllClassesForAdmin() {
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

    // Delete a class with its topics, lessons/tutes/zooms and files
    @Override
    public void deleteClass(String id) {
        CourseClass courseClass = findClassOrThrow(id);

        // Delete the tute PDFs, then the content items
        List<ClassContent> contents = classContentRepository.findByClassId(id);
        for (ClassContent content : contents) {
            if (content.getFileId() != null) {
                storedFileRepository.deleteById(content.getFileId());
            }
        }
        classContentRepository.deleteAll(contents);

        topicRepository.deleteByClassId(id);

        if (courseClass.getImageId() != null) {
            storedFileRepository.deleteById(courseClass.getImageId());
        }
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
        courseClass.setImageId(dto.getImageId());
        // No status sent -> PUBLISHED, so a new class shows on Buy Class at once
        if (dto.getStatus() == null) {
            courseClass.setStatus(ClassStatus.PUBLISHED);
        } else {
            courseClass.setStatus(dto.getStatus());
        }
    }

    // Model -> DTO
    private CourseClassDTO convertToDTO(CourseClass courseClass) {
        // Old classes saved before we added "status" have null -> treat as PUBLISHED
        ClassStatus status = courseClass.getStatus();
        if (status == null) {
            status = ClassStatus.PUBLISHED;
        }
        return new CourseClassDTO(
                courseClass.getId(),
                courseClass.getTitle(),
                courseClass.getSubject(),
                courseClass.getTeacher(),
                courseClass.getDescription(),
                courseClass.getMonthlyFee(),
                courseClass.getImageId(),
                status
        );
    }
}
