package com.umc.movie.config;

import com.umc.movie.interceptor.AuthInterceptor;
import com.umc.movie.resolver.LoginMemberArgumentResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final LoginMemberArgumentResolver loginMemberArgumentResolver;

    // 허용할 프론트 Origin은 환경마다 다르므로 코드가 아니라 설정(application-{profile}.yaml)에서 읽습니다.
    // 운영에서는 FRONTEND_ORIGIN 환경변수로 바꿀 수 있고, 쉼표로 여러 개를 줄 수 있습니다.
    @Value("${cors.allowed-origins:http://localhost:5173}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 모든 경로에 대해
                .allowedOrigins(allowedOrigins) // 설정에 적힌 출처에서 오는 요청만 허용
                .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                // 전부 잠그고, 로그인 없이 써야 하는 경로만 열어줍니다.
                // 새 API를 만들고 여기 추가하는 걸 깜빡해도 잠긴 채로 남아서 안전합니다.
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/**",              // 로그인
                        "/members",              // 회원가입 (POST /members)
                        "/members/nickname/**",  // 닉네임 중복 체크
                        "/members/email/**",     // 이메일 중복 체크
                        "/members/*/ratings",    // 유저별 평점 조회 (공개 목록)
                        "/error",                // 스프링 내부 에러 경로
                        "/swagger-ui/**",        // Swagger UI 화면
                        "/swagger-ui.html",
                        "/v3/api-docs/**"        // Swagger가 읽는 OpenAPI 문서(JSON)
                );
    }

    // 컨트롤러 파라미터의 @LoginMember를 처리할 리졸버를 등록합니다.
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(loginMemberArgumentResolver);
    }
}
