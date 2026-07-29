package manager.ui;


import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.HasDownloads;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import exception.AutomacaoBusinessException;
import io.restassured.http.Cookies;
import manager.driver.DriverManagerFactory;
import reporter.ReportListener;
import uteis.Await;
import uteis.Diretorios;
import uteis.FileUtil;
import uteis.Log;
import uteis.RHSSO;
import uteis.Token;

/**
 * Classe disponibilizar metodos especificos para interagir com elementos web
 */
public abstract class Web extends ActionUi {
	
	 Boolean check = false;
	 URI URLRHSSO ;
	 /**
	 * Metodo para simular teclas do teclado fisico
	 * @param keys
	 */
	public void acoesTeclado(Keys... keys) {
		for (Keys key : keys) {
			anexaDescricao("Interagindo com a tecla: " + key.name());
			new Actions(getDriver()).sendKeys(key).build().perform();
		}
	}
	
	/**
	 * Metodo para simular teclas do teclado fisico combinadas simultaneamente
	 * @param Keys.chord
	 * @see
	 * Exemplo: <br>acoesTeclado(Keys.chord(Keys.CONTROL, "a"));
	 */
	public void acoesTeclado(String charSequence) {
		anexaDescricao("Interagindo com a(s) tecla(s): " + charSequence);
		new Actions(getDriver()).sendKeys(charSequence).build().perform();
	}

	/**
	 * Metodo para simular o movimento do mouse ato o elemento informado
	 * @param elemento WebElement
	 */
	public WebElement mouseMoveTo(WebElement element) {
		new Actions(getDriver()).moveToElement(aguardaElemento(element)).perform();
		return element;
	}
	
	/**
	 * Metodo para simular o click continuo para obter focus
	 * @param elemento WebElement
	 */
	public WebElement mouseMoveToFocus(WebElement element) {
		new Actions(getDriver()).moveToElement(aguardaElemento(element)).click().perform();
		return element;
	}
		
	/**
	 * Metodo para deslizar a tela
	 * Usar SOMENTE para objetos WEB
	 * @param object
	 * @return 
	 */
	public WebElement scrollElementoWeb(WebElement element) {
		anexaDescricao("Executando Scroll >> Elemento: " + getReferenceNameElement(element));
		try {
			aguardaElemento(ExpectedConditions.attributeToBeNotEmpty(element, "innerHTML"));
			new Actions(getDriver()).scrollToElement(element).perform();
		} catch (Exception e) {
			try {
				int x = element.getLocation().getX();
				int y = element.getLocation().getY();
				((JavascriptExecutor) getDriver()).executeScript("window.scrollBy(" + x + "," + y + ");");
			} catch (Exception f) {
				((JavascriptExecutor) getDriver()).executeScript("arguments[0].scrollIntoView(true);" + ";", aguardaElemento(element));
			}
		} 
		return element;		
	}

	/**
	 * Metodo para simular o o clique duplo no elemento informado
	 * @param elemento WebElement
	 */
	public WebElement doubleClick(WebElement element) {
		new Actions(getDriver()).doubleClick(aguardaElemento(element)).perform();
		return element;
	}

	/**
	 * Metodo para alterar para uma tab do navegador conforme o index.
	 * @param index int - numero da tab
	 */
	public void switchTab(int index) {
		anexaDescricao("Mudando para a tab: " + index + " do navegador");
		getDriver().switchTo().window(new ArrayList<String>(getDriver().getWindowHandles()).get(index));
	}

	/**
	 * Metodo para alterar para uma tab do navegador conforme o nome.
	 * @param String nameOrHandle - nome da tab
	 */
	public void switchTab(String nameOrHandle) {
		anexaDescricao("Mudando para a tab: " + nameOrHandle + " do navegador");
		getDriver().switchTo().window(nameOrHandle);
	}

	/**
	 * Metodo para fechar a tab atual e retornar para tab anterior. Exemplo: index
	 * -1;
	 * @param index int - numero da tab
	 */
	public void closeTab(int index) {
		switchTab(index);
		getDriver().close();
		switchTab(index - 1);
	}

	/**
	 * Metodo para fechar a tab pelo "Handle"
	 * @param String nameOrHandle
	 */
	public void closeTab(String nameOrHandle) {
		anexaDescricao("Fechando a tab: " + nameOrHandle + " do navegador");
		getDriver().switchTo().window(nameOrHandle).close();
	}

	/**
	 * Metodo para clicar atraves de javascript utilizando o motor do navegador
	 * @param elemento
	 */
	protected void clickJs(WebElement elemento) {
		executeJavaScript(aguardaElemento(elemento), "click()");
	}	
	
