package manager.db;

import java.sql.Connection;
import java.sql.SQLException;

public class DriverOracle extends DriverManager {

    @Override
    protected Connection getConnectionData() throws SQLException {
        return java.sql.DriverManager.getConnection(String.format("jdbc:oracle:thin:@//%s:%s/%s", PROPS.getProperty("oracle.host"), PROPS.getProperty("oracle.port"),PROPS.getProperty("oracle.bd")), 
                PROPS.getProperty("oracle.user"),
                PROPS.getProperty("oracle.pass"));
    }

    @Override
    protected Connection getConnectionData(String host, String port, String bd) throws SQLException {
        return java.sql.DriverManager.getConnection(String.format("jdbc:oracle:thin:@//%s:%s/%s", host, port, bd), 
                PROPS.getProperty("oracle.user"),
                PROPS.getProperty("oracle.pass"));
    }

    @Override
    protected Connection getConnectionData(String urlConnection) throws SQLException {
        return java.sql.DriverManager.getConnection(String.format("jdbc:oracle:thin:@//%s", urlConnection), 
                PROPS.getProperty("oracle.user"),
                PROPS.getProperty("oracle.pass"));
    }
}
