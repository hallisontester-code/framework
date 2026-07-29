package manager.driver;

import java.net.URI;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Optional;

import exception.AutomacaoBusinessException;

public class DriverManagerChrome extends DriverManager{

	@Override
	protected WebDriver createDriver(boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional PageLoadStrategy pageLoadStrategy) throws Exception {
	
		ChromeOptions chOptions = new ChromeOptions();
		chOptions.setPageLoadStrategy(loadStrategy);
		chOptions.addArguments("--test-type");
		chOptions.addArguments("--lang=pt-br");
		chOptions.addArguments("--allow-running-insecure-content");		
        chOptions.addArguments("--disable-gpu");
        chOptions.addArguments("--disable-web-security");
        chOptions.addArguments("--start-maximized");
        chOptions.addArguments("--allow-insecure-localhost");
        chOptions.addArguments("--remote-allow-origins=*");
        chOptions.setEnableDownloads(true);
        chOptions.setAcceptInsecureCerts(Boolean.parseBoolean(PROPS.getProperty("chrome.certificados", "false")));
        chOptions.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.ACCEPT);
        chOptions.addArguments("disable-features=DownloadBubble,DownloadBubbleV2");
        chOptions.setCapability("se:downloadsEnabled", true);
        chOptions.addArguments(StringUtils.isNotEmpty(customProperties) && customProperties.contains("headless") ? customProperties : "--headless=new");
        
        DriverManagerFactory.setCustomCapabilities(chOptions);
        
		if(local) {
			return new ChromeDriver(chOptions);

		}else{
			if(Boolean.parseBoolean(PROPS.getProperty("enableProxy", "true"))){
		    	  chOptions.setProxy(proxy);
		       }
			try {
				url = URI.create(PROPS.getProperty("node.url.remote")).toURL();
				return new RemoteWebDriver(url, chOptions);
			} catch (NullPointerException nullEx) {
				throw new AutomacaoBusinessException(StringUtils.join("Propriedade definida incorretamente 'node.url.remote': ", PROPS.getProperty("node.url.remote" , "NULL"), "\n\tVerifique o arquivo de configuração: 'config.properties'"));
				
			} catch (SessionNotCreatedException sessionEx) {
				throw new AutomacaoBusinessException("Falha ao tentar abrir sessão no WebDriver: " + chOptions.getBrowserName().toUpperCase() + "\nVerifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1"), sessionEx.getCause());
				
			} catch (Exception ex) {
				throw new AutomacaoBusinessException("Falha catastrófica ao tentar iniciar os testes remotamente.\n Verifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1") + " e os arquivos de configuração do seu projeto", ex.getCause());
			}
		}
	}
}

