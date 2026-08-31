package kr.ac.knue.commonfoundation.schoolinfo;

import com.fasterxml.jackson.databind.JsonNode;
import kr.ac.knue.commonfoundation.api.ApiException;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Component
@EnableConfigurationProperties(NeisSchoolInfoProperties.class)
public class NeisSchoolInfoAdapter implements SchoolInfoPort {

    private static final String SUCCESS_CODE = "INFO-000";
    private static final String EMPTY_CODE = "INFO-200";

    private final RestClient restClient;
    private final NeisSchoolInfoProperties properties;

    public NeisSchoolInfoAdapter(RestClient.Builder restClientBuilder, NeisSchoolInfoProperties properties) {
        this.properties = properties;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.timeoutMillis());
        requestFactory.setReadTimeout(properties.timeoutMillis());
        this.restClient = restClientBuilder
            .requestFactory(requestFactory)
            .build();
    }

    @Override
    public SchoolInfoListResponse fetch(SchoolInfoSearchCondition condition) {
        try {
            JsonNode root = restClient.get()
                .uri(buildNeisUri(condition))
                .retrieve()
                .body(JsonNode.class);
            return parse(root);
        } catch (ApiException exception) {
            throw exception;
        } catch (ResourceAccessException exception) {
            throw neisException("NEIS 연동 실패: 응답 시간이 초과되었거나 연결할 수 없습니다.");
        } catch (RestClientException exception) {
            throw neisException("NEIS 연동 실패: 일시적으로 조회할 수 없습니다.");
        }
    }

    URI buildNeisUri(SchoolInfoSearchCondition condition) {
        UriComponentsBuilder builder = UriComponentsBuilder
            .fromHttpUrl(properties.endpoint())
            .queryParam("Type", "json")
            .queryParam("pIndex", condition.page())
            .queryParam("pSize", condition.size());
        if (!properties.apiKey().isBlank()) {
            builder.queryParam("KEY", properties.apiKey());
        }
        if (condition.schoolName() != null) {
            builder.queryParam("SCHUL_NM", condition.schoolName());
        }
        if (condition.educationOfficeCode() != null) {
            builder.queryParam("ATPT_OFCDC_SC_CODE", condition.educationOfficeCode());
        }
        return builder.encode().build().toUri();
    }

    private SchoolInfoListResponse parse(JsonNode root) {
        if (root == null || root.isNull()) {
            throw neisException("NEIS 연동 실패: 응답을 확인할 수 없습니다.");
        }
        JsonNode rootResult = root.path("RESULT");
        if (!rootResult.isMissingNode()) {
            String code = rootResult.path("CODE").asText();
            if (EMPTY_CODE.equals(code)) {
                return new SchoolInfoListResponse(List.of(), 0, "SCR-SCHOOL-INFO", "R09");
            }
            throw neisException("NEIS 연동 실패: " + sanitizedMessage(rootResult.path("MESSAGE").asText()));
        }
        JsonNode schoolInfo = root.path("schoolInfo");
        if (!schoolInfo.isArray()) {
            throw neisException("NEIS 연동 실패: 응답 형식이 올바르지 않습니다.");
        }
        String resultCode = schoolInfo.path(0).path("head").path(1).path("RESULT").path("CODE").asText();
        if (!SUCCESS_CODE.equals(resultCode)) {
            String message = schoolInfo.path(0).path("head").path(1).path("RESULT").path("MESSAGE").asText();
            throw neisException("NEIS 연동 실패: " + sanitizedMessage(message));
        }
        JsonNode rowsNode = schoolInfo.path(1).path("row");
        if (!rowsNode.isArray()) {
            return new SchoolInfoListResponse(List.of(), 0, "SCR-SCHOOL-INFO", "R09");
        }
        List<SchoolInfoRow> rows = new ArrayList<>();
        rowsNode.forEach(row -> rows.add(new SchoolInfoRow(
            text(row, "ATPT_OFCDC_SC_NM"),
            text(row, "SCHUL_NM"),
            text(row, "SCHUL_KND_SC_NM"),
            text(row, "LCTN_SC_NM"),
            text(row, "FOND_SC_NM"),
            text(row, "ORG_RDNMA"),
            text(row, "ORG_TELNO")
        )));
        return new SchoolInfoListResponse(rows, rows.size(), "SCR-SCHOOL-INFO", "R09");
    }

    private static String text(JsonNode node, String fieldName) {
        String value = node.path(fieldName).asText("");
        return value == null ? "" : value;
    }

    private static ApiException neisException(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "NEIS_ERROR", sanitizedMessage(message));
    }

    private static String sanitizedMessage(String message) {
        if (message == null || message.isBlank()) {
            return "NEIS 연동 실패: 일시적으로 조회할 수 없습니다.";
        }
        return message
            .replaceAll("(?i)NEIS_OPEN_API_KEY", "인증키")
            .replaceAll("(?i)KEY=[^&\\s]+", "KEY=***")
            .replaceAll("(?i)at [a-z0-9_.$]+\\([^)]*\\)", "")
            .trim();
    }
}
