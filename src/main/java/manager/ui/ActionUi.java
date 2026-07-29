package manager.ui;

import static io.qameta.allure.Allure.step;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.function.Function;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.google.common.collect.ImmutableMap;

import asserts.CheckPoint;
import exception.AutomacaoBusinessException;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.clipboard.HasClipboard;
import io.qameta.allure.Allure;
import manager.db.DriverFactoryJDBC;
import reporter.ReportListener;
import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;
import uteis.Await;
import uteis.Datapool;
import uteis.Log;

/**
 * Classe com metodos comuns de interacoes nas plataformas web e mobile e
 * definicao de metodos a serem implementados nos projetos
 */
public abstract class ActionUi extends CheckPoint{

	protected static ThreadLocal<WebDriver> threadDriver = new ThreadLocal<WebDriver>();
	
	protected abstract void aguardarLoadSistema();

	protected abstract void acessaMenu(Enum<?> menu);

	/**
	 * Metodo para obter dados de planilhas
	 */
	public String[][] obterDadosPlanilha(String plan) {
		return new Datapool(plan).retornaDadosPlanilha();
	}
	
	public ActionUi wait(Callable<Boolean> condition) {
		new Await().wait(condition);
		return this;
	}
	
	/**
	 * Click no elemento
	 * 
	 * @param elemento
	 */
	public void click(WebElement elemento) {
		anexaDescricao("Realizando clique no elemento: " + getReferenceNameElement(elemento));
		try {
			aguardaElemento(elemento).click();
		} catch (Exception e) {
			new Actions(getDriver()).click(aguardaElemento(elemento)).perform();
		}
	}

	/**
	 * Preenche campo com sendKeys
	 * 
	 * @param elemento
	 * @param valor
	 */
	public void preencheCampo(WebElement elemento, Object valor) {
		anexaDescricao("Preenchendo campo: " + getReferenceNameElement(elemento) + " com o valor: " + valor);
		try {
			aguardaElemento(elemento).sendKeys((String) valor);
		} catch (Exception e) {
			new Actions(getDriver()).sendKeys(aguardaElemento(elemento), (String) valor).perform();
		}
	}

	/**
	 * Preenche o campo com Actions
	 * 
	 * @param elemento
	 * @param valor
	 */
	public void preencheCampoAction(WebElement elemento, Object valor) {
		anexaDescricao("Preenchendo campo: " + getReferenceNameElement(elemento) + " com o valor: " + valor);
		click(elemento);
		new Actions(getDriver()).sendKeys((String) valor).perform();
	}

	/**
	 * Metodo para preencher mais de um campo simultaneamente passando uma lista de
	 * objetos e de elementos.
	 * 
	 * @param elementos
	 * @param valor
	 */
	public void prencheFormulario(List<WebElement> elementos, List<Object> valor) {
		for (int i = 0; i < elementos.size(); i++) {
			preencheCampo(elementos.get(i), valor.get(i));
			elementos.get(i).sendKeys(Keys.ESCAPE);
		}
	}

	/**
	 * Limpa o campo
	 * 
	 * @param elemento
	 */
	public void limpaCampo(WebElement elemento) {
		anexaDescricao("Limpando campo: " + getReferenceNameElement(elemento));
		aguardaElemento(elemento).clear();
	}

	/**
	 * 
	 * @param text
	 * @return texto sem caracteres invisiveis
	 */
	public String obterTextoElementoSemCaractereInvisivel(String text) {
		Pattern INVISIBLE_CHAR_PATTERN = Pattern.compile("[^()=+\\-:.\\p{L}\\p{N}\\s]", Pattern.MULTILINE);
        if (text == null || text.isEmpty()) 
            return text;        	
        return INVISIBLE_CHAR_PATTERN.matcher(text).replaceAll("").trim();
	}

	/**
	 * Retorna ultimo elemento de lista
	 * @param list
	 * @return
	 */
	public WebElement obterUltimoElementoLista(List<WebElement> list) {
		return list.stream().reduce((first, second) -> second).get();
	}

	/**
	 * Scroll na tela ate localizar o elemento
	 * 
	 * @param elemento
	 */
	public WebElement scrollTo(WebElement elemento) {
		return executeJavaScript(elemento, "scrollIntoView(true);");		
	}

