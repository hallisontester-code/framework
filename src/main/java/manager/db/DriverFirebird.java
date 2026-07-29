package manager.db;

import java.sql.Connection;
import java.sql.SQLException;

public class DriverFirebird extends DriverManager {

	@Override
	protected Connection getConnectionData() throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:firebirdsql:%s/%s:%s", PROPS.getProperty("firebird.host"), PROPS.getProperty("firebird.port"),PROPS.getProperty("firebird.bd")), 
				PROPS.getProperty("firebird.user"),
				PROPS.getProperty("firebird.pass"));
	}

	@Override
	protected Connection getConnectionData(String host, String port, String bd) throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:firebirdsql:%s/%s:%s", host, port, bd), 
				PROPS.getProperty("firebird.user"),
				PROPS.getProperty("firebird.pass"));
	}

	@Override
	protected Connection getConnectionData(String urlConnection) throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:firebirdsql:%s", urlConnection), 
				PROPS.getProperty("firebird.user"),
				PROPS.getProperty("firebird.pass"));
	}

}
