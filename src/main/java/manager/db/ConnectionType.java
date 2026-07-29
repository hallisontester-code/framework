package manager.db;

public enum ConnectionType {
	MYSQL("ALTERAR", "manager.db.DriverMySQL"), 
	POSTGRE("org.postgresql.Driver","manager.db.DriverPostgre"), 
	FIREBIRD("org.firebirdsql.jdbc.FBDriver", "manager.db.DriverFirebird"),
	SQL_SERVER("net.sourceforge.jtds.jdbc.Driver", "manager.db.DriverSQLServer"), 
	ORACLE("oracle.jdbc.driver.OracleDriver", "manager.db.DriverOracle"),
	DB2("com.ibm.db2.jcc.DB2Driver", "manager.db.DriverDB2");


	private final String driver, className;


	ConnectionType(String driver, String className) {
		this.driver = driver;
		this.className = className;
	}

	public String getDriver() {
		return driver;
	}

	public String getClassName() {
		return className;
	}
}
