package uteis;

import static org.awaitility.Awaitility.given;

import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.Callable;

import org.awaitility.Awaitility;
import org.awaitility.core.ConditionFactory;
import org.testng.util.Strings;

import asserts.CheckPoint;


public class Await {
	public static Properties PROPS = CheckPoint.PROPS;
	static Duration timeout = Strings.isNotNullAndNotEmpty(PROPS.getProperty("time"))
			? Duration.ofSeconds(Integer.valueOf(PROPS.getProperty("time")))
			: Duration.ofSeconds(10);
	
	static Duration pollInterval = Strings.isNotNullAndNotEmpty(PROPS.getProperty("pollInterval"))
			? Duration.ofMillis(Integer.valueOf(PROPS.getProperty("pollInterval")))
			: Duration.ofMillis(500);
	
	
	public Await(){
		Awaitility.setDefaultTimeout(timeout);
		Awaitility.setDefaultPollInterval(pollInterval);
	}

	/**
	 * Wait conforme o resultado de metodos ou condicoes assincronas sem Threads
	 * 
	 * @param condition
	 * @return
	 */
	public boolean wait(Callable<Boolean> condition, int ... customTimeoutSeconds) {
		try {			
			await()
				.timeout((customTimeoutSeconds.length > 0) ? Duration.ofSeconds(Integer.valueOf(customTimeoutSeconds[0])) : timeout)
				.until(() -> condition.call());			
			return true;
		} catch (Exception conditionException) {
			return false;
		}
	}
	
	/**
	 * Wait conforme o resultado de metodos ou condicoes assincronas sem Threads
	 * 
	 * @param condition
	 * @param pollInterval
	 * @return
	 */
	public boolean wait(Callable<Boolean> condition, Duration pollInterval, int ... customTimeoutSeconds) {
		try {			
			await()
				.timeout((customTimeoutSeconds.length > 0) ? Duration.ofSeconds(Integer.valueOf(customTimeoutSeconds[0])) : timeout)
				.pollInterval(pollInterval)
				.until(() -> condition.call());
			return true;
		} catch (Exception conditionException) {
			return false;
		}
	}
	
	/**
	 * Retorna uma instancia de ConditionFactory para aguardar condicoes de forma
	 * assincrona.
	 *
	 * @return uma instancia de ConditionFactory configurada.
	 */
	public ConditionFactory await() {
		return given()
				.pollInSameThread()
				.await();
	}
}
