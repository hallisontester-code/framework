package manager.db;

import java.sql.Connection;
import java.sql.SQLException;

public class DriverSQLServer extends DriverManager {

	@Override
	protected Connection getConnectionData() throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:jtds:sqlserver://%s:%s/%s", PROPS.getProperty("sqlServer.host"), PROPS.getProperty("sqlServer.port"), PROPS.getProperty("sqlServer.bd")),
				PROPS.getProperty("sqlServer.user"),
				PROPS.getProperty("sqlServer.pass"));
	}

	@Override
	protected Connection getConnectionData(String host, String port, String bd) throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:jtds:sqlserver://%s:%s/%s", host, port, bd),
				PROPS.getProperty("sqlServer.user"),
				PROPS.getProperty("sqlServer.pass"));
	}

	@Override
	protected Connection getConnectionData(String urlConnection) throws SQLException {
		return java.sql.DriverManager.getConnection(String.format("jdbc:jtds:sqlserver://%s", urlConnection),
				PROPS.getProperty("sqlServer.user"),
				PROPS.getProperty("sqlServer.pass"));
	}

}
