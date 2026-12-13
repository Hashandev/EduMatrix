package com.edumatrix.backend.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// The answer we send back, and the PDF pages it came from
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AskResponse {

    private String answer;
    private List<String> sources;  // e.g. ["Page 3", "Page 4"]
}
