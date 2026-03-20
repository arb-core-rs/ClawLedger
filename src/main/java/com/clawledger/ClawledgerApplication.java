package com.clawledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.clawledger.config.AppSecurityProperties;
import com.clawledger.config.IdempotencyProperties;
import com.clawledger.config.NotificationProperties;
import com.clawledger.config.ReminderProperties;

@SpringBootApplication(exclude = {
        UserDetailsServiceAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class
})
@EnableScheduling
@EnableConfigurationProperties({AppSecurityProperties.class, IdempotencyProperties.class, ReminderProperties.class, NotificationProperties.class})
public class ClawledgerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClawledgerApplication.class, args);
	}

}
