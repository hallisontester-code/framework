package reporter;

import static io.qameta.allure.Allure.getLifecycle;
import static io.qameta.allure.Allure.step;

import java.awt.AWTException;
import java.awt.HeadlessException;
import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

import asserts.SoftAssert;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import uteis.Log;

public class ReportListener implements IInvokedMethodListener{
	/**
	 * Classe para persistir no Allure Report
	 */
	private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
	private static ThreadLocal<SoftAssert> soft = new ThreadLocal<SoftAssert>();
	public static ThreadLocal<String> cenario = new ThreadLocal<String>();
	
	public static WebDriver getDriver() {
		return driver.get();
	}

	public static void setDriver(WebDriver driver) {
		ReportListener.driver.set(driver);
	}

	public static void setAsserts(SoftAssert s) {
		soft.set(s);
	}

	public static SoftAssert getAsserts() {
		return soft.get();
	}
	
	public static void setSteps(String step) {
		if(!step.startsWith("CT") && !step.contains("FAILED") && !step.contains("PASSED")){
			step(step);
		}
	}
	
	public static void stopStep() {	
		if (soft.get().failedCT != null 
				&& soft.get().failedCT.equals(getLifecycle().getCurrentTestCaseOrStep().get())) {
			getLifecycle().stopStep(soft.get().failedCT);
		}
	}
	
	private void setCenario(String methodName) {
		cenario.set(methodName);
	}

	public static String getCenario() {
		return cenario.get();
	}

	public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
//		steps.set(new String());
		System.gc();
		setCenario(method.toString());
	}

	public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
		if (method.isTestMethod()) {
			soft.get().assertAll();
		}
		try {
			if (!testResult.isSuccess() 
					&& !method.getTestMethod().getConstructorOrMethod().getDeclaringClass().getAnnotation(Epic.class).toString().contains("API")
					&& !method.getTestMethod().getConstructorOrMethod().getDeclaringClass().getSuperclass().toString().contains("api.Request")) {
				attachScreenshot();
			}			
		} catch (Exception e) {
			Log.info("Encerramento prematura do teste ou falha ao extrair screenshot. \n\t\t Verifique o Allure Report");
		}
	}

	private void attachScreenshot() throws HeadlessException, AWTException, IOException   {
		try {
			Allure.addAttachment("ScreenShot-On-TestFail", new ByteArrayInputStream(((TakesScreenshot) driver.get()).getScreenshotAs(OutputType.BYTES)));
		}catch (Exception e) {
			Log.info("Falha ao extrair screenshot: " + e.getMessage());
			try {
				Log.info("Extraindo Alert ScreenShot");
				Allure.addAttachment("ScreenShot-On-AlertFail-Msg", driver.get().switchTo().alert().getText());
			} catch (Exception e2) {
				Log.info("Falha ao extrair mensagem do Alert: " + e2.getMessage());
			}
		
		}
	}
}
