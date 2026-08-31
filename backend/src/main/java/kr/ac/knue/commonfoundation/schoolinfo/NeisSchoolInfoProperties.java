package kr.ac.knue.commonfoundation.schoolinfo;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "neis.school-info")
public record NeisSchoolInfoProperties(
    String endpoint,
    String apiKey,
    int timeoutMillis
) {
    public NeisSchoolInfoProperties {
        if (endpoint == null || endpoint.isBlank()) {
            endpoint = "https://open.neis.go.kr/hub/schoolInfo";
        }
        if (apiKey == null) {
            apiKey = "";
        }
        if (timeoutMillis <= 0) {
            timeoutMillis = 3000;
        }
    }
}
