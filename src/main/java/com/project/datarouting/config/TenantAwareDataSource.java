package com.project.datarouting.config;

import com.project.datarouting.context.TenantContext;
import org.springframework.jdbc.datasource.AbstractDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class TenantAwareDataSource extends AbstractDataSource {

    // Shared schema — tables like audit_log, feature_flags accessible to all tenants
    private static final String SHARED_SCHEMA = "events";
    private final DataSource delegate;

    public TenantAwareDataSource(DataSource delegate) {
        this.delegate = delegate;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return applyTenantSchema(delegate.getConnection());
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return applyTenantSchema(delegate.getConnection(username, password));
    }

    private Connection applyTenantSchema(Connection connection) throws SQLException {
        String tenantId = TenantContext.getTenantId();

        if (tenantId == null) {
            // System tasks (migrations, health checks) run on public schema
            return connection;
        }

        // Tenant schema first, then shared, then public
        // search_path controls which schema Postgres resolves unqualified table names from
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(String.format(
                    "SET search_path = %s, %s, public",
                    tenantId, SHARED_SCHEMA
            ));
        } catch (SQLException e) {
            connection.close();
            throw new SQLException("Failed to set search_path for tenant: " + tenantId, e);
        }

        return connection;
    }
}
