package uteis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Log {

	private static Logger Logger = LoggerFactory.getLogger("- Logger");
	
	/**
	 * Expoe o log da execucao no nivel INFO
	 * @param message
	 */
	public static void info(String message) {
		Logger.info(message);
	}
	
	/**
	 * Expoe o log da execucao no nivel WARNING
	 * @param message
	 */
	public static void warn(String message) {
		Logger.warn(message);
	}

	/**
	 * Expoe o log da execucao no nivel ERROR
	 * @param message
	 */
	public static void error(String message) {
		Logger.error(message);
	}

	/**
	 * Expoe o log da execucao no nivel DEBUG
	 * @param message
	 */
	public static void debug(String message) {
		Logger.debug(message);
	}
}
