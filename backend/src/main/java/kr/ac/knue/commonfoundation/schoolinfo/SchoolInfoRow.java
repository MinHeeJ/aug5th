package kr.ac.knue.commonfoundation.schoolinfo;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SchoolInfoRow(
    @JsonProperty("education_office_name") String educationOfficeName,
    @JsonProperty("school_name") String schoolName,
    @JsonProperty("school_kind") String schoolKind,
    @JsonProperty("location_name") String locationName,
    @JsonProperty("foundation_type") String foundationType,
    @JsonProperty("road_address") String roadAddress,
    @JsonProperty("telephone_number") String telephoneNumber
) {
}
