package manager.driver;

import java.net.URI;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.ie.InternetExplorerDriver;
import org.openqa.selenium.ie.InternetExplorerOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Optional;

import exception.AutomacaoBusinessException;

public class DriverManagerIE extends DriverManager {

	@Override
	protected WebDriver createDriver(boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional PageLoadStrategy pageLoadStrategy) throws Exception {
		InternetExplorerOptions ieOptions = new InternetExplorerOptions();
		ieOptions.setCapability(InternetExplorerDriver.FORCE_CREATE_PROCESS, true);
		ieOptions.setCapability(InternetExplorerDriver.IE_SWITCHES, "-private");
		ieOptions.setPageLoadStrategy(pageLoadStrategy);
		ieOptions.setAcceptInsecureCerts(Boolean.parseBoolean(PROPS.getProperty("IE.certificados", "false")));
		ieOptions.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.ACCEPT);
		ieOptions.setCapability("se:downloadsEnabled", true);

		DriverManagerFactory.setCustomCapabilities(ieOptions);
		
		if (local) {
			return new InternetExplorerDriver(ieOptions);
		}else{
			try {
				url = URI.create(PROPS.getProperty("node.url.remote")).toURL();
				return new RemoteWebDriver(url, ieOptions);
			} catch (NullPointerException nullEx) {
				throw new AutomacaoBusinessException(StringUtils.join("Propriedade definida incorretamente 'node.url.remote': ", PROPS.getProperty("node.url.remote" , "NULL"), "\n\tVerifique o arquivo de configuração: 'config.properties'"));
				
			} catch (SessionNotCreatedException sessionEx) {
				throw new AutomacaoBusinessException("Falha ao tentar abrir sessão no WebDriver: " + ieOptions.getBrowserName().toUpperCase() + "\nVerifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1"), sessionEx.getCause());
				
			} catch (Exception ex) {
				throw new AutomacaoBusinessException("Falha catastrófica ao tentar iniciar os testes remotamente.\n Verifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1") + " e os arquivos de configuração do seu projeto", ex.getCause());
			}
		}

	}
}
