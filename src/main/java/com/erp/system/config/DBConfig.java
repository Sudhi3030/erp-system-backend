package com.erp.system.config;

import com.erp.system.constants.ErpConstants;
import io.r2dbc.pool.ConnectionPool;
import io.r2dbc.pool.ConnectionPoolConfiguration;
import io.r2dbc.spi.ConnectionFactories;
import io.r2dbc.spi.ConnectionFactory;
import io.r2dbc.spi.ConnectionFactoryOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer;
import org.springframework.r2dbc.connection.init.ResourceDatabasePopulator;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.time.Duration;

@Configuration
@EnableTransactionManagement
public class DBConfig {

    @Value("${erp-system.dbConfig}")
    private String databaseConfig;

    @Value("${spring.r2dbc.url}")
    private String r2dbcUrl;

    @Value("${spring.r2dbc.username}")
    private String username;

    @Value("${spring.r2dbc.password}")
    private String password;

    @Bean(destroyMethod = "dispose")
    @Primary
    public ConnectionPool connectionFactory() {
        ConnectionFactory rawConnectionFactory = ConnectionFactories.get(ConnectionFactoryOptions.builder()
                .from(ConnectionFactoryOptions.parse(r2dbcUrl))
                .option(ConnectionFactoryOptions.USER, username)
                .option(ConnectionFactoryOptions.PASSWORD, password)
                .build());

        ConnectionPoolConfiguration configuration = ConnectionPoolConfiguration.builder(rawConnectionFactory)
                .initialSize(2)
                .maxSize(15)
                .maxIdleTime(Duration.ofMinutes(5))
                .maxLifeTime(Duration.ofMinutes(30))
                .backgroundEvictionInterval(Duration.ofMinutes(1))
                .validationQuery("SELECT 1")
                .maxCreateConnectionTime(Duration.ofSeconds(10))
                .maxAcquireTime(Duration.ofSeconds(15))
                .build();

        return new ConnectionPool(configuration);
    }

    @Bean
    public ConnectionFactoryInitializer initializer(ConnectionFactory connectionFactory) {
        ConnectionFactoryInitializer initializer = new ConnectionFactoryInitializer();
        initializer.setConnectionFactory(connectionFactory);
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();

        if (databaseConfig.equalsIgnoreCase(ErpConstants.CREATE)) {
            populator.addScript(new ClassPathResource("DropTables/DropTable.sql"));
            populator.addScript(new ClassPathResource("Tables/Create.sql"));
            populator.addScript(new ClassPathResource("Tables/MasterDatas/MasterData.sql"));
        } else if (databaseConfig.equalsIgnoreCase(ErpConstants.UPDATE)) {
            populator.addScript(new ClassPathResource("UpdateTables/UpdateTable.sql"));
        }

        initializer.setDatabasePopulator(populator);
        return initializer;
    }
}