	/**
	 * Define descricao no report
	 * 
	 * @param descricao
	 */
	public void anexaDescricao(Object descricao) {
		try {
			if (Arrays.asList("android", "ios", "appium").stream()
					.anyMatch((getDriver().toString().toLowerCase()::contains)))
				Log.info(getDeviceName() + (String) descricao);
			else
				Log.info((String) descricao);
		} catch (Exception e) {
			Log.info((String) descricao);
		}
		ReportListener.setSteps((String) descricao);
	}

	public String getDeviceName() {
		return ((AppiumDriver) getDriver()).getCapabilities().getCapability("appium:deviceName") + " >> ";
	}

	/**
	 * Define evidencias no report
	 * 
	 * @param casoDeTeste
	 */
	public void anexaEvidencia(Object casoDeTeste) {
		step(step ->{
			step.name("EVIDÊNCIA: " + casoDeTeste);
			Allure.addAttachment((String) casoDeTeste,
					new ByteArrayInputStream(((TakesScreenshot) getDriver()).getScreenshotAs(OutputType.BYTES)));
		});
	}

	/**
	 * Define evidencias no report baseando em um elemento
	 * 
	 * @param casoDeTeste
	 */
	public void anexaEvidenciaElement(WebElement element, Object casoDeTeste) {
		step(step ->{
			step.name("EVIDÊNCIA: " + casoDeTeste);
			Allure.addAttachment((String) casoDeTeste, new ByteArrayInputStream(element.getScreenshotAs(OutputType.BYTES)));
		});
	}

	/**
	 * Define captura a evidencia da pagina completa percorrendo a barra de rolagem
	 * 
	 * @param casoDeTeste
	 */
	public void anexaEvidenciaFullPage(Object casoDeTeste) {
		step(step ->{
			step.name("EVIDÊNCIA: " + casoDeTeste);
			ByteArrayOutputStream bos = new ByteArrayOutputStream();
			try {
				ImageIO.write(new AShot().shootingStrategy(ShootingStrategies.viewportPasting(1000))
						.takeScreenshot(getDriver()).getImage(), "png", bos);
				Allure.addAttachment((String) casoDeTeste, new ByteArrayInputStream(bos.toByteArray()));
			} catch (Exception ex) {
				Log.info("Falha ao obter screenshot: " + ex.getMessage());
			}
		});
	}

	/**
	 * Anexa EVIDEŠNCIA com a mensagem do Alert
	 * 
	 * @param casoDeTeste
	 */
	public void anexaEvidenciaAlert(Object casoDeTeste) {
		step(step ->{
			step.name("EVIDÊNCIA: " + casoDeTeste);
			Allure.addAttachment((String) casoDeTeste, getDriver().switchTo().alert().getText());
		});
	}

	/**
	 * Aguarda ate que o WebElement especificado se torne visivel ou disponivel para interacao.
	 * 
	 * @param element O WebElement a ser monitorado.
	 * @param time tempo limite em segundos antes de parar de aguardar, definido por padrao no CrossBrowser.
	 * @return  WebElement se a condicao for atendida antes do tempo limite.
	 */
	public WebElement aguardaElemento(WebElement element, int... time) {
		Log.info("Aguardando elemento: " + getReferenceNameElement(element));
		aguardaElemento(ExpectedConditions.and(
				 ExpectedConditions.visibilityOf(element),
				 ExpectedConditions.elementToBeClickable(element)), time);
		return element;
	}

	/**
	 * Aguarda ate que a condicao esperada para um WebElement seja atendida.
	 * 
	 * @param expect - condicao esperada do WebElement, que sera avaliada.
	 * @param time tempo limite em segundos antes de parar de aguardar, definido por padrao no CrossBrowser.
	 * @return 
	 * @return 
	 * @return  WebElement se a condicao for atendida antes do tempo limite.
	 */
	public WebElement aguardaElemento(ExpectedCondition<WebElement> expect, int... time) {
		Log.info("Verificando condicao esperada: " + expect);
		aguardaElemento((ExpectedConditions.and(expect)), time);		
		return expect.apply(getDriver());
	}

