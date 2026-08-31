package kr.ac.knue.commonfoundation.schoolinfo;

public record SchoolInfoSearchCondition(
    String schoolName,
    String educationOfficeCode,
    int page,
    int size
) {
    public static SchoolInfoSearchCondition of(String schoolName, String educationOfficeCode, Integer page, Integer size) {
        int normalizedPage = page == null || page < 1 ? 1 : page;
        int normalizedSize = size == null || size < 1 ? 100 : Math.min(size, 100);
        return new SchoolInfoSearchCondition(blankToNull(schoolName), blankToNull(educationOfficeCode), normalizedPage, normalizedSize);
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
