package com.nutrigest.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public class DBConfig {
    private static HikariDataSource ds;

    static {
        HikariConfig config = new HikariConfig();
        // EDITAR: credenciales y URL según entorno
        config.setJdbcUrl("jdbc:mysql://localhost:3306/nutrigest?useSSL=false&serverTimezone=UTC");
        config.setUsername("root");
        config.setPassword("**Livel13579**");
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        ds = new HikariDataSource(config);
    }

    public static DataSource getDataSource() {
        return ds;
    }

    public static void close() {
        if (ds != null) ds.close();
    }
}
