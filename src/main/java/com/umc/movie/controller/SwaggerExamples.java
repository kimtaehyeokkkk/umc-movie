package com.umc.movie.controller;

// Swagger 문서에 보여줄 실패 응답 예시입니다. 애노테이션 값은 상수여야 해서 한 곳에 모았습니다.
final class SwaggerExamples {

    private SwaggerExamples() {
    }

    // 공통
    static final String INVALID_MOVIE_ID = """
            {"isSuccess": false, "code": "COMMON400_1", "message": "영화 ID는 양수여야 합니다.", "result": null}""";

    static final String INVALID_PASSWORD = """
            {"isSuccess": false, "code": "COMMON400_1", "message": "비밀번호는 대문자/소문자/숫자/특수문자를 포함한 8자 이상이어야 합니다.", "result": null}""";

    static final String INVALID_SCORE = """
            {"isSuccess": false, "code": "COMMON400_1", "message": "별점은 5점 이하여야 합니다.", "result": null}""";

    static final String INVALID_NICKNAME = """
            {"isSuccess": false, "code": "COMMON400_1", "message": "닉네임은 2자 이상 12자 이하여야 합니다.", "result": null}""";

    // 인증
    static final String LOGIN_FAILED = """
            {"isSuccess": false, "code": "AUTH401_1", "message": "이메일 또는 비밀번호가 올바르지 않습니다.", "result": null}""";

    static final String TOKEN_MISSING = """
            {"isSuccess": false, "code": "AUTH401_2", "message": "로그인이 필요한 요청입니다.", "result": null}""";

    // 회원
    static final String MEMBER_NOT_FOUND = """
            {"isSuccess": false, "code": "MEMBER404_1", "message": "해당 회원을 찾을 수 없습니다.", "result": null}""";

    static final String NICKNAME_DUPLICATED = """
            {"isSuccess": false, "code": "MEMBER409_1", "message": "이미 사용 중인 닉네임입니다.", "result": null}""";

    static final String EMAIL_DUPLICATED = """
            {"isSuccess": false, "code": "MEMBER409_2", "message": "이미 사용 중인 이메일입니다.", "result": null}""";

    // 평점
    static final String RATING_FORBIDDEN = """
            {"isSuccess": false, "code": "RATING403_1", "message": "본인이 작성한 평점만 수정하거나 삭제할 수 있습니다.", "result": null}""";

    static final String RATING_NOT_FOUND = """
            {"isSuccess": false, "code": "RATING404_1", "message": "해당 평점을 찾을 수 없습니다.", "result": null}""";

    static final String RATING_DUPLICATED = """
            {"isSuccess": false, "code": "RATING409_1", "message": "이미 이 영화에 평점을 남기셨습니다.", "result": null}""";

    // 즐겨찾기
    static final String FAVORITE_DUPLICATED = """
            {"isSuccess": false, "code": "FAVORITE409_1", "message": "이미 이 영화를 즐겨찾기하셨습니다.", "result": null}""";

    static final String FAVORITE_NOT_FOUND = """
            {"isSuccess": false, "code": "FAVORITE404_1", "message": "즐겨찾기한 영화를 찾을 수 없습니다.", "result": null}""";
}
