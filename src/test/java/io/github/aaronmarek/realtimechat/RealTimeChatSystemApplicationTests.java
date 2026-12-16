package io.github.aaronmarek.realtimechat;

import io.github.aaronmarek.realtimechat.support.MySqlTestContainer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@ActiveProfiles("test")
class RealTimeChatSystemApplicationTests {

	@DynamicPropertySource
	static void datasourceProperties(DynamicPropertyRegistry registry) {
		MySqlTestContainer.register(registry);
	}

	@Test
	void contextLoads() {
	}
}