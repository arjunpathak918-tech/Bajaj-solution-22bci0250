package com.arjun.bfh.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties(ignoreUnknown = true)
public record SubmissionResponse(String status, String message) {}