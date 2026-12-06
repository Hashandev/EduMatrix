package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.CourseClassDTO;

// What the class service can do
public interface CourseClassService {

    CourseClassDTO createClass(CourseClassDTO dto);

    List<CourseClassDTO> getAllClasses();

    CourseClassDTO getClassById(String id);

    CourseClassDTO updateClass(String id, CourseClassDTO dto);

    void deleteClass(String id);
}
