package com.umc.movie.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.umc.movie.dto.CreateMovieRecordRequest;
import com.umc.movie.entity.Favorite;
import com.umc.movie.entity.Member;
import com.umc.movie.repository.FavoriteRepository;
import com.umc.movie.repository.MemberRepository;
import com.umc.movie.repository.RatingRepository;
import com.umc.movie.util.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 선택 미션: POST /movie-records가 실패하면 앞서 저장한 평점까지 정말 되돌아가는지 증명합니다.
//
// 우리 Service는 저장을 시작하기 "전에" 즐겨찾기 중복을 먼저 검사합니다. 그래서 "이미 즐겨찾기한 영화"를 그대로 요청하면
// 평점을 저장하기 전에 막혀서, 트랜잭션이 없어도 평점이 남지 않습니다. 트랜잭션을 증명하려면
// "사전 검사는 통과했는데 즐겨찾기 저장에서 실패하는" 상황(동시 요청)을 만들어야 합니다.
// 그래서 즐겨찾기 Repository만 가짜로 바꿔, 사전 검사는 통과시키고 저장할 때 UNIQUE 위반을 던지게 합니다.
//
// 이 클래스에는 @Transactional을 붙이지 않습니다. 붙이면 Service의 트랜잭션이 테스트 트랜잭션에 합쳐져서,
// rollback이 테스트가 끝날 때로 미뤄지고 요청 직후의 평점 개수를 제대로 확인할 수 없습니다.
@SpringBootTest
@AutoConfigureMockMvc
class MovieRecordTransactionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @MockitoBean
    private FavoriteRepository favoriteRepository;

    @AfterEach
    void tearDown() {
        // 테스트 트랜잭션이 없으므로 직접 정리합니다. (평점 → 회원 순서: 외래 키)
        ratingRepository.deleteAll();
        memberRepository.deleteAll();
    }

    @Test
    @DisplayName("평점 저장 후 즐겨찾기 저장이 UNIQUE 위반으로 실패하면 409를 응답하고 평점도 남지 않는다")
    void rollbackRatingWhenFavoriteFails() throws Exception {
        // given: 로그인한 회원이 있고,
        Member member = memberRepository.save(Member.builder()
                .email("challenger@umc.com")
                .password("$2a$10$abcdefghijklmnopqrstuv")
                .nickname("영화조아")
                .build());
        String authorization = "Bearer " + jwtUtil.createAccessToken(member.getMemberId(), member.getEmail());

        // 사전 검사 시점에는 즐겨찾기가 없었는데, 저장하는 순간 다른 요청이 먼저 저장해 UNIQUE에 걸린 상황
        given(favoriteRepository.existsByMember_MemberIdAndMovieId(anyLong(), anyLong())).willReturn(false);
        given(favoriteRepository.save(any(Favorite.class))).willThrow(duplicateFavoriteException());

        long ratingCountBefore = ratingRepository.count();

        // when: 평점 + 즐겨찾기를 함께 저장하는 영화 기록을 요청하면
        mockMvc.perform(post("/movie-records")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateMovieRecordRequest(550L, 5, "트랜잭션 테스트", true))))
                // then: 즐겨찾기 중복으로 실패하고
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FAVORITE409_1"));

        // then: 이미 INSERT했던 평점도 rollback되어 개수가 그대로다 ("예외가 났다"에서 멈추지 않고 데이터까지 확인)
        assertThat(ratingRepository.count()).isEqualTo(ratingCountBefore);
    }

    // MySQL이 실제로 던지는 중복 키 오류(1062)와 같은 모양으로 만듭니다.
    private DataIntegrityViolationException duplicateFavoriteException() {
        SQLException cause = new SQLException(
                "Duplicate entry '1-550' for key 'favorite.uk_favorite_member_movie'", "23000", 1062);
        return new DataIntegrityViolationException("could not execute statement", cause);
    }
}
