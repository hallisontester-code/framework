package manager.driver;

import java.net.URI;
import java.time.Duration;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Optional;

import exception.AutomacaoBusinessException;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import uteis.LeitorProperties;

public class DriverManagerAndroid extends DriverManager{

	@Override
	protected WebDriver createDriver(boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional PageLoadStrategy pageLoadStrategy) throws Exception {
		String properties = customProperties == null ? "AndroidDevice.properties" : customProperties + ".properties";		
		Properties props = new LeitorProperties(properties).getProperties();
				
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(props.getProperty("platformName"))
                .setDeviceName(udid)
                .setAppPackage(props.getProperty("appPackage"))
                .setAppActivity(props.getProperty("appActivity"))
                .setSystemPort(Integer.parseInt(systemPort))
                .setAutoGrantPermissions(true)                
                .allowTestPackages()
                .setNewCommandTimeout(Duration.ofMinutes(3))
                .setAutomationName(props.getProperty("automationName")) 
                .setDisableWindowAnimation(true)
                .setNoReset(Boolean.parseBoolean(props.getProperty("noReset", "false")))
                .eventTimings();        
        options.setCapability("appium:udid", udid);
		
        DriverManagerFactory.setCustomCapabilities(options);
        
		String url = local ? PROPS.getProperty("node.url.local") : PROPS.getProperty("node.url.remote");
		try {
			return new AndroidDriver(URI.create(url).toURL(), options);
		} catch (NullPointerException nullEx) {
			throw new AutomacaoBusinessException(StringUtils.join("Propriedade definida incorretamente 'Appium URL': ", url, "\n\tVerifique o arquivo de configuração: 'config.properties'"));
			
		} catch (SessionNotCreatedException sessionEx) {
			throw new AutomacaoBusinessException("Falha ao tentar abrir sessão no WebDriver: " + options.getBrowserName().toUpperCase() + "\nVerifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1"), sessionEx.getCause());
			
		} catch (Exception ex) {
			throw new AutomacaoBusinessException("Falha catastrófica ao tentar iniciar os testes remotamente.\n Verifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1") + " e os arquivos de configuração do seu projeto", ex.getCause());
		}		
	}
}
