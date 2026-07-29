package manager.db;

import java.sql.Connection;
import java.sql.SQLException;

public class DriverPostgre extends DriverManager {

	@Override
	protected Connection getConnectionData() throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:postgresql://%s:%s/%s", PROPS.getProperty("postgre.host"), PROPS.getProperty("postgre.port"),PROPS.getProperty("postgre.bd")), 
				PROPS.getProperty("postgre.user"),
				PROPS.getProperty("postgre.pass"));
	}

	@Override
	protected Connection getConnectionData(String host, String port, String bd) throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:postgresql://%s:%s/%s", host, port, bd), 
				PROPS.getProperty("postgre.user"),
				PROPS.getProperty("postgre.pass"));
	}

	@Override
	protected Connection getConnectionData(String urlConnection) throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:postgresql://%s", urlConnection), 
				PROPS.getProperty("postgre.user"),
				PROPS.getProperty("postgre.pass"));
	}

}
