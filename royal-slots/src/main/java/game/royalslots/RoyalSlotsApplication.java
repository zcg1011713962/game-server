package game.royalslots;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("game.royalslots.mybatis.mapper")
@org.springframework.scheduling.annotation.EnableScheduling
@SpringBootApplication(scanBasePackages = {"game.royalslots", "game.common"})
public class RoyalSlotsApplication {
    public static void main(String[] args) {
        SpringApplication.run(RoyalSlotsApplication.class, args);
    }
}