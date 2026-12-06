package com.edumatrix.backend.service;

import java.util.List;

import com.edumatrix.backend.dto.ResultDTO;

// What the result service can do
public interface ResultService {

    ResultDTO addResult(ResultDTO dto);

    List<ResultDTO> getMyResults(String userId);

    List<ResultDTO> getAllResults();

    void deleteResult(String id);
}
