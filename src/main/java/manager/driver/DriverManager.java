package manager.driver;

import java.net.URL;
import java.util.Properties;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.Proxy;
import org.openqa.selenium.Proxy.ProxyType;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Optional;

import asserts.CheckPoint;


public abstract class DriverManager {
	protected abstract WebDriver createDriver(boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional PageLoadStrategy pageLoadStrategy) throws Exception;
	public static Properties PROPS = CheckPoint.PROPS;
	protected PageLoadStrategy loadStrategy;
	public Proxy proxy = new Proxy();
	public URL url;

	public WebDriver buildDriver(boolean local, @Optional String udid, @Optional String systemPort, @Optional String customProperties, @Optional String customCapabilities, @Optional String pageLoadStrategy) throws Exception {
		loadStrategy = pageLoadStrategy != null ? PageLoadStrategy.fromString(pageLoadStrategy.toLowerCase()) : PageLoadStrategy.NORMAL;
		setProxy();
	    return createDriver(local, udid, systemPort, customProperties, customCapabilities, loadStrategy);
	}
	
	private void setProxy() {
		proxy.setProxyType(ProxyType.MANUAL);
		proxy.setHttpProxy(PROPS.getProperty("proxyHttp", "http://proxycorporativo.sicoob.com.br:80"));
		proxy.setNoProxy("127.0.0.1;localhost;*.sicoob.com.br;*.bancoob.br;*.homologacao.com.br;*.sisbr.coop.br");
	}
}


