package manager.driver;

import java.net.URI;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.testng.annotations.Optional;

import exception.AutomacaoBusinessException;


public class DriverManagerSafari extends DriverManager {

	@Override
	protected WebDriver createDriver(boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional PageLoadStrategy pageLoadStrategy) throws Exception {
		SafariOptions safOptions = new SafariOptions();
		safOptions.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
		safOptions.setUseTechnologyPreview(true);
		safOptions.setPageLoadStrategy(pageLoadStrategy);
		safOptions.setAcceptInsecureCerts(Boolean.parseBoolean(PROPS.getProperty("safari.certificados", "false")));

		DriverManagerFactory.setCustomCapabilities(safOptions);
		
		if (local) {
			return new SafariDriver(safOptions);
		}else{
			try {
				url = URI.create(PROPS.getProperty("node.url.remote")).toURL();
				return new RemoteWebDriver(url,safOptions);
			} catch (NullPointerException nullEx) {
				throw new AutomacaoBusinessException(StringUtils.join("Propriedade definida incorretamente 'node.url.remote': ", PROPS.getProperty("node.url.remote" , "NULL"), "\n\tVerifique o arquivo de configuração: 'config.properties'"));
			} catch (SessionNotCreatedException sessionEx) {
				throw new AutomacaoBusinessException("Falha ao tentar abrir sessão no WebDriver: " + safOptions.getBrowserName().toUpperCase() + "\nVerifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1"), sessionEx.getCause());
			} catch (Exception ex) {
				throw new AutomacaoBusinessException("Falha catastrófica ao tentar iniciar os testes remotamente.\n Verifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1") + " e os arquivos de configuração do seu projeto", ex.getCause());
			}
		}
	}
}