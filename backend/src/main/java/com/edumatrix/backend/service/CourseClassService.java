package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.CourseClassDTO;

// What the class service can do
public interface CourseClassService {

    CourseClassDTO createClass(CourseClassDTO dto);

    // Classes students can buy (PUBLISHED only)
    List<CourseClassDTO> getAllClasses();

    // Every class, drafts too (admin)
    List<CourseClassDTO> getAllClassesForAdmin();

    CourseClassDTO getClassById(String id);

    CourseClassDTO updateClass(String id, CourseClassDTO dto);

    void deleteClass(String id);
}
