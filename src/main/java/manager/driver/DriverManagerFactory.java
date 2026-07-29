package manager.driver;

import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import asserts.CheckPoint;
import exception.AutomacaoBusinessException;
import farm.DeviceFarmRequest;
import manager.ui.ActionUi;
import reporter.ReportListener;
import uteis.Log;

public class DriverManagerFactory {
	protected static ThreadLocal<WebDriver> threadDriver = new ThreadLocal<WebDriver>();
	public static Properties PROPS = CheckPoint.PROPS;
	private static final DeviceFarmRequest farm = new DeviceFarmRequest();
	protected static ThreadLocal<String> udid = new ThreadLocal<String>();
	protected static ThreadLocal<Boolean> local = new ThreadLocal<Boolean>();
	protected static String plataforma;
	protected static Object plataformaOptions;
	protected static boolean customCapability;

	public enum Platform {
		Chrome("manager.driver.DriverManagerChrome"),
		Firefox("manager.driver.DriverManagerFirefox"),
		IE("manager.driver.DriverManagerIE"),
		Safari("manager.driver.DriverManagerSafari"),
		Opera("manager.driver.DriverManagerOpera"),
		Edge("manager.driver.DriverManagerEdge"),
		Android("manager.driver.DriverManagerAndroid"),
		IOS("manager.driver.DriverManagerIOS");

		private final String driverName;

		Platform(String drv) {
			driverName = drv;
		}

		private String getClassName() {
			return driverName;
		}
	}

	
	@BeforeTest
	@Parameters({"platform", "local", "udid", "systemPort", "customProperties", "customCapabilities", "pageLoadStrategy", "environment"})
	public void getDriver(Platform platform, boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional String pageLoadStrategy, @Optional String environment) throws SessionNotCreatedException{
		try {
			plataforma = platform.toString().toLowerCase().trim();
			customCapability = customCapabilities != null ? Boolean.parseBoolean(customCapabilities) : false;
			
			Log.info("Carregando os Drivers: " + platform);
			new CheckPoint();
			CheckPoint.setEnvironment(environment);
			DriverManagerFactory.udid.set(udid);
			DriverManagerFactory.local.set(local);
			reserveDevice();

			if(udid == null) {
				udid = platform.toString().toLowerCase();
			}			
			
			if (null == threadDriver.get() || (!threadDriver.get().toString().contains(platform.toString().toLowerCase()) && !threadDriver.get().toString().contains(udid))) {
				threadDriver.set(((DriverManager)Class.forName(platform.getClassName()).getDeclaredConstructor().newInstance()).buildDriver(local, udid, systemPort, customProperties, customCapabilities, pageLoadStrategy));				
				setDriver();
			}	
			
		} catch (Exception e) {
			releaseDevice();
			throw new AutomacaoBusinessException(
					StringUtils.join("Falha no carregamento do WebDriver: ", platform, " \n", e.getMessage()), e.getCause());
		}
	}

	@AfterTest(alwaysRun = true)
	public void quit() {
		releaseDevice();
		if(threadDriver.get() != null) {
			threadDriver.get().quit();
			threadDriver.remove();
		}
	}

	/**
	 * Define as dependencias do WebDriver
	 * Propagando o driver para as camadas de projeto
	 */
	private void setDriver() {
		ReportListener.setDriver(threadDriver.get());
		ActionUi.setDriver(threadDriver);
		CheckPoint.setDriver(threadDriver.get());
	}
	
	private void reserveDevice() {
		if (isRemoteDevice()) {
			if(farm.getStatusDevice(udid.get())){
				throw new AutomacaoBusinessException("\nDispositivo em uso no Farm: "+ udid.get() + " \nDevice:\n" + farm.getDeviceInfo(udid.get()).prettify());
			}
			farm.setUserDevice(udid.get());
		}
	}
	
	private void releaseDevice() {
		if(isRemoteDevice() && farm.getDeviceInfo(udid.get()).getString("device.owner.name").equals(farm.getUser().getString("user.name")))
			farm.deleteUserDevice(udid.get());
	}
	
	private boolean isRemoteDevice() {
		return udid.get()!=null && !local.get() && farm.isAliveSTF();
	}
	
	public static <T> void setCustomCapabilities(T options) {
	    if (customCapability) {
	        PROPS.stringPropertyNames().stream()
	        .filter(key -> 	key.startsWith(plataforma + ".argument.") || 
	                        key.startsWith(plataforma + ".capability.") || 
	                        key.startsWith(plataforma + ".preference.") || 
	                        key.startsWith(plataforma + ".experimental."))
	        .forEach(key -> {
	            String value = PROPS.getProperty(key);
	            try {
	                if (key.startsWith(plataforma + ".argument.")) {
	                    invokeAddArgument(options, value);
	                } else if (key.startsWith(plataforma + ".preference.")) {
	                    invokeAddPreference(options, key.replace(plataforma + ".preference.", ""), convertValue(value));
	                } else if (key.startsWith(plataforma + ".capability.")) {
	                    invokeSetCapability(options, key.replace(plataforma + ".capability.", ""), convertValue(value));
	                } else if (key.startsWith(plataforma + ".experimental.")) {
	                    invokeSetExperimentalOption(options, key.replace(plataforma + ".experimental.", ""), convertValue(value));
	                }
	            } catch (Exception e) {
	                Log.info(e.getMessage());
	            }
	        });
	    }
	}

	private static void invokeAddArgument(Object options, String value) throws Exception {
	    options.getClass().getMethod("addArguments", String[].class).invoke(options, (Object) new String[]{value});
	}

	private static void invokeAddPreference(Object options, String key, Object value) throws Exception {
	    options.getClass().getMethod("addPreference", String.class, Object.class).invoke(options, key, value);
	}

	private static void invokeSetCapability(Object options, String key, Object value) throws Exception {
	    options.getClass().getMethod("setCapability", String.class, Object.class).invoke(options, key, value);
	}

	private static void invokeSetExperimentalOption(Object options, String key, Object value) throws Exception {
	    options.getClass().getMethod("setExperimentalOption", String.class, Object.class).invoke(options, key, value);
	}

	private static Object convertValue(String value) {
	    if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
	        return Boolean.parseBoolean(value);
	    } else if (value.matches("-?\\d+")) {
	        return Integer.parseInt(value);
	    } else {
	        return value;
	    }
	}
}
