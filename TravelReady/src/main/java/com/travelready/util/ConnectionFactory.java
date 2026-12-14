package com.travelready.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {
    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("TRAVELREADY_DB_URL");
        String user = System.getenv("TRAVELREADY_DB_USER");
        String password = System.getenv("TRAVELREADY_DB_PASSWORD");
        if (user == null || user.isBlank() || password == null || password.isEmpty()) {
            throw new SQLException("TravelReady의 Oracle 계정 환경 변수를 확인하세요.");
        }
        if (url == null || url.isBlank()) {
            url = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
        }

        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("WEB-INF/lib에 ojdbc11.jar가 필요합니다.", e);
        }
        return DriverManager.getConnection(url, user, password);
    }
}