	/**
	 * Buscar em lista e clicar em elemento com o texto informado
	 * @param list
	 * @param text
	 */
	public void clickAtText(List<WebElement> list, String text) {
		click(list.stream()
		        .filter(el -> el.getText().contains(text))
		        .findFirst()
		        .orElseThrow(() -> new AutomacaoBusinessException("Opção '" + text + "' não encontrada na lista!")));
	}


	/**
	 * Metodo para limpar o valor de um campo atraves de javascript utilizando o
	 * motor do navegador
	 * @param elemento
	 */
	public void limpaCampoScript(WebElement elemento) {
		executeJavaScript(aguardaElemento(elemento), "value=''");
	}
	
	/**
	 * Metodo para preencher o valor de um campo atraves de javascript 
	 * @param elemento
	 * @param value
	 */
	public void preencheCampoJS(WebElement elemento, String value) {
		executeJavaScript(aguardaElemento(elemento), "value='"+ value + "'");
	}
	
	/**
	 * Metodo para preencher o valor de um campo e em seguida com TAB 
	 * @param elemento
	 * @param value
	 */
	public void preencheCampo_TAB(WebElement elemento, String value) {
		preencheCampo(elemento, value);
		acoesTeclado(Keys.TAB);
	}

	/**
	 * Aciona checkBox
	 * @param checkBox
	 * @param status
	 */
	public void checkElement(WebElement checkBox, boolean status) {
		wait(()-> checkBox.getDomProperty("isConnected").contentEquals("true"));
		if((checkBox.isSelected() 
				!= status)) {
			checkBox.click();
		}	
	}

	/**
	 * Aciona checkBox filtrando pelo filho
	 * @param element
	 * @param status
	 * @param by - Exemplo: ByCssSelector.cssSelector("input")
	 */
	public void checkElement(WebElement element, boolean status, By by) {
		aguardaElemento(element);
		anexaDescricao((status ? "Marcando" : "Desmarcando") + " CheckBox "   + getReferenceNameElement(element));
		if((element.findElement(by).isSelected()
				!= status)) {
			element.click();
		}	
	}
	
	
	/**
	 * Seleciona option em lista de WebElements
	 * @param elements
	 * @param by
	 * @param options
	 */
	public void selecionaOptions(List<WebElement> elements, By by, String option) {	
		aguardaElemento(ExpectedConditions.visibilityOfAllElements(elements));
		anexaDescricao("Selecionando: " + option  + " no campo: " + getReferenceNameElement(elements.get(0)));
		wait(() -> elements.stream().anyMatch(e -> e.getText().contains(option.toString())));
		
		elements.stream()
			.filter(element -> 
				element.getText().equals(option)
				)
			.filter(element -> !element.findElement(by).isSelected())
			.forEach(element -> element.findElement(by).click());
		}
	
	/**
	 * Seleciona lista de opcoes em lista de WebElements
	 * @param elements
	 * @param by
	 * @param options
	 */
	public void selecionaOptions(List<WebElement> elements, By by, List<Object> options) {	
		aguardaElemento(ExpectedConditions.visibilityOfAllElements(elements));
		anexaDescricao("Selecionando: " + options  + " no campo: " + getReferenceNameElement(elements.get(0)));
		wait(() -> elements.stream().anyMatch(e -> e.getText().contains(options.get(0).toString())));
		elements.stream()
			.filter(element -> 	options.stream()
					.map(Object::toString)              
					.anyMatch(element.getText()::equals))
			.filter(element -> !element.findElement(by).isSelected())
		    .forEach(WebElement::click);

		}
	
	/**
	 * Seleciona lista de opcoes em lista de WebElements
	 * Usado quando o elemento interavel nao reflete o status checked
	 * 
	 * @param elements
	 * @param byIsSelected
	 * @param byFind
	 * @param options
	 */
	public void selecionaOptions(List<WebElement> elements, By byIsSelected, By byClicable, List<Object> options) {	
		aguardaElemento(ExpectedConditions.visibilityOfAllElements(elements));
		anexaDescricao("Selecionando: " + options  + " no campo: " + getReferenceNameElement(elements.get(0)));
		wait(() -> elements.stream().anyMatch(e -> 
			e.getText().contains(options.get(0).toString())));	
		
		elements.stream()
			.filter(element -> 	options.stream()
					.map(Object::toString)              
					.anyMatch(element.getText()::equals))
			.filter(element -> !element.findElement(byIsSelected).isSelected())
			.map(element -> element.findElement(byClicable))                       
		    .forEach(WebElement::click);
	}
	
