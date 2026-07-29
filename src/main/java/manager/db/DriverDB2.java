package manager.db;

import java.sql.Connection;
import java.sql.SQLException;

public class DriverDB2 extends DriverManager {

	@Override
	protected Connection getConnectionData() throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:db2://%s:%s/%s", PROPS.getProperty("db2.host"), PROPS.getProperty("db2.port"),PROPS.getProperty("db2.bd")), 
				PROPS.getProperty("db2.user"),
				PROPS.getProperty("db2.pass"));
	}

	@Override
	protected Connection getConnectionData(String host, String port, String bd) throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:db2://%s:%s/%s", host, port, bd), 
				PROPS.getProperty("db2.user"),
				PROPS.getProperty("db2.pass"));
	}

	@Override
	protected Connection getConnectionData(String urlConnection) throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:db2://%s", urlConnection), 
				PROPS.getProperty("db2.user"),
				PROPS.getProperty("db2.pass"));
	}
}