	/**
	 * Aguarda ate que o elemento especificado se torne invisivel no DOM.
	 * 
	 * @param  WebElement que sera monitorado para verificar sua invisibilidade.
	 * @param time tempo limite em segundos antes de parar de aguardar, definido por padrao no CrossBrowser.
	 * @return 
	 */
	public void aguardaElementoSumir(WebElement element, int... time) {
		Log.info("Aguardando elemento sumir: " + getReferenceNameElement(element));
		aguardaElemento(ExpectedConditions.and(ExpectedConditions.invisibilityOf(element)), time);	
	}

	/**
	 * Aguarda ate que uma condicao esperada para um elemento seja atendida utilizando uma funcao
	 * 
	 * @param expect - funcao que define a condicao a ser verificada, tem que ser diferente de ExpectedCondition<'WebElement'>
	 * @param time tempo limite em segundos antes de parar de aguardar, definido por padrao no CrossBrowser.
	 * @return 
	 * @return  true se a condicao for atendida antes do tempo limite, false caso contrario.
	 */
	public void aguardaElemento(Function<WebDriver, ?> expect, int... time) {
		if (!new Await().wait(() -> {
			try {
				Object expectFunction = expect.apply(getDriver());
				return  (expectFunction instanceof List)  ? !((List<?>) expectFunction).isEmpty() 
														  : Boolean.parseBoolean(expectFunction.toString());
			} catch (Exception e) {	
				return false;
			}
		}, time)) {
			throw new AutomacaoBusinessException("Tempo de Espera Excedido: " + expect);
		}
	}

	/**
	 * Retorna elemento filho em um lista de WebElements, conforme texto informado
	 * @param list
	 * @param subLocator
	 * @param option - Quando nao for usar 'option', informar Optional.empty()" 
	 * @see Exemplo: selecionaElement(list, By.ByCssSelector.cssSelector(value), Optional.empty());

	 * @return
	 */
	 
	public WebElement selecionaElement(List<WebElement> list, By subLocator, String ... option) {	
		wait(() -> list.stream().count() > 0);
		return(option.length > 0				
				? selecionaElement(list, option[0]).findElement(subLocator)
				: list.stream().map(e -> e.findElement(subLocator)).findFirst().get());
	}
	
	/**
	 * Retorna elemento em lista de WebElements conforme texto informado
	 * @param list
	 * @param value
	 * @return
	 */
	public WebElement selecionaElement(List<WebElement> list, String value) {
		anexaDescricao("Buscando WebElement em lista pelo texto: " + value);
		wait(() -> list.stream().anyMatch(e -> e.getText().contains(value)));
		return list.stream().filter(e -> 
			e.getText().contains(value))
				.findFirst().get();		
	}
	
	/**
	 * Retorna linha que contenha valor pesquisado, percorrendo todas as paginas
	 * @param lines
	 * @param next
	 * @param value
	 * @return 
	 * @return
	 */
	public WebElement selecionaLinePaginacao(List<WebElement> lines, WebElement next, String value) {
		anexaDescricao("Buscando elemento. Texto: " + value);
		Optional<WebElement> line;
		try {
			do {
				aguardaElemento(ExpectedConditions.visibilityOfAllElements(lines));
				line = lines.stream().filter(e -> e.getText().contains(value)).findFirst();
			} while (line.isEmpty() && !checkNext(next));
			return line.get();
		} catch (Exception e2) {
			throw new AutomacaoBusinessException(
    				"Linha não localizada com texto: '" + value + "'");
		}				
	}				

	private boolean checkNext(WebElement next) {
		String classAttribute = next.getDomAttribute("class");		
		boolean check = "not-allowed".equalsIgnoreCase(next.getCssValue("cursor")) 
				|| "true".equalsIgnoreCase(next.getDomAttribute("aria-disabled"))
					|| (classAttribute != null && (classAttribute.contains("disabled")));
		try {
			if(!check) {
				next.click();				
				return false;
			}
		} catch (Exception e) {
			return false;
		}
		return check;
	}
	
	/**
	 * Retorn o elemento buscando na lista de paginas
	 * @param lines
	 * @param next
	 * @param value
	 * @param elementBy
	 * @return
	 */
	public WebElement selecionaElementPaginacao(List<WebElement> lines, WebElement next, String value, By element) {
		return selecionaLinePaginacao(lines, next, value).findElement(element);
	}
	
