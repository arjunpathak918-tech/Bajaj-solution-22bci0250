package com.arjun.bfh.http;


import com.arjun.bfh.model.GenerateWebhookRequest;
import com.arjun.bfh.model.GenerateWebhookResponse;
import com.arjun.bfh.model.SubmissionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;


import java.net.URI;
import java.time.Duration;


@Component
public class ApiClient {
private static final Logger log = LoggerFactory.getLogger(ApiClient.class);


private final WebClient webClient;


public ApiClient(WebClient webClient) {
this.webClient = webClient;
}


public GenerateWebhookResponse generateWebhook(GenerateWebhookRequest req) {
log.info("Generating webhook for {} / {}", req.name(), mask(req.regNo()));
return webClient.post()
.uri("/hiring/generateWebhook/JAVA")
.contentType(MediaType.APPLICATION_JSON)
.bodyValue(req)
.retrieve()
.bodyToMono(GenerateWebhookResponse.class)
.timeout(Duration.ofSeconds(20))
.retryWhen(Retry.backoff(2, Duration.ofMillis(300)))
.doOnError(e -> log.error("generateWebhook failed: {}", e.toString()))
.block();
}


public SubmissionResponse submitSolution(String submissionUrl, String accessToken, String finalQuery) {
String safeUrl = (StringUtils.hasText(submissionUrl) ? submissionUrl :
"https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA");


log.info("Submitting solution to {} with Authorization header (no Bearer) {}", safeUrl, mask(accessToken));


return webClient.post()
.uri(URI.create(safeUrl))
.header(HttpHeaders.AUTHORIZATION, accessToken) // IMPORTANT: no "Bearer " prefix per spec
.contentType(MediaType.APPLICATION_JSON)
.body(BodyInserters.fromValue(new FinalQuery(finalQuery)))
.retrieve()
.bodyToMono(SubmissionResponse.class)
.timeout(Duration.ofSeconds(20))
.retryWhen(Retry.backoff(2, Duration.ofMillis(300)))
.doOnError(e -> log.error("submitSolution failed: {}", e.toString()))
.block();
}


private static String mask(String s) {
if (!StringUtils.hasText(s)) return "";
int keep = Math.min(6, s.length());
return "***" + s.substring(s.length() - keep);
}


private record FinalQuery(String finalQuery) {}
}