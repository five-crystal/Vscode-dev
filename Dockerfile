# =====================================================================
# 배포용 Docker 이미지 (멀티 스테이지 빌드)
#   1단계(build): Maven으로 war를 만든다. 빌드 도구는 최종 이미지에 남지 않는다.
#   2단계(run)  : JRE만 있는 가벼운 이미지에 war 하나만 넣어 실행한다.
#
# 로컬에서 확인:  docker build -t santa-escape .
#                docker compose up        (MySQL과 함께 실행, compose.yaml 참고)
# =====================================================================

# ---------- 1단계: 빌드 ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# pom.xml을 먼저 복사해서 의존성만 받아 둔다.
# 소스만 바뀌었을 때는 이 층을 다시 쓰므로(캐시) 빌드가 빨라진다.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
# 테스트는 CI(GitHub Actions)에서 이미 돌리므로 이미지 빌드에서는 건너뛴다
RUN mvn -B -q package -DskipTests

# ---------- 2단계: 실행 ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# 보안: root가 아닌 일반 사용자로 실행한다
RUN useradd --system --create-home app
USER app

COPY --from=build /app/target/santa-escape.war app.war

# 배포 환경에서는 prod 프로필(MySQL)을 쓴다. DB 접속 정보는 실행할 때 환경변수로 넣는다.
ENV SPRING_PROFILES_ACTIVE=prod \
    TZ=Asia/Seoul \
    JAVA_OPTS="-XX:MaxRAMPercentage=75"

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.war"]