	/**
	 * Seleciona um item de uma Combobox
	 * @param elemento Webelement
	 * @return Select
	 */
	private Select selecionaComboBox(WebElement elemento) {
		try {
			return new Select(elemento);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Problema ao realizar selecao no combobox: " + elemento, e);
		}
	}

	/**
	 * Selecionar um item no combo pelo texto.
	 * @param elemento
	 * @param texto
	 * @return void
	 * @exception Exception
	 *
	 * */
	public void selectByVisibleText(WebElement elemento, Object texto) {
		anexaDescricao("Selecionando o valor: " + texto + " do comboBox: " + getReferenceNameElement(aguardaElemento(elemento)));
		selecionaComboBox(elemento)
			.selectByVisibleText((String)texto);
	}
	
	/**
	 * Selecionar um item no combo pelo valor.
	 * @param elemento
	 * @param texto
	 * @return void
	 * @exception Exception
	 *
	 * */
	public void selectByValue(WebElement elemento, Object texto) {
		anexaDescricao("Selecionando o valor: " + texto + " do comboBox: " + getReferenceNameElement(aguardaElemento(elemento)));
		selecionaComboBox(elemento)
			.selectByValue((String)texto);
	}
	
	/**
	 * Selecionar um item no combo pelo index.
	 * @param elemento
	 * @param index
	 * @return void
	 * @exception Exception
	 *
	 * */
	public void selectByIndex(WebElement elemento, Object index) {
		anexaDescricao("Selecionando o indice: " + index + " do comboBox: " + getReferenceNameElement(aguardaElemento(elemento)));
		selecionaComboBox(elemento)
			.selectByIndex((int) index);
	}
	
	/**
	 * Seleciona combobox pelo valor
	 * @param elemento
	 * @param texto
	 */
	public void selecionaComboByVisibleText(WebElement elemento, Object texto) {
		selecionaComboByVisibleText_withAttribute(elemento, texto, "isConnected", "true");
	}
	
	/**
	 * Seleciona combobox pelo valor esperando o atributos seren verdadeiros
	 * @param elemento
	 * @param texto
	 * @param attribute
	 * @param attributeValue
	 */
	public void selecionaComboByVisibleText_withAttribute(WebElement elemento, Object texto, String attribute, String attributeValue) {
		anexaDescricao("Selecionando o valor: " + texto + " do comboBox: " + getReferenceNameElement(elemento));
		aguardaElemento(ExpectedConditions.attributeToBe(elemento, attribute, attributeValue));
		selecionaComboBox(elemento)
			.selectByVisibleText((String)texto);
	}

	/**
	 * Mtodo para selecionar uma opo num campo combobox.
	 * @param elements
	 * @param op
	 */
	public void selecionaComboBox_sendKeys(WebElement element, Object op) {
		anexaDescricao("Selecionando o valor: " + op + " no comboBox: " + getReferenceNameElement(aguardaElemento(element)));
        aguardaElemento(element).sendKeys((String)op);
        acoesTeclado(Keys.ENTER, Keys.TAB);
	}
	
	/**
	 * Metodo para selecionar comboBox com options em componente separaado
	 * @param element
	 * @param options
	 * @param value
	 */
	public void selecionaComboBox_Options(WebElement element, List<WebElement> options, String value) {
		anexaDescricao("Selecionando o valor: " + value + " no comboBox: " + getReferenceNameElement(aguardaElemento(element)));
		new Await().wait(() ->{
			click(element);
			return options.stream().anyMatch(e -> e.getText().contains(value));
		});
		click(options.stream()
				.filter(opt -> opt.getText().contains(value))
				.findFirst().orElseThrow(() -> new AutomacaoBusinessException("Opção '" + value + "' não encontrada no comboBox!")));
	}

	/**
	 * Metodo para copiar para o clipboard um dado de um atributo do elemento.
	 * @param elemento
	 * @param atributo
	 */
	public void copiar(WebElement elemento, String atributo) {
		WebElement elmt = aguardaElemento(ExpectedConditions.visibilityOf(elemento));
		if (!elmt.getDomProperty(atributo).isEmpty()) {
			Clipboard board = Toolkit.getDefaultToolkit().getSystemClipboard();
			ClipboardOwner selection = new StringSelection(elmt.getDomProperty(atributo));
			board.setContents((Transferable) selection, selection);
		}
	}

	/**
	 * Metodo para atualizar pagina web
	 */
	public void refreshPage() {
		anexaDescricao("Refresh de Pagina");
		getDriver().navigate().refresh();
	}


	/**
	 * Metodo para realizar upload de arquivos.
	 * @param elemento
	 */
	public void upload(WebElement elemento, String fileName) {
		try {
			((RemoteWebDriver) getDriver()).setFileDetector(new LocalFileDetector());		
		} catch (Exception e) {		
		}
        String pathFile = Diretorios.getPathArquivo(fileName);
        anexaDescricao("Efetuando UPLOAD de elemento: " + getReferenceNameElement(elemento) + " arquivo: " + pathFile);
        elemento.sendKeys(pathFile);
    }
	
	/**Retorna a lista de arquivos disponiveis para download
	 * 
	 * @return Lista com nomes dos arquivos
	 */
	public List<String> listarDownloads(){
	   return ((HasDownloads) getDriver()).getDownloadableFiles();
	}
	
	/**Obtem o arquivo conforme indice informado
	 * 
	 * @param indexArquivo
	 * @return
	 */
	public String salvarDownload(int ...indexArquivo) {
		List<String> arquivos = ((HasDownloads) getDriver()).getDownloadableFiles();
		if(arquivos.isEmpty()) {
			return "Sem downloads para baixar";
		}
		String arquivo = arquivos.get(indexArquivo.length>0?indexArquivo[0]:0);
		try {
			Path tempDownload = Files.createTempDirectory("download");
			((HasDownloads) getDriver()).downloadFile(arquivo, tempDownload);
			return tempDownload+"/"+arquivo;
		} catch (Exception e) {
			return "Falha ao baixar o arquivo";
		}
	}
	
	/**Obtem arquivo para download conforme indice e remove do diretorio original
	 * 
	 * @param indexArquivo
	 * @return
	 */
	public InputStream arquivoBaixado(int... indexArquivo) {
		String arquivo = salvarDownload(indexArquivo.length>0?indexArquivo[0]:0);
		try {
			InputStream streamArquivo =new FileInputStream(arquivo);
			FileUtil.delete(arquivo);
			return streamArquivo;
		} catch (Exception e) {
			throw new AutomacaoBusinessException(e.getMessage());
		}		
	}
	
	/**
	 * Retorna o elemento filho oculto na raiz do elemento 
	 * @param element
	 * @param childLocator
	 * @return
	 */
	public WebElement getShadowElement(WebElement element, By childLocator) {
		return element.getShadowRoot().findElement(childLocator);
	}
	

	/**
	 * Acessa a aplicacao conforme URL predefinida com um ticket ou path caso
	 * esteja autenticado no sistema
	 *
	 * @param ticketOrPath - ticket/path ou enviar vazio
	 */
	public static void acessaAplicacao(String ... ticketOrPath) {
		String url = "";
		if(Token.uriServiceFirstAcess != null) {
			url = Token.uriServiceFirstAcess;
			Token.uriServiceFirstAcess = null;
		}else {
			if(ticketOrPath.length>0) {
				url = DriverManagerFactory.PROPS.getProperty("web.url") + ticketOrPath[0];
			}else {
				url = DriverManagerFactory.PROPS.getProperty("web.url");
			}
		}
		ReportListener.setSteps("Acessando URL: " + url);
		getDriver().get(url);
		isNewScreenSize();
	}
	
	/**
	 * Acessa a aplicacao conforme URL predefinida com um ticket ou path caso
	 * esteja autenticado no sistema
	 *
	 * @param ticketOrPath - ticket/path ou enviar vazio
	 */
	public static void acessaAplicacao(URI url) {
		String URL = url.toString();
		ReportListener.setSteps("Acessando URL: " + url);
		getDriver().get(URL);
		isNewScreenSize();
	}
	
	/**
	 * Acessa a aplicacao RHSSO
	 * 
	 * @param rhsso - O objeto contendo os dados do perfil do usuario.
	 * @param map - Mapa de propriedades de autenticacao a serem usadas durante o processo de autenticacao.
	 * @param element WebElement (pageObject) a ser verificado para garantir que a aplicacao esteja carregada corretamente.
	 *                Este parametro e opcional. Se fornecido, o metodo verifica se o elemento esta visivel para considerar
	 *                a autenticacao como bem-sucedida. Recomendasse o uso de um elemento da tela inicial como o page Object do MENU principal. 
	 */
	public void acessaAplicacao(RHSSO rhsso, Map<String, String> map, WebElement... element) {
		try {
			acessaRHSSO_Aplication(rhsso, map);
			waitReadyStateComplete();
		} catch (Exception e) {
			getDriver().get(map.get("redirect_uri"));
		}
		checkLogin(rhsso, map, element);
	}
	
	/**
	 * Metodo privado para acessar a aplicacao com Cookies obtidos da autenticacao RHSSO
	 * @param rhsso - Dados do usuario e perfil
	 * @param map - Paramentros para a autenticacao
	 * @throws URISyntaxException 
	 * @throws MalformedURLException 
	 */
	private void acessaRHSSO_Aplication(RHSSO rhsso, Map<String, String> map){
		URLRHSSO = rhsso.getTokenRHSSO(map);
		getDriver().get(map.get("redirect_uri"));
		Web.setCookie(rhsso.getResponse().getDetailedCookies());
		Web.acessaAplicacao(URLRHSSO);
	}
	
	
	/**
	 * Verifica se aplicacao esta autenticada.
	 * 
	 * Este metodo realiza tentativas de autenticacao ate que o login seja bem-sucedido ou o numero maximo de tentativas seja alcancado.
	 * Ele aguarda a visibilidade de um elemento na pagina. Caso o login nao seja encontrado o metodo tenta autenticar novamente.
	 * 
	 * 
	 * A autenticacao considerada bem-sucedida se:
	 * - A visibilidade do elemento (se fornecido, ou o padrao) indica que a pagina esta carregada corretamente.
	 *
	 * 
	 * @param rhsso O objeto {@link RHSSO} que contem informacoes sobre a autenticacao e a resposta do servidor.
	 * @param map Um mapa de propriedades de autenticacao a serem usadas durante o processo de autenticacao.
	 * @param element Elemento da pagina (pageObject) a ser verificado para garantir que a aplicacao esteja carregada corretamente.
	 *                Este parametro e opcional. Se fornecido, o metodo verifica se o elemento esta visivel para considerar
	 *                a autenticacao como bem-sucedida. Recomendasse o uso de um elemento da tela inicial como o page Object do MENU 
	 * 
	 * @throws IllegalArgumentException Se o parametro {@code rhsso} ou {@code map} for nulo.
	 * 
	 */
	protected void checkLogin(RHSSO rhsso, Map<String, String> map, WebElement... element) {
		final int maxRetries = Integer.parseInt(DriverManagerFactory.PROPS.getProperty("retryAcessaAplicacao", "5"));
		int retryCount = 0;
		while (retryCount++ < maxRetries) {
			try {
				Log.info("Verificando autenticacao...");
				waitReadyStateComplete();
				wait(()-> check = checkVisibility(((element.length>0) ? element[0] : getDriver().findElement(By.id("app")))));
				if (check) {
					Log.info("Autenticacao efetuada com sucesso.");
					break;
				} else {
					Log.info("Falha ao carregar aplicacao, realizando nova tentativa de autenticacao: " + retryCount + " de " + maxRetries);
					acessaRHSSO_Aplication(rhsso, map);
				}
			} catch (Exception e) {
				Log.error("Falha durante a tentativa de verificacao de acesso: " + e.getMessage());
			}
		}
	}
	
    /**
     * Aguarda visibilidade de elemento
     */
	public boolean checkVisibility(WebElement element) {
		try {
			return element.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}
    
    /**
     * Aguarda a pagina carregar completamente
     */
    public void waitReadyStateComplete() {
		wait(()-> 
			((JavascriptExecutor) getDriver()).executeScript("return document.readyState").equals("complete")
    	);
    }
	
	/**
	 * Define os cookies associados ao WebDriver 
	 * @param restAssuredCookies
	 */
    private static void setCookie(Cookies restAssuredCookies) {
        for (io.restassured.http.Cookie restAssuredCookie : restAssuredCookies.asList()) {
        	 getDriver().manage()
        	 	.addCookie(
        	 		new Cookie(
	                    restAssuredCookie.getName(),
	                    restAssuredCookie.getValue(),
	                    restAssuredCookie.getDomain(),
	                    restAssuredCookie.getPath(),
	                    restAssuredCookie.getExpiryDate(),
	                    restAssuredCookie.isHttpOnly(),
	                    restAssuredCookie.isSecured()
        	 		)
        	 );
        }
    }    
    
    /**
     * Verifica se a tela precisa ser redimensionada
     */
    private static void isNewScreenSize() {    
		getDriver().manage().window().maximize();
    	if(DriverManagerFactory.PROPS.containsKey("screen.width"))
			getDriver().manage().window().setSize(new Dimension(Integer.parseInt(DriverManagerFactory.PROPS.getProperty("screen.width", "1920")),Integer.parseInt(DriverManagerFactory.PROPS.getProperty("screen.height", "1080"))));
    }
}
