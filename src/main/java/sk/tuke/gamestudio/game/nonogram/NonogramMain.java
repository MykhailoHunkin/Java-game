package sk.tuke.gamestudio.game.nonogram;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ConfigurableApplicationContext;
import sk.tuke.gamestudio.game.nonogram.consoleui.UserMenu;

@SpringBootApplication(scanBasePackages = {"sk.tuke.gamestudio"})
@EntityScan(basePackages = {"sk.tuke.gamestudio.entity"})
public class NonogramMain {

    public static void main(String[] args) {
        // Initialize Spring Boot application
        ConfigurableApplicationContext context = SpringApplication.run(NonogramMain.class, args);

        // Get UserMenu from Spring context (with autowired services)
        UserMenu menu = context.getBean(UserMenu.class);
        menu.start();

        // Close Spring context
        context.close();
    }
}
