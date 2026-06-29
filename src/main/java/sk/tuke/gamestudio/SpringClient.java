package sk.tuke.gamestudio;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestTemplate;
import sk.tuke.gamestudio.game.nonogram.consoleui.UserMenu;
import sk.tuke.gamestudio.service.*;

@SpringBootApplication
@ComponentScan(excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX,
        pattern = "sk.tuke.gamestudio.server.*"))
public class SpringClient {

    public static void main(String[] args) {
        new SpringApplicationBuilder(SpringClient.class).web(WebApplicationType.NONE).run(args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    @Primary
    public ScoreService scoreServiceClient() {
        return new ScoreServiceRestClient();
    }

    @Bean
    @Primary
    public CommentService ratingServiceClient() {
        return new CommentServiceRestClient();
    }

    @Bean
    @Primary
    public RatingService commentServiceClient() {
        return new RatingServiceRestClient();
    }

    @Bean
    public CommandLineRunner runner(UserMenu userMenu) {
        return args -> {
            userMenu.start();
        };
    }
}

