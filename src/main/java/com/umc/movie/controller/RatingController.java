package com.umc.movie.controller;

import com.umc.movie.annotation.LoginMember;
import com.umc.movie.dto.ApiResponse;
import com.umc.movie.dto.CreateRatingRequest;
import com.umc.movie.dto.RatingPageResponse;
import com.umc.movie.dto.RatingResponse;
import com.umc.movie.dto.UpdateRatingRequest;
import com.umc.movie.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 평점 API가 /members 아래와 /ratings로 나뉘어서 클래스 레벨 @RequestMapping을 두지 않습니다.
// 우리 응답 DTO 이름(ApiResponse)과 Swagger 애노테이션 이름이 같아서, Swagger 쪽은 전체 경로로 씁니다.
@Tag(name = "Rating", description = "평점 목록(공개), 등록·수정·삭제(토큰 필요)")
@RestController
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    // 특정 회원의 평점 목록은 누구나 볼 수 있는 공개 API라 토큰을 받지 않습니다.
    @Operation(summary = "유저별 평점 목록 (공개)", description = "특정 회원이 남긴 평점을 최신순으로 페이지 단위로 조회합니다. 토큰이 필요 없습니다.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "존재하지 않는 회원",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.MEMBER_NOT_FOUND)))
    })
    @SecurityRequirements
    @GetMapping("/members/{memberId}/ratings")
    public ApiResponse<RatingPageResponse> getMemberRatings(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page는 0 이상이어야 합니다.") int page,
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "size는 1~50 사이여야 합니다.")
            @Max(value = 50, message = "size는 1~50 사이여야 합니다.") int size) {
        return ApiResponse.ok("평점 목록 조회에 성공했습니다.", ratingService.getRatingsByMember(memberId, page, size));
    }

    // URL에서 /members/{memberId}가 사라졌습니다. 받지 않는 값은 조작당할 수도 없습니다.
    @Operation(summary = "평점 등록", description = "토큰의 회원이 TMDB 영화에 평점을 남깁니다. 한 영화에는 한 번만 남길 수 있습니다.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "등록 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "별점 1~5 범위 밖 등 입력값 오류",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.INVALID_SCORE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "토큰 없음·위조·만료",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.TOKEN_MISSING))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이미 평점을 남긴 영화",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.RATING_DUPLICATED)))
    })
    @PostMapping("/ratings")
    public ResponseEntity<ApiResponse<RatingResponse>> create(
            @LoginMember Long memberId,
            @Valid @RequestBody CreateRatingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("평점을 등록했습니다.", ratingService.create(memberId, request)));
    }

    @Operation(summary = "평점 수정", description = "본인이 남긴 평점만 수정할 수 있습니다. comment를 보내지 않으면 기존 후기를 유지합니다.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "별점 1~5 범위 밖 등 입력값 오류",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.INVALID_SCORE))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "토큰 없음·위조·만료",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.TOKEN_MISSING))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "다른 회원의 평점",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.RATING_FORBIDDEN))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "존재하지 않는 평점",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.RATING_NOT_FOUND)))
    })
    @PatchMapping("/ratings/{ratingId}")
    public ApiResponse<RatingResponse> update(
            @LoginMember Long memberId,
            @PathVariable Long ratingId,
            @Valid @RequestBody UpdateRatingRequest request) {
        return ApiResponse.ok("평점을 수정했습니다.", ratingService.update(memberId, ratingId, request));
    }

    // 204는 본문을 보낼 수 없어 공통 응답 형식을 지킬 수 없으므로, 200 + result null로 응답합니다.
    @Operation(summary = "평점 삭제", description = "본인이 남긴 평점만 삭제할 수 있습니다. 성공하면 200과 result: null입니다.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "삭제 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "토큰 없음·위조·만료",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.TOKEN_MISSING))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "다른 회원의 평점",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.RATING_FORBIDDEN))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "존재하지 않는 평점",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.RATING_NOT_FOUND)))
    })
    @DeleteMapping("/ratings/{ratingId}")
    public ApiResponse<Void> delete(
            @LoginMember Long memberId,
            @PathVariable Long ratingId) {
        ratingService.delete(memberId, ratingId);
        return ApiResponse.ok("평점을 삭제했습니다.", null);
    }
}
