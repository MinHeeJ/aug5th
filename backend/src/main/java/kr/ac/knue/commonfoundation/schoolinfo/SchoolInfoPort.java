package kr.ac.knue.commonfoundation.schoolinfo;

public interface SchoolInfoPort {
    SchoolInfoListResponse fetch(SchoolInfoSearchCondition condition);
}
