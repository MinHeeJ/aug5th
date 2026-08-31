package kr.ac.knue.commonfoundation.schoolinfo;

import kr.ac.knue.commonfoundation.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class SchoolInfoController {

    private final SchoolInfoService schoolInfoService;

    public SchoolInfoController(SchoolInfoService schoolInfoService) {
        this.schoolInfoService = schoolInfoService;
    }

    @GetMapping("/api/admin/school-info")
    public ApiResponse<SchoolInfoListResponse> listSchoolInfo(
        @RequestParam(required = false) String schoolName,
        @RequestParam(required = false) String educationOfficeCode,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer size
    ) {
        SchoolInfoSearchCondition condition = SchoolInfoSearchCondition.of(schoolName, educationOfficeCode, page, size);
        return ApiResponse.ok(schoolInfoService.listSchoolInfo(condition));
    }
}
