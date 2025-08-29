package com.arjun.bfh.startup;


import com.arjun.bfh.config.AppProperties;
import com.arjun.bfh.http.ApiClient;
import com.arjun.bfh.model.GenerateWebhookRequest;
import com.arjun.bfh.model.GenerateWebhookResponse;
import com.arjun.bfh.model.SubmissionResponse;
import com.arjun.bfh.service.SolutionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;


@Component
public class BootFlowRunner implements ApplicationRunner {
private static final Logger log = LoggerFactory.getLogger(BootFlowRunner.class);


private final AppProperties props;
private final ApiClient api;
private final SolutionService solutionService;


public BootFlowRunner(AppProperties props, ApiClient api, SolutionService solutionService) {
this.props = props;
this.api = api;
this.solutionService = solutionService;
}


@Override
public void run(ApplicationArguments args) {
// 1) Generate webhook + token
GenerateWebhookResponse gen = api.generateWebhook(new GenerateWebhookRequest(
props.getName(), props.getRegNo(), props.getEmail()
));


if (gen == null) throw new IllegalStateException("generateWebhook returned null");
log.info("Received webhook URL: {}", gen.webhook());


// 2) Decide which SQL (odd/even) and load it
String finalSql = solutionService.loadFinalSql();


// Optional override of submission URL via config
String targetUrl = props.getSubmissionOverrideUrl() != null && !props.getSubmissionOverrideUrl().isBlank()
? props.getSubmissionOverrideUrl()
: (gen.webhook() != null && !gen.webhook().isBlank() ? gen.webhook() : null);


// 3) Submit final query with Authorization header set to accessToken (no Bearer)
SubmissionResponse resp = api.submitSolution(targetUrl, gen.accessToken(), finalSql);
log.info("Submission response: status={}, message={}", resp != null ? resp.status() : "?", resp != null ? resp.message() : "?");


// Optionally exit the app after submission (uncomment if needed)
// System.exit(0);
}
}