package manager.driver;

import java.io.File;
import java.net.URI;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Optional;

import exception.AutomacaoBusinessException;
import uteis.DataFactory;
import uteis.Diretorios;

public class DriverManagerOpera extends DriverManager {

	@Override
	protected WebDriver createDriver(boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional PageLoadStrategy pageLoadStrategy) throws Exception {
		ChromeOptions op = new ChromeOptions();
		op.setBinary(PROPS.getProperty("navegador.opera"));
		op.addArguments("private");
		op.addArguments("--lang=pt-br");
		op.addArguments("disable-infobars");
		op.addArguments("--remote-debugging-port=" + (systemPort == null ? DataFactory.getNumAleatorio(9200, 9999) : systemPort));
		op.addArguments("--no-sandbox");
		op.addArguments("--disable-dev-shm-usage");
		op.setExperimentalOption("w3c", true);
		op.setAcceptInsecureCerts(Boolean.parseBoolean(PROPS.getProperty("opera.certificados", "false")));
		op.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.ACCEPT);
		op.addArguments("disable-features=DownloadBubble,DownloadBubbleV2");
		op.setCapability("se:downloadsEnabled", true);
		op.addArguments(StringUtils.isNotEmpty(customProperties) && customProperties.contains("headless") ? customProperties : "--headless=new");  
				
		DriverManagerFactory.setCustomCapabilities(op);
		
		if (local) {
			 return new ChromeDriver(new ChromeDriverService.Builder().usingDriverExecutable(new File(Diretorios.getPathArquivo("operadriver.exe"))).build(), op);
			 
		}else{
			try {
				url = URI.create(PROPS.getProperty("node.url.remote")).toURL();
				return new RemoteWebDriver(url, op);
			} catch (NullPointerException nullEx) {
				throw new AutomacaoBusinessException(StringUtils.join("Propriedade definida incorretamente 'node.url.remote': ", PROPS.getProperty("node.url.remote" , "NULL"), "\n\tVerifique o arquivo de configuração: 'config.properties'"));
				
			} catch (SessionNotCreatedException sessionEx) {
				throw new AutomacaoBusinessException("Falha ao tentar abrir sessão no WebDriver: " + op.getBrowserName().toUpperCase() + "\nVerifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1"), sessionEx.getCause());
				
			} catch (Exception ex) {
				throw new AutomacaoBusinessException("Falha catastrófica ao tentar iniciar os testes remotamente.\n Verifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1") + " e os arquivos de configuração do seu projeto", ex.getCause());
			}
		}
	}
}