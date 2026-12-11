package io.github.aaronmarek.realtimechat.support;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.mysql.MySQLContainer;

/**
 * Un unico contenedor MySQL compartido por todas las pruebas de la ejecucion
 * Se inicia la primera vez que se utiliza esta clase y Testcontainers lo elimina
 * cuando finalizan las pruebas
 */
public final class MySqlTestContainer {

    private static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    static {
        MYSQL.start();
    }

    private MySqlTestContainer() {
    }

    /** Configura el datasource de Spring para que utilice el contenedor. */
    public static void register(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }
}
