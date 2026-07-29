package manager.ui;

import java.time.Duration;
import java.util.HashMap;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.PointerInput.Kind;
import org.openqa.selenium.interactions.PointerInput.MouseButton;
import org.openqa.selenium.interactions.PointerInput.Origin;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import manager.ui.Swipe.ScrollDirection;
import uteis.Log;

/**
 * Classe disponibilizar metodos especificos para interagir com elementos mobile
 */
public abstract class Mobile extends Web {
	protected static SistemaOp sistemaOperacional;

	protected abstract void defineTelaInicial();

	protected abstract void logoff();



	public enum SistemaOp {
		ANDROID, iOS;
	}

	public String atributo;

	public Mobile() {
		if (StringUtils.containsIgnoreCase(getDriver().toString(), "android")) {
			sistemaOperacional = SistemaOp.ANDROID;
			atributo = ("text");
		} else {
			sistemaOperacional = SistemaOp.iOS;
			atributo = ("value");
		}
		anexaDescricao(sistemaOperacional.name());
	}

	public void clearApp(String appPackage) {
		HashMap<String, String> args = new HashMap<>();
		args.put("appId", appPackage);
		((AndroidDriver) getDriver()).executeScript("mobile: clearApp", args);
	}

	public void closeApp(String appPackage) {
		HashMap<String, String> args = new HashMap<>();
		args.put("command", "am force-stop " + appPackage);
		((AndroidDriver) getDriver()).executeScript("mobile: shell", args);
	}

	
	/**
	 * Metodo para utilizar o botao voltar do dispositivo
	 * 
	 */
	public void pressionaVoltar() {
		anexaDescricao("Pressionando \"Back Button\" Android");
		getDriver().navigate().back();
	}

	/**
	 * Clique por tempo determinado.
	 * 
	 * @param WebElement
	 * @param segundos
	 */
	public void cliquePorTempo(WebElement element, int segundos) {
		anexaDescricao("Clique no objeto: " + getReferenceNameElement(element));
		aguardaElemento(ExpectedConditions.elementToBeClickable(element));
		executeJavaScript("mobile: longClickGesture",
				ImmutableMap.of("elementId", ((RemoteWebElement) element).getId(), "duration", 2000));
	}

	/**
	 * Clique duplo
	 * 
	 * @param WebElement
	 */
	public void clickDuplo(WebElement element) {
		anexaDescricao("Clique no objeto: " + getReferenceNameElement(element));
		aguardaElemento(ExpectedConditions.elementToBeClickable(element));
		executeJavaScript("mobile: doubleClickGesture",
				ImmutableMap.of("elementId", ((RemoteWebElement) element).getId()));
	}

	public void scroll(ScrollDirection direction) {
		Swipe.scroll(direction);
	}

	/**
	 * Metodo para colar um dado do clipboard em um campo.
	 * 
	 * @param object
	 * @param atributo
	 */
	public void colar(WebElement objeto, String atributo) {
		WebElement el = aguardaElemento(ExpectedConditions.elementToBeClickable(objeto));
		Point eLocation = el.getLocation();
		int eX = eLocation.getX();
		int eY = eLocation.getY();
		PointerInput input = new PointerInput(Kind.TOUCH, "finger1");
		Sequence longTouch = new Sequence(input, 0);
		longTouch.addAction(input.createPointerMove(Duration.ZERO, Origin.fromElement(el), eX, eY))
				.addAction(input.createPointerDown(MouseButton.LEFT.asArg()))
				.addAction(input.createPointerMove(Duration.ofSeconds(1), Origin.fromElement(el), eX, eY))
				.addAction(input.createPointerUp(MouseButton.LEFT.asArg()));
		((AppiumDriver) getDriver()).perform(ImmutableList.of(longTouch));
	}
	
	public void restartApp() {
		anexaDescricao("Reiniciando Aplicativo ...");
		String appPackage = ((AndroidDriver) getDriver()).getCapabilities().getCapability("appPackage").toString();
		String appActivity = ((AndroidDriver) getDriver()).getCapabilities().getCapability("appActivity").toString();
		HashMap<String, String> args = new HashMap<>();
		args.put("command", "am force-stop " + appPackage);
		Log.info("Parando o app: " + appPackage);
		((AndroidDriver) getDriver()).executeScript("mobile: shell", args);
		args = new HashMap<>();
		args.put("command", "am start -n " + appPackage + "/" + appActivity + "");
		Log.info("Reiniciando o app: " + appPackage);
		((AndroidDriver) getDriver()).executeScript("mobile: shell", args);
	}

	/**
	 * Metodo para finalizar a conexao com o Driver
	 */
	public void fecharAplicacao() {
		Log.info("Fechando Aplicativo");
		getDriver().quit();
	}

	/**
	 * Usar somente para elementos dinamicos ou com interacao ciclica
	 * 
	 * @return
	 */
	protected WebElement getElement(By by) {
		return getDriver().findElement(by);
	}

	protected void selecionarCombo(WebElement combo, By itemCombo) {
		aguardaElemento(combo);
		try {
			getDriver().findElement(itemCombo).isDisplayed();
			click(getDriver().findElement(itemCombo));
		} catch (Exception e) {
			Swipe.swipe(ScrollDirection.DOWN, itemCombo, combo);
			click(getDriver().findElement(itemCombo));
		}
	}	
	
	/**
	 * A partir de uma string, simula a digitação através do teclado
	 * @param <br>String</br> - charSequence
	 * @see
	 * Exemplo: <br>acoesTeclado(Keys.chord(Keys.CONTROL, "a"));
	 */
	public void acoesTeclado(String charSequence) {
		anexaDescricao("Interagindo com a(s) tecla(s) via JS: " + charSequence);
		executeJavaScript("mobile: type", ImmutableMap.of("text", charSequence));		
	}
}