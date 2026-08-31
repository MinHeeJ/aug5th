package kr.ac.knue.commonfoundation.schoolinfo;

import java.net.URI;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class NeisSchoolInfoAdapterTest {

    @Test
    void buildNeisUriEncodesKoreanSchoolNameAndMapsDefaultParametersWithoutKey() {
        NeisSchoolInfoProperties properties = new NeisSchoolInfoProperties(
            "https://open.neis.go.kr/hub/schoolInfo",
            "",
            3000
        );
        NeisSchoolInfoAdapter adapter = new NeisSchoolInfoAdapter(RestClient.builder(), properties);

        URI uri = adapter.buildNeisUri(SchoolInfoSearchCondition.of("가락", "B10", null, null));

        Assertions.assertThat(uri.toString())
            .startsWith("https://open.neis.go.kr/hub/schoolInfo?")
            .contains("Type=json")
            .contains("pIndex=1")
            .contains("pSize=100")
            .contains("SCHUL_NM=%EA%B0%80%EB%9D%BD")
            .contains("ATPT_OFCDC_SC_CODE=B10")
            .doesNotContain("KEY=")
            .doesNotContain("가락");
    }

    @Test
    void buildNeisUriIncludesKeyOnlyWhenConfiguredAndKeepsTimeoutPropertyBounded() {
        NeisSchoolInfoProperties properties = new NeisSchoolInfoProperties(
            "https://open.neis.go.kr/hub/schoolInfo",
            "configuredKey",
            3000
        );
        NeisSchoolInfoAdapter adapter = new NeisSchoolInfoAdapter(RestClient.builder(), properties);

        URI uri = adapter.buildNeisUri(SchoolInfoSearchCondition.of(null, null, 2, 50));

        Assertions.assertThat(uri.toString())
            .contains("KEY=configuredKey")
            .contains("pIndex=2")
            .contains("pSize=50");
        Assertions.assertThat(properties.timeoutMillis()).isBetween(1000, 10000);
    }
}
