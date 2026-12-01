-- 영화 평점 서비스 스키마 (MySQL 8.0)
-- 운영 RDS에서는 앱이 테이블을 만들지 않으므로(ddl-auto: validate), 이 파일로 먼저 테이블을 준비합니다.
-- 실행: mysql -h {RDS_ENDPOINT} -P 3306 -u {DB_USER} -p < 01_schema.sql

CREATE DATABASE IF NOT EXISTS umc_movie
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE umc_movie;

CREATE TABLE IF NOT EXISTS member (
    member_id  BIGINT       NOT NULL AUTO_INCREMENT,
    email      VARCHAR(254) NOT NULL,
    password   VARCHAR(60)  NOT NULL, -- bcrypt 해시(60자)
    nickname   VARCHAR(50)  NOT NULL,
    created_at DATETIME(6)  NOT NULL,
    updated_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (member_id),
    UNIQUE KEY email (email),       -- 중복이면 MEMBER409_2
    UNIQUE KEY nickname (nickname)  -- 중복이면 MEMBER409_1
);

CREATE TABLE IF NOT EXISTS rating (
    rating_id  BIGINT      NOT NULL AUTO_INCREMENT,
    member_id  BIGINT      NOT NULL,
    movie_id   BIGINT      NOT NULL, -- TMDB 영화 ID (FK 아님)
    score      TINYINT     NOT NULL,
    comment    TEXT        NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (rating_id),
    UNIQUE KEY uk_rating_member_movie (member_id, movie_id), -- 중복이면 RATING409_1
    CONSTRAINT fk_rating_member FOREIGN KEY (member_id) REFERENCES member (member_id)
);

CREATE TABLE IF NOT EXISTS favorite (
    favorite_id BIGINT      NOT NULL AUTO_INCREMENT,
    member_id   BIGINT      NOT NULL,
    movie_id    BIGINT      NOT NULL, -- TMDB 영화 ID (FK 아님)
    created_at  DATETIME(6) NOT NULL,
    updated_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (favorite_id),
    UNIQUE KEY uk_favorite_member_movie (member_id, movie_id), -- 중복이면 FAVORITE409_1
    CONSTRAINT fk_favorite_member FOREIGN KEY (member_id) REFERENCES member (member_id)
);
