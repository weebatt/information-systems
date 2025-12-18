package org.example.db;

import com.alibaba.druid.pool.DruidDataSource;
import jakarta.enterprise.context.ApplicationScoped;
import org.example.config.Env;

import javax.sql.DataSource;

@ApplicationScoped
public class DruidDataSourceProvider {
    private volatile DruidDataSource ds;

    public DataSource get() {
        if (ds == null) {
            synchronized (this) {
                if (ds == null) {
                    DruidDataSource d = new DruidDataSource();
                    String host = Env.getOrDefault("DB_HOST", "localhost");
                    String port = Env.getOrDefault("DB_PORT", "5432");
                    String name = Env.getOrDefault("DB_NAME", "studs");
                    d.setUrl("jdbc:postgresql://" + host + ":" + port + "/" + name);
                    d.setUsername(Env.getOrDefault("DB_USER", "studs"));
                    d.setPassword(Env.getOrDefault("DB_PASS", "studs"));
                    d.setDriverClassName("org.postgresql.Driver");
                    // Reasonable defaults; can be tuned via env if needed
                    d.setInitialSize(2);
                    d.setMaxActive(20);
                    d.setMinIdle(1);
                    d.setMaxWait(60000);
                    d.setValidationQuery("SELECT 1");
                    d.setTestWhileIdle(true);
                    d.setTestOnBorrow(false);
                    d.setTestOnReturn(false);
                    ds = d;
                }
            }
        }
        return ds;
    }
}

