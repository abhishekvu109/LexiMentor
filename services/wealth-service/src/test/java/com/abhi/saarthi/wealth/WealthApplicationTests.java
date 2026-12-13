package com.abhi.saarthi.wealth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Boots the full context against in-memory H2 (see src/test/resources/application-test.yaml). */
@SpringBootTest
@ActiveProfiles("test")
class WealthApplicationTests {

    @Test
    void contextLoads() {
    }
}
