package com.santaescape;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * 애플리케이션 시작점.
 *
 * <p>war로 패키징하므로 {@link SpringBootServletInitializer}를 상속한다.
 * 덕분에 두 가지 방법으로 모두 실행할 수 있다.</p>
 * <ul>
 *   <li>{@code java -jar santa-escape.war} : 내장 Tomcat으로 바로 실행 (Docker 배포에서 사용)</li>
 *   <li>외부 Tomcat의 webapps 폴더에 war를 넣어 실행 (전통적인 배포 방식)</li>
 * </ul>
 */
@SpringBootApplication
public class SantaEscapeApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(SantaEscapeApplication.class, args);
    }

    /** 외부 Tomcat이 war를 실행할 때 이 클래스를 시작점으로 알려 준다. */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(SantaEscapeApplication.class);
    }
}
