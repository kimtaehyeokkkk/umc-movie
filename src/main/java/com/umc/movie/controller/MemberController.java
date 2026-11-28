package com.umc.movie.controller;

import com.umc.movie.annotation.LoginMember;
import com.umc.movie.dto.ApiResponse;
import com.umc.movie.dto.EmailCheckResponse;
import com.umc.movie.dto.MemberInfoResponse;
import com.umc.movie.dto.MemberResponse;
import com.umc.movie.dto.MemberUpdateRequest;
import com.umc.movie.dto.NicknameCheckResponse;
import com.umc.movie.dto.SignUpRequest;
import com.umc.movie.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 우리 응답 DTO 이름(ApiResponse)과 Swagger 애노테이션 이름이 같아서, Swagger 쪽은 전체 경로로 씁니다.
@Tag(name = "Member", description = "회원가입·중복 확인(공개), 내 정보(토큰 필요)")
@RestController
@RequiredArgsConstructor
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;

    // 형식이 틀리면 Service(DB 조회)까지 가지 않고 바로 400으로 응답합니다.
    @Operation(summary = "닉네임 중복 확인 (공개)", description = "사용할 수 있으면 available: true입니다. 2~12자가 아니면 400입니다.")
    @SecurityRequirements
    @GetMapping("/nickname/{nickname}")
    public ApiResponse<NicknameCheckResponse> checkNickname(
            @PathVariable @Size(min = 2, max = 12, message = "닉네임은 2~12자여야 합니다.") String nickname) {
        return ApiResponse.ok("닉네임 중복 확인에 성공했습니다.", memberService.checkNickname(nickname));
    }

    @Operation(summary = "이메일 중복 확인 (공개)", description = "사용할 수 있으면 available: true입니다. 이메일 형식이 아니면 400입니다.")
    @SecurityRequirements
    @GetMapping("/email/{email}")
    public ApiResponse<EmailCheckResponse> checkEmail(
            @PathVariable @Email(message = "이메일 형식이 올바르지 않습니다.") String email) {
        return ApiResponse.ok("이메일 중복 확인에 성공했습니다.", memberService.checkEmail(email));
    }

    @Operation(summary = "회원가입 (공개)", description = "이메일, 비밀번호, 닉네임으로 회원을 등록합니다. 토큰 없이 호출합니다. 응답에 비밀번호는 없습니다.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "가입 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "입력값 규칙 위반",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.INVALID_PASSWORD))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "이메일 또는 닉네임 중복",
                    content = @Content(examples = {
                            @ExampleObject(name = "닉네임 중복", value = SwaggerExamples.NICKNAME_DUPLICATED),
                            @ExampleObject(name = "이메일 중복", value = SwaggerExamples.EMAIL_DUPLICATED)
                    }))
    })
    @SecurityRequirements
    @PostMapping
    public ResponseEntity<ApiResponse<MemberResponse>> signUp(@Valid @RequestBody SignUpRequest request) {
        MemberResponse response = memberService.signUp(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("회원가입에 성공했습니다.", response));
    }

    // URL 어디에도 누구의 정보인지 적혀 있지 않습니다. 인터셉터가 토큰에서 꺼내 담아둔 memberId를 씁니다.
    @Operation(summary = "내 정보 조회", description = "토큰의 주인인 회원의 이메일, 닉네임, 가입 시각을 조회합니다.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "조회 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "토큰 없음·위조·만료",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.TOKEN_MISSING)))
    })
    @GetMapping("/me")
    public ApiResponse<MemberInfoResponse> getMyInfo(@LoginMember Long memberId) {
        return ApiResponse.ok("회원 정보를 조회했습니다.", memberService.getMyInfo(memberId));
    }

    @Operation(summary = "내 정보 수정", description = "닉네임을 바꿉니다. 지금 내 닉네임으로 다시 보내는 것은 중복으로 보지 않습니다.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "수정 성공"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "닉네임 2~12자 위반",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.INVALID_NICKNAME))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "토큰 없음·위조·만료",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.TOKEN_MISSING))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "다른 회원이 쓰는 닉네임",
                    content = @Content(examples = @ExampleObject(value = SwaggerExamples.NICKNAME_DUPLICATED)))
    })
    @PatchMapping("/me")
    public ApiResponse<MemberInfoResponse> updateMyInfo(
            @LoginMember Long memberId,
            @Valid @RequestBody MemberUpdateRequest request) {
        return ApiResponse.ok("회원 정보를 수정했습니다.", memberService.updateMyInfo(memberId, request));
    }
}
