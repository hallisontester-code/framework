package manager.driver;

import java.net.URI;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Optional;

import exception.AutomacaoBusinessException;

public class DriverManagerEdge extends DriverManager{

	@Override
	protected WebDriver createDriver(boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional PageLoadStrategy pageLoadStrategy) throws Exception {
		
		EdgeOptions edgeOptions = new EdgeOptions();
		edgeOptions.setPageLoadStrategy(loadStrategy);
		edgeOptions.addArguments("--test-type");
		edgeOptions.addArguments("--lang=pt-br");
		edgeOptions.addArguments("--allow-running-insecure-content");		
        edgeOptions.addArguments("--disable-gpu");
        edgeOptions.addArguments("--disable-web-security");
        edgeOptions.addArguments("--start-maximized");
        edgeOptions.addArguments("--allow-insecure-localhost");
        edgeOptions.addArguments("--remote-allow-origins=*");
        edgeOptions.setAcceptInsecureCerts(Boolean.parseBoolean(PROPS.getProperty("edge.certificados", "false")));
        edgeOptions.addArguments("disable-features=DownloadBubble,DownloadBubbleV2");
        edgeOptions.setEnableDownloads(true);
        edgeOptions.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.ACCEPT);
		edgeOptions.addArguments(StringUtils.isNotEmpty(customProperties) && customProperties.contains("headless") ? customProperties : "--headless=new");
		
		DriverManagerFactory.setCustomCapabilities(edgeOptions);
		
		if (local) {
			return new EdgeDriver(edgeOptions);
		}else{		
			if(Boolean.parseBoolean(PROPS.getProperty("enableProxy", "true"))){
				edgeOptions.setProxy(proxy);
		       }
			try {
				url = URI.create(PROPS.getProperty("node.url.remote")).toURL();
				return new RemoteWebDriver(url, edgeOptions);
			} catch (NullPointerException nullEx) {
				throw new AutomacaoBusinessException(StringUtils.join("Propriedade definida incorretamente 'node.url.remote': ", PROPS.getProperty("node.url.remote" , "NULL"), "\n\tVerifique o arquivo de configuração: 'config.properties'"));
				
			} catch (SessionNotCreatedException sessionEx) {
				throw new AutomacaoBusinessException("Falha ao tentar abrir sessão no WebDriver: " + edgeOptions.getBrowserName().toUpperCase() + "\nVerifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1"), sessionEx.getCause());
				
			} catch (Exception ex) {
				throw new AutomacaoBusinessException("Falha catastrófica ao tentar iniciar os testes remotamente.\n Verifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1") + " e os arquivos de configuração do seu projeto", ex.getCause());
			}
		}
	}
}