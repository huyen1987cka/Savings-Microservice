package com.bank.account;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@Disabled("Requires a running PostgreSQL; covered by docker-compose smoke tests instead.")
@SpringBootTest(classes = AccountServiceApplication.class)
class AccountservicebankApplicationTests {

	@Test
	void contextLoads() {
	}

}
