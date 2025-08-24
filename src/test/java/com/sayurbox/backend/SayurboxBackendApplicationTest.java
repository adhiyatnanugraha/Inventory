package com.sayurbox.backend;

import org.junit.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.Assert.assertNull;

@SpringBootApplication
@ActiveProfiles("test")
class SayurboxBackendApplicationTest {
    @Test
    public static void main(String[] args) {
        assertNull(SpringApplication.run(SayurboxBackendApplicationTest.class, args));
    }
}
