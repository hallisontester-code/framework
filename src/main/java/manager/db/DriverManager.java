package manager.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import asserts.CheckPoint;

public abstract class DriverManager {
	protected abstract Connection getConnectionData() throws SQLException;
	protected abstract Connection getConnectionData(String urlConnection) throws SQLException;
	protected abstract Connection getConnectionData(String host, String port, String bd) throws SQLException;
	
	public static Properties PROPS = CheckPoint.PROPS;

	public Connection getConnection() throws SQLException {
		return getConnectionData();
	}
	
	public Connection getConnection(String url) throws SQLException {
		return getConnectionData(url);
	}
	
	public Connection getConnection(String host, String port, String bd) throws SQLException {
		return getConnectionData(host, port, bd);
	}
}
