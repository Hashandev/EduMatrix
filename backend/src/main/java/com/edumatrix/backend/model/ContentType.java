package com.edumatrix.backend.model;

// The kinds of things a topic can have
// LESSON = a video link (YouTube)
// TUTE   = a PDF file the admin uploaded
// ZOOM   = a live class with a Zoom link and a date/time
public enum ContentType {
    LESSON,
    TUTE,
    ZOOM
}
