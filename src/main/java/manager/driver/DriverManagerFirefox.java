package manager.driver;

import java.net.URI;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Optional;

import exception.AutomacaoBusinessException;

public class DriverManagerFirefox extends DriverManager{

	@Override
	protected WebDriver createDriver(boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional PageLoadStrategy pageLoadStrategy) throws Exception {

		FirefoxOptions fireOptions = new FirefoxOptions();
		fireOptions.setPageLoadStrategy(loadStrategy);
		fireOptions.addArguments("--ignore-certificate-errors");
		fireOptions.addPreference("intl.accept_languages", "pt-br");
		fireOptions.addPreference("privacy.clearsitedata.cache.enabled", true);
		fireOptions.addPreference("privacy.clearOnShutdown.cache", true);
		fireOptions.addPreference("privacy.clearOnShutdown.sessions", true);
		fireOptions.addPreference("privacy.clearOnShutdown.formdata", true);
		fireOptions.addPreference("privacy.clearOnShutdown.siteSettings", true);
		fireOptions.addPreference("privacy.clearOnShutdown.history", true);
		fireOptions.addPreference("privacy.clearOnShutdown.cookies", true);
		fireOptions.addPreference("browser.download.folderList", 2);
		fireOptions.addPreference("browser.download.manager.showWhenStarting", false);
		fireOptions.addPreference("browser.helperApps.neverAsk.saveToDisk", "application/x-gzip");
		fireOptions.setAcceptInsecureCerts(Boolean.parseBoolean(PROPS.getProperty("firefox.certificados", "true")));
		fireOptions.addArguments(StringUtils.isNotEmpty(customProperties) && customProperties.contains("headless") ? customProperties : "-headless");
		fireOptions.setEnableDownloads(true);
		
		DriverManagerFactory.setCustomCapabilities(fireOptions);
		
		if (local) {
			return new FirefoxDriver(fireOptions);

		}else {
			/**
			 * Proxy validation removida conforme issue do Mozila 
			 * @see https://bugzilla.mozilla.org/show_bug.cgi?id=1395886
			 */
			
//			if(Boolean.parseBoolean(PROPS.getProperty("enableProxy", "true"))){
//				fireOptions.setProxy(proxy);
//				fireOptions.setCapability(CapabilityType.PROXY, proxy);
				
//				fireOptions.addPreference("proxyHttp", PROPS.getProperty("proxyHttp", "http://proxycorporativo.sicoob.com.br:80"));
//				fireOptions.addPreference("proxyType", "manual");
//				fireOptions.addPreference("noProxy", "127.0.0.1;localhost;*.sicoob.com.br;*.bancoob.br;*.homologacao.com.br;*.sisbr.coop.br");

//				FirefoxProfile profile = new FirefoxProfile();
//			    profile.setPreference("network.proxy.type", 1);
//			    profile.setPreference("network.proxy.socks", PROPS.getProperty("proxyHttp", "proxycorporativo.sicoob.com.br"));
//			    profile.setPreference("network.proxy.http", PROPS.getProperty("proxyHttp", "proxycorporativo.sicoob.com.br"));
//			    profile.setPreference("network.proxy.no_proxies_on", "127.0.0.1;localhost;*.sicoob.com.br;*.bancoob.br;*.homologacao.com.br;*.sisbr.coop.br");
//			    profile.setPreference("network.proxy.socks_port", 80);
//			    fireOptions.addPreference("proxy", PROPS.getProperty("proxyHttp", "http://proxycorporativo.sicoob.com.br:80"));
//				fireOptions.setProfile(profile);
//		       }
			try {
				url = URI.create(PROPS.getProperty("node.url.remote")).toURL();
				return new RemoteWebDriver(url, fireOptions);
			} catch (NullPointerException nullEx) {
				throw new AutomacaoBusinessException(StringUtils.join("Propriedade definida incorretamente 'node.url.remote': ", PROPS.getProperty("node.url.remote" , "NULL"), "\n\tVerifique o arquivo de configuração: 'config.properties'"));
				
			} catch (SessionNotCreatedException sessionEx) {
				throw new AutomacaoBusinessException("Falha ao tentar abrir sessão no WebDriver: " + fireOptions.getBrowserName().toUpperCase() + "\nVerifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1"), sessionEx.getCause());
				
			} catch (Exception ex) {
				throw new AutomacaoBusinessException("Falha catastrófica ao tentar iniciar os testes remotamente.\n Verifique a disponibilidade do Grid: " + url.toString().replaceAll("^(https?://[^/]+).*", "$1") + " e os arquivos de configuração do seu projeto", ex.getCause());
			}
		}

	}
}