	/**
	 * Retorn o elemento buscando na lista de paginas
	 * @param lines
	 * @param next
	 * @param value
	 * @param webElement
	 * @return
	 */
	public WebElement selecionaElementPaginacao(List<WebElement> lines, WebElement next, String value, WebElement element) {
		return selecionaLinePaginacao(lines, next, value).findElement(new ExtractorElementName().getLocatorByObject(element));
	}
	
	/**
	 * Executa javascript
	 * 
	 * @param elemento
	 * @param script
	 */
	public WebElement executeJavaScript(WebElement elemento, Object script) {
		anexaDescricao("Executando script: " + script + " no elemento: " + getReferenceNameElement(elemento));
		((JavascriptExecutor) getDriver()).executeScript("arguments[0]." + script + ";", aguardaElemento(elemento));
		return elemento;
	}

	/**
	 * Executa JavaScript
	 * 
	 * @param script
	 */
	public void executeJavaScript(String script) {
		anexaDescricao("Executando script: " + script);
		((JavascriptExecutor) getDriver()).executeScript(script + ";");
	}

	/**
	 * Executa JavaSript recebendo um map
	 * 
	 * @param script
	 * @param map
	 */

	public void executeJavaScript(String script, ImmutableMap<?, ?> map) {
		((JavascriptExecutor) getDriver()).executeScript(script, map);
	}
    
	/**
	 * Evidenciar o elemento na tela
	 * @param element
	 */
	public WebElement markElement(WebElement element) {
		executeJavaScript(element, "style.border='2px solid red'");
		return element;
	}
	
	/**
	 * Metodo para copiar para o clipboard um dado de uma variavel (datapool).
	 * 
	 * @param dado
	 */
	public void copiarTxtVariavel(String dado) {
		((HasClipboard) getDriver()).setClipboardText(dado);
	}

	/**
	 * @return the driver
	 */
	public static WebDriver getDriver() {
		return ActionUi.threadDriver.get();
	}

	/**
	 * Define o driver
	 * 
	 * @param driver
	 */
	public static void setDriver(ThreadLocal<WebDriver> driver) {
		ActionUi.threadDriver = driver;
	}

	 /**
	 * Metodo insert
	 * 
	 * @param dados
	 * @see
	 * 
	 *      <pre>
	 * Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticacao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticacao usuario e senha serao extraidos do arquivo config.properties.
	 *      </pre>
	 */
	public void insert(String... dados) {
		new DriverFactoryJDBC().insert(dados);
	}

	/**
	 * Metodo delete
	 * 
	 * @param dados
	 * @see
	 * 
	 *      <pre>
	 * Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticacao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticacao usuario e senha serao extraidos do arquivo config.properties.
	 *      </pre>
	 */
	public void delete(String... dados) {
		new DriverFactoryJDBC().delete(dados);
	}

	/**
	 * Metodo update
	 * 
	 * @param dados
	 * @see
	 * 
	 *      <pre>
	 * Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticacao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticacao usuario e senha serao extraidos do arquivo config.properties.
	 *      </pre>
	 */
	public void update(String... dados) {
		new DriverFactoryJDBC().update(dados);
	}

	/**
	 * Metodo select com retorno ArrayList<String>
	 * 
	 * @param dados
	 * @see
	 * 
	 *      <pre>
	 * Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticacao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticacao usuario e senha serao extraidos do arquivo config.properties.
	 *      </pre>
	 */
	public ArrayList<String> select(String... dados) {
		return new DriverFactoryJDBC().select(dados);
	}

	/**
	 * Metodo select com retorno String (concatenando o resultado com ;)
	 * 
	 * @param dados
	 * @see
	 * 
	 *      <pre>
	 * Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticacao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticacao usuario e senha serao extraidos do arquivo config.properties.
	 *      </pre>
	 */
	public String selectResultConcatenate(String... dados) {
		return new DriverFactoryJDBC().selectResultConcatenate(dados);
	}

	/**
	 * metodo para concanetar um array de strings.
	 * 
	 * @param array
	 * @return
	 */
	public String concatenate(ArrayList<String> array) {
		StringBuilder sb = new StringBuilder();

		array.forEach(s -> {
			sb.append(s + ";");
		});
		return sb.substring(0, sb.length() - 1);
	}

}
