package asserts;

import static io.qameta.allure.Allure.getLifecycle;
import static io.qameta.allure.Allure.step;

import java.util.Map;
import java.util.UUID;

import org.testng.asserts.Assertion;
import org.testng.asserts.IAssert;
import org.testng.collections.Maps;

import io.qameta.allure.Allure;
import io.qameta.allure.Allure.StepContext;
import io.qameta.allure.model.Status;
import uteis.Log;

/**
 * Coleção de asserts que deve ser validado ao final com metodo assertAll() 
 */
public class SoftAssert extends Assertion{
	private Map<String, String> m_errors = Maps.newLinkedHashMap();
	public String failedCT = "", actual, expected, msg = null,status, name = "";
	int limit = 0;

	@Override
	protected void doAssert(IAssert<?> a) {
		onBeforeAssert(a);
		
		step(step -> {
			setStepParameters(step);		
		
			try {
				a.doAssert();
				onAssertSuccess(a);			
				step.name(status = "PASSED: " + a.getMessage());
				
			} catch (AssertionError ex) {
				onAssertFailure(a, ex);
				step.name(status = "FAILED: " + a.getMessage());				

				while(!name.startsWith("CT") && ++limit < 5) {
					getLifecycle().updateStep(stepTest -> {
						name=stepTest.getName();
						stepTest.setStatus(Status.FAILED);						
						if(name.startsWith("CT")) {
							failedCT = getLifecycle().getCurrentTestCaseOrStep().get();
							m_errors.putIfAbsent(stepTest.getName(), "\n" + stepTest.getName());
							return;
						}
						getLifecycle().stopStep();
					});					
				};
				m_errors.put(UUID.randomUUID().toString(), "\t" + ex.toString());
	
			}catch (Exception ex) {
			//Update General Status Broken 
				getLifecycle().updateStep(stepActual ->{
					if(stepActual.getName().startsWith("CT")){
						stepActual.setStatus(Status.BROKEN);
						failedCT = getLifecycle().getCurrentTestCaseOrStep().get();
						m_errors.putIfAbsent(stepActual.getName(), "\n" + stepActual.getName());
					}
				});
				m_errors.put(UUID.randomUUID().toString(), "\t" + ex.toString());
	
			} finally {	
				name = "";
				limit = 0; 
				msg = null;
				Log.info(status);			
				onAfterAssert(a);
			}
		});
	}

	/**
	 * Coleta todas as validações do TestCase e adiciona o conjunto de falhas no Report
	 * 
	 */	
	public void assertAll() {
		if(!m_errors.isEmpty()){
			StringBuilder sb = new StringBuilder("As seguintes validações falharam:");
            m_errors.forEach((key, value) -> sb.append("\n").append(value));
			m_errors.clear();
			Allure.addAttachment("Exceptions", sb.toString());
			throw new AssertionError();
		}
	}
	/**Define objetos actual e expected para validadores 
	 * 
	 * @param actual
	 * @param expected
	 * @return
	 */
	public SoftAssert setValidate(Object actual, Object expected){
		this.actual = String.valueOf(actual);
		this.expected = String.valueOf(expected);
		return this;
	}
	
	/**Define objeto mensagem para validadores
	 * 
	 * @param msg
	 * @return
	 */
	public SoftAssert setValidate(Object msg){
		this.msg = String.valueOf(msg);
		return this;
	}
	
	/**Define parametros do step de validacao
	 * 
	 * @param step
	 */
	private void setStepParameters(StepContext step) {
		if (msg != null) {
			step.parameter("Mensagem", "'" + msg + "'");
		} else {
			step.parameter("Valor Atual", "'" + actual + "'");
			step.parameter("Valor Esperado", "'" + expected + "'");
		}
	}
}
