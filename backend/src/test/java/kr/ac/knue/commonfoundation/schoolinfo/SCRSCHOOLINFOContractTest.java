package kr.ac.knue.commonfoundation.schoolinfo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import jakarta.servlet.http.Cookie;
import kr.ac.knue.commonfoundation.api.ApiException;
import kr.ac.knue.commonfoundation.api.GlobalApiExceptionHandler;
import kr.ac.knue.commonfoundation.auth.AuthInterceptor;
import kr.ac.knue.commonfoundation.auth.AuthService;
import kr.ac.knue.commonfoundation.auth.AuthenticatedUser;
import kr.ac.knue.commonfoundation.auth.CurrentUserContext;
import kr.ac.knue.commonfoundation.auth.SessionPrincipal;
import kr.ac.knue.commonfoundation.config.WebMvcConfig;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = SchoolInfoController.class)
@Import({SchoolInfoService.class, GlobalApiExceptionHandler.class, CurrentUserContext.class, AuthInterceptor.class, WebMvcConfig.class})
class SCRSCHOOLINFOContractTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private SchoolInfoPort schoolInfoPort;

    @Test
    void openApiFixtureContainsAuthoritativeListSchoolInfoContract() throws Exception {
        ClassPathResource resource = new ClassPathResource("contracts/openapi.yaml");
        String contract = new String(resource.getInputStream().readAllBytes());

        Assertions.assertThat(contract)
            .contains("/api/admin/school-info")
            .contains("operationId: listSchoolInfo")
            .contains("schoolName")
            .contains("educationOfficeCode")
            .contains("x-roles:")
            .contains("- R09")
            .contains("REQ-233")
            .contains("REQ-267")
            .doesNotContain("school_info_external_response table")
            .doesNotContain("favoriteSchoolInfo")
            .doesNotContain("exportSchoolInfo")
            .doesNotContain("api-key-management");
    }

    @Test
    void listSchoolInfoReturnsInfo000RowsThroughCommonApiResponseForR09() throws Exception {
        when(authService.authenticate("ADMIN-SESSION"))
            .thenReturn(new SessionPrincipal("ADMIN-SESSION", new AuthenticatedUser("admin", List.of("R09"), "ALL")));
        when(schoolInfoPort.fetch(any(SchoolInfoSearchCondition.class)))
            .thenReturn(new SchoolInfoListResponse(List.of(new SchoolInfoRow(
                "서울특별시교육청",
                "가락고등학교",
                "고등학교",
                "서울특별시",
                "공립",
                "서울특별시 송파구 송이로 42",
                "02-0000-0000"
            )), 1, "SCR-SCHOOL-INFO", "R09"));

        mockMvc.perform(get("/api/admin/school-info")
                .param("schoolName", "가락")
                .param("educationOfficeCode", "B10")
                .param("page", "1")
                .param("size", "100")
                .cookie(new Cookie("KNUE_SESSION_ID", "ADMIN-SESSION")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.screenId").value("SCR-SCHOOL-INFO"))
            .andExpect(jsonPath("$.data.requiredRole").value("R09"))
            .andExpect(jsonPath("$.data.renderedCount").value(1))
            .andExpect(jsonPath("$.data.items[0].education_office_name").value("서울특별시교육청"))
            .andExpect(jsonPath("$.data.items[0].school_name").value("가락고등학교"))
            .andExpect(jsonPath("$.data.items[0].school_kind").value("고등학교"))
            .andExpect(jsonPath("$.data.items[0].location_name").value("서울특별시"))
            .andExpect(jsonPath("$.data.items[0].foundation_type").value("공립"))
            .andExpect(jsonPath("$.data.items[0].road_address").value("서울특별시 송파구 송이로 42"))
            .andExpect(jsonPath("$.data.items[0].telephone_number").value("02-0000-0000"));
    }

    @Test
    void listSchoolInfoAllowsEmptyQueryAndEmptyKeySampleRows() throws Exception {
        when(authService.authenticate("ADMIN-SESSION"))
            .thenReturn(new SessionPrincipal("ADMIN-SESSION", new AuthenticatedUser("admin", List.of("R09"), "ALL")));
        when(schoolInfoPort.fetch(any(SchoolInfoSearchCondition.class)))
            .thenReturn(new SchoolInfoListResponse(List.of(
                new SchoolInfoRow("서울특별시교육청", "표본초등학교", "초등학교", "서울특별시", "공립", "서울특별시 중구", "02-1111-1111"),
                new SchoolInfoRow("서울특별시교육청", "표본중학교", "중학교", "서울특별시", "공립", "서울특별시 중구", "02-2222-2222"),
                new SchoolInfoRow("서울특별시교육청", "표본고등학교", "고등학교", "서울특별시", "공립", "서울특별시 중구", "02-3333-3333")
            ), 3, "SCR-SCHOOL-INFO", "R09"));

        mockMvc.perform(get("/api/admin/school-info")
                .cookie(new Cookie("KNUE_SESSION_ID", "ADMIN-SESSION")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.renderedCount").value(3));
    }

    @Test
    void listSchoolInfoTreatsInfo200AsSuccessfulEmptyResult() throws Exception {
        when(authService.authenticate("ADMIN-SESSION"))
            .thenReturn(new SessionPrincipal("ADMIN-SESSION", new AuthenticatedUser("admin", List.of("R09"), "ALL")));
        when(schoolInfoPort.fetch(any(SchoolInfoSearchCondition.class)))
            .thenReturn(new SchoolInfoListResponse(List.of(), 0, "SCR-SCHOOL-INFO", "R09"));

        mockMvc.perform(get("/api/admin/school-info")
                .param("schoolName", "NO_MATCH")
                .cookie(new Cookie("KNUE_SESSION_ID", "ADMIN-SESSION")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.items.length()").value(0))
            .andExpect(jsonPath("$.data.renderedCount").value(0))
            .andExpect(jsonPath("$.error").doesNotExist());
    }

    @Test
    void listSchoolInfoMapsExternalErrorToSanitizedCommonError() throws Exception {
        when(authService.authenticate("ADMIN-SESSION"))
            .thenReturn(new SessionPrincipal("ADMIN-SESSION", new AuthenticatedUser("admin", List.of("R09"), "ALL")));
        when(schoolInfoPort.fetch(any(SchoolInfoSearchCondition.class)))
            .thenThrow(new ApiException(HttpStatus.BAD_REQUEST, "NEIS_ERROR", "NEIS 연동 실패: 일시적으로 조회할 수 없습니다."));

        mockMvc.perform(get("/api/admin/school-info")
                .param("schoolName", "ERROR_CASE")
                .cookie(new Cookie("KNUE_SESSION_ID", "ADMIN-SESSION")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.code").value("NEIS_ERROR"))
            .andExpect(jsonPath("$.error.message").value("NEIS 연동 실패: 일시적으로 조회할 수 없습니다."))
            .andExpect(jsonPath("$.error.message").value(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("NEIS_OPEN_API_KEY"))))
            .andExpect(jsonPath("$.error.message").value(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("java."))));
    }

    @Test
    void listSchoolInfoWithoutSessionReturnsUnauthorizedEnvelope() throws Exception {
        when(authService.authenticate(null))
            .thenThrow(new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "인증이 필요합니다."));

        mockMvc.perform(get("/api/admin/school-info"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void listSchoolInfoForNonR09ReturnsForbiddenEnvelope() throws Exception {
        when(authService.authenticate("R01-SESSION"))
            .thenReturn(new SessionPrincipal("R01-SESSION", new AuthenticatedUser("teacher01", List.of("R01"), "SELF")));

        mockMvc.perform(get("/api/admin/school-info")
                .cookie(new Cookie("KNUE_SESSION_ID", "R01-SESSION")))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));
    }
}
