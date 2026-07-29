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
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import uteis.LeitorProperties;

public class DriverManagerIOS extends DriverManager {

	@Override
	protected WebDriver createDriver(boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional PageLoadStrategy pageLoadStrategy) throws Exception {
		Properties props = new LeitorProperties("IOSDevice.properties").getProperties();
		
		XCUITestOptions options = new XCUITestOptions()
				.setPlatformName(props.getProperty("platformName"))
                .setDeviceName(udid)
                .setBundleId(props.getProperty("bundleId"))
                .fullReset()
                .setNewCommandTimeout(Duration.ofMinutes(3))
                .setAutomationName(props.getProperty("automationName"))
                .setPlatformVersion(props.getProperty("platformVersion"))
                .eventTimings(); 
        options.setCapability("appium:udid", udid);

        DriverManagerFactory.setCustomCapabilities(options);

		String url = local ? PROPS.getProperty("node.url.local") : PROPS.getProperty("node.url.remote");
		try {
			return new IOSDriver(URI.create(url).toURL(), options);
		} catch (NullPointerException nullEx) {
			throw new AutomacaoBusinessException(StringUtils.join("Propriedade definida incorretamente 'Appium URL': ", url, "\n\tVerifique o arquivo de configuração: 'config.properties'"));
			
		} catch (SessionNotCreatedException sessionEx) {
			throw new AutomacaoBusinessException("Falha ao tentar abrir sessão no WebDriver: " + options.getBrowserName().toUpperCase() + "\nVerifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1"), sessionEx.getCause());
			
		} catch (Exception ex) {
			throw new AutomacaoBusinessException("Falha catastrófica ao tentar iniciar os testes remotamente.\n Verifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1") + " e os arquivos de configuração do seu projeto", ex.getCause());
		}		

	}
}
