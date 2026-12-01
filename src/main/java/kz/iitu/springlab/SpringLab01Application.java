package kz.iitu.springlab;

import kz.iitu.springlab.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

// LAB12: removed redundant @ComponentScan - @SpringBootApplication already scans kz.iitu.springlab.
// An explicit @ComponentScan disables the TypeExcludeFilter and breaks slice tests (@WebMvcTest, @DataJpaTest).
@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class SpringLab01Application {

    public static void main(String[] args) {
        SpringApplication.run(SpringLab01Application.class, args);
    }
}