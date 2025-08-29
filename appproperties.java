package com.arjun.bfh.config;


import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "bfh")
public class AppProperties {
@NotBlank
private String name;
@NotBlank
private String regNo;
@NotBlank
private String email;


/** Optional: force submit to this URL instead of the one in the generate response. */
private String submissionOverrideUrl;


private Solutions solutions = new Solutions();


public static class Solutions {
/** Classpath locations of your final SQLs */
private String oddPath = "solutions/odd.sql";
private String evenPath = "solutions/even.sql";


public String getOddPath() { return oddPath; }
public void setOddPath(String oddPath) { this.oddPath = oddPath; }
public String getEvenPath() { return evenPath; }
public void setEvenPath(String evenPath) { this.evenPath = evenPath; }
}


public String getName() { return name; }
public void setName(String name) { this.name = name; }
public String getRegNo() { return regNo; }
public void setRegNo(String regNo) { this.regNo = regNo; }
public String getEmail() { return email; }
public void setEmail(String email) { this.email = email; }
public Solutions getSolutions() { return solutions; }
public void setSolutions(Solutions solutions) { this.solutions = solutions; }
public String getSubmissionOverrideUrl() { return submissionOverrideUrl; }
public void setSubmissionOverrideUrl(String submissionOverrideUrl) { this.submissionOverrideUrl = submissionOverrideUrl; }
}