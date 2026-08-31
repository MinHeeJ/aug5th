package kr.ac.knue.commonfoundation.schoolinfo;

import java.util.List;

public record SchoolInfoListResponse(
    List<SchoolInfoRow> items,
    int renderedCount,
    String screenId,
    String requiredRole
) {
    public SchoolInfoListResponse {
        items = List.copyOf(items);
        renderedCount = items.size();
        screenId = "SCR-SCHOOL-INFO";
        requiredRole = "R09";
    }
}
