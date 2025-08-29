package com.arjun.bfh.service;


import com.arjun.bfh.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;


@Service
public class SolutionService {
private static final Logger log = LoggerFactory.getLogger(SolutionService.class);
private final AppProperties props;


public SolutionService(AppProperties props) { this.props = props; }


public boolean isOddQuestion() {
String reg = props.getRegNo().replaceAll("\\D", "");
if (reg.length() == 0) throw new IllegalArgumentException("regNo must contain digits");
String last2 = reg.substring(Math.max(0, reg.length() - 2));
int n = Integer.parseInt(last2);
boolean odd = (n % 2 == 1);
log.info("regNo={} lastTwo={} => oddQuestion={} ", props.getRegNo(), last2, odd);
return odd;
}


public String loadFinalSql() {
String path = isOddQuestion() ? props.getSolutions().getOddPath() : props.getSolutions().getEvenPath();
String sql = readClasspathFile(path).trim();
if (!StringUtils.hasText(sql) || sql.startsWith("-- TODO")) {
throw new IllegalStateException("Final SQL is empty. Please paste your answer into " + path);
}
log.info("Loaded SQL from {} ({} chars)", path, sql.length());
return sql;
}


private String readClasspathFile(String path) {
try (BufferedReader r = new BufferedReader(new InputStreamReader(new ClassPathResource(path).getInputStream(), StandardCharsets.UTF_8))) {
StringBuilder sb = new StringBuilder();
String line;
while ((line = r.readLine()) != null) sb.append(line).append('\n');
return sb.toString();
} catch (IOException e) {
throw new RuntimeException("Failed to read resource: " + path, e);
}
}
}