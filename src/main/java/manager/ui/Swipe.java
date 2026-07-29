package manager.ui;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.By.ByXPath;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.PointerInput.Kind;
import org.openqa.selenium.interactions.PointerInput.MouseButton;
import org.openqa.selenium.interactions.PointerInput.Origin;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.RemoteWebElement;

import com.google.common.collect.ImmutableList;

import exception.AutomacaoBusinessException;
import manager.ui.Mobile.SistemaOp;
import uteis.Log;

public class Swipe {
	private static Dimension windowSize;
	private static Duration SCROLL_DUR = Duration.ofMillis(200);
	private static double SCROLL_RATIO = 0.8;
	private static int ANDROID_SCROLL_DIVISOR = 3;
	private static int swipeBreaker = 0;
	private static Duration SCROLL_DURATION = Duration.ofMillis(800);

	private static Dimension getWindowSize() {
		if (windowSize == null) {
			windowSize = Mobile.getDriver().manage().window().getSize();
		}
		return windowSize;
	}

	protected static void swipe(Point start, Point end, Duration duration) {
		SistemaOp SO = Mobile.sistemaOperacional;
		PointerInput input = new PointerInput(Kind.TOUCH, "finger1");
		Sequence swipe = new Sequence(input, 0);
		swipe.addAction(input.createPointerMove(Duration.ZERO, Origin.viewport(), start.x, start.y));
		swipe.addAction(input.createPointerDown(MouseButton.LEFT.asArg()));
		if (SO.equals(SistemaOp.ANDROID)) {
			duration = duration.dividedBy(ANDROID_SCROLL_DIVISOR);
		} else {
			swipe.addAction(new Pause(input, duration));
			duration = Duration.ZERO;
		}
		swipe.addAction(input.createPointerMove(duration, Origin.viewport(), end.x, end.y));
		swipe.addAction(input.createPointerUp(MouseButton.LEFT.asArg()));
		((RemoteWebDriver) Mobile.getDriver()).perform(ImmutableList.of(swipe));
	}

	protected static void swipe(double startXPct, double startYPct, double endXPct, double endYPct, Duration duration) {
		Dimension size = getWindowSize();
		Point start = new Point((int) (size.width * startXPct), (int) (size.height * startYPct));
		Point end = new Point((int) (size.width * endXPct), (int) (size.height * endYPct));
		swipe(start, end, duration);
	}

	public static void swipe(ScrollDirection dir, Object elementoFoco, WebElement elementoScroll) {
		WebElement webElementoFoco = null;
		Rectangle size = elementoScroll.getRect();

		/* Limite de corte das bordas */
		Double limCorteInicio = 0.85;
		Double limCorteFim = 1.25;
		
		/*Medidas da area do swipe*/
		int midPointWidht = (int) ((size.x + (size.x + size.width)) * 0.5);
		int midPointHeight = (int) ((size.y + (size.y + size.height)) * 0.5);
		int top = (int) (size.y * limCorteFim);
		int bottom = (int) ((size.height + top) * limCorteInicio);
		int left = (int) (size.x * limCorteFim);
		int right = (int) ((size.width + left) * limCorteInicio);

		/* Pontos iniciais e finais do swipe */
		Point pInicial;
		Point pFinal;
		Point pInicioAjuste;
		Point pFimAjuste;

		if (swipeBreaker <= 15) {

			Log.info("Tentativas de swipe: " + swipeBreaker);

			switch (dir) {
			case DOWN:
				pInicial = new Point(midPointWidht, bottom);
				pFinal = new Point(midPointWidht, midPointHeight);
				pInicioAjuste = new Point(midPointWidht, (int) ((bottom + top) * 0.5));
				pFimAjuste = new Point(midPointWidht, top);

				try {
					webElementoFoco = defineElemento(elementoFoco);
					Rectangle eLocation = webElementoFoco.getRect();
					while (eLocation.y >= ((size.y + size.height) * 0.98) || eLocation.y <= size.x) {
						swipe(pInicial, pFinal, SCROLL_DURATION);
						eLocation = webElementoFoco.getRect();
					}
					swipeBreaker = 0;
				} catch (Exception e) {
					swipe(pInicioAjuste, pFimAjuste, SCROLL_DURATION);
					swipeBreaker++;
					swipe(dir, elementoFoco, elementoScroll);

				}

				break;

			case LEFT:
				pInicial = new Point(right, midPointHeight);
				pFinal = new Point(left, midPointHeight);
				pInicioAjuste = new Point((int) (right * 0.5), midPointHeight);
				pFimAjuste = new Point(left, midPointHeight);

				try {
					webElementoFoco = defineElemento(elementoFoco);
					Rectangle eLocation = webElementoFoco.getRect();
					while (eLocation.x >= ((size.x + size.width) * 0.98) || eLocation.y <= size.x) {
						swipe(pInicial, pFinal, SCROLL_DURATION);
						eLocation = webElementoFoco.getRect();
					}
					swipeBreaker = 0;
				} catch (Exception e) {
					swipe(pInicioAjuste, pFimAjuste, SCROLL_DURATION);
					swipeBreaker++;
					swipe(dir, elementoFoco, elementoScroll);
				}
				break;

			case RIGHT:
				pInicial = new Point(left, midPointHeight);
				pFinal = new Point(right, midPointHeight);
				pInicioAjuste = new Point((int) (left * 0.5), midPointHeight);
				pFimAjuste = new Point(right, midPointHeight);

				try {
					webElementoFoco = defineElemento(elementoFoco);
					Rectangle eLocation = webElementoFoco.getRect();
					while (eLocation.x >= ((size.x + size.width) * 0.98) || eLocation.y <= size.x) {
						swipe(pInicial, pFinal, SCROLL_DURATION);
						eLocation = webElementoFoco.getRect();
					}
					swipeBreaker = 0;

				} catch (Exception e) {
					swipe(pInicioAjuste, pFimAjuste, SCROLL_DURATION);
					swipeBreaker++;
					swipe(dir, elementoFoco, elementoScroll);
				}

				break;

			case UP:
				pInicial = new Point(midPointWidht, top);
				pFinal = new Point(midPointWidht, midPointHeight);
				pInicioAjuste = new Point(midPointWidht, (int) ((bottom + top) * 0.5));
				pFimAjuste = new Point(midPointWidht, bottom);

				try {
					webElementoFoco = defineElemento(elementoFoco);
					Rectangle eLocation = webElementoFoco.getRect();
					while (eLocation.x >= ((size.x + size.width) * 0.98) || eLocation.y <= size.x) {
						swipe(pInicial, pFinal, SCROLL_DURATION);
						eLocation = webElementoFoco.getRect();
					}
					swipeBreaker = 0;

				} catch (Exception e) {
					swipe(pInicioAjuste, pFimAjuste, SCROLL_DURATION);
					swipeBreaker++;
					swipe(dir, elementoFoco, elementoScroll);
				}
				break;

			default:
				break;

			}

		} else {
			swipeBreaker = 0;
			throw new AutomacaoBusinessException("Tentativas de swipe esgotadas.");
		}
	}
	
	/***
	 * Realiza um swipe a procura de um elemento especifico com um multiplicador para controlar a borda
	 * @param dir Dire��o do Swipe (DOWN, LEFT, UP e RIGHT)
	 * @param elementoFoco: Elemento procurado
	 * @param elementoScroll: Elemento o qual sera realizado o swipe
	 * @param multBordaInicio: Multiplicador para controlar a borda inicial
	 * @param multBordaFim: Multiplicador para controlar a borda final
	 */
	public static void swipe(ScrollDirection dir, Object elementoFoco, WebElement elementoScroll, Double multBordaInicio,
			Double multBordaFim) {
		WebElement webElementoFoco = null;
		Rectangle size = elementoScroll.getRect();

		/* Limite de corte das bordas */
		Double limCorteInicio = 0.85;
		Double limCorteFim = 1.25;
		
		/*Medidas da area do swipe*/
		int midPointWidht = (int) ((size.x + (size.x + size.width)) * 0.5);
		int midPointHeight = (int) ((size.y + (size.y + size.height)) * 0.5);
		int top = (int) (size.y * limCorteFim);
		int bottom = (int) ((size.height + top) * limCorteInicio);
		int left = (int) (size.x * limCorteFim);
		int right = (int) ((size.width + left) * limCorteInicio);

		/* Pontos iniciais e finais do swipe */
		Point pInicial;
		Point pFinal;
		Point pInicioAjuste;
		Point pFimAjuste;

		if (swipeBreaker <= 15) {

			Log.info("Tentativas de swipe: " + swipeBreaker);

			switch (dir) {
			case DOWN:
				pInicial = new Point(midPointWidht, bottom);
				pFinal = new Point(midPointWidht, midPointHeight);
				pInicioAjuste = new Point(midPointWidht, (int) ((bottom + top) * 0.5));
				pFimAjuste = new Point(midPointWidht, (int) (top*multBordaFim));

				try {
					webElementoFoco = defineElemento(elementoFoco);
					Rectangle eLocation = webElementoFoco.getRect();
					while (eLocation.y >= ((size.y + size.height) * 0.98) || eLocation.y <= size.x) {
						swipe(pInicial, pFinal, SCROLL_DURATION);
						eLocation = webElementoFoco.getRect();
					}
					swipeBreaker = 0;
				} catch (Exception e) {
					swipe(pInicioAjuste, pFimAjuste, SCROLL_DURATION);
					swipeBreaker++;
					swipe(dir, elementoFoco, elementoScroll);

				}

				break;

			case LEFT:
				pInicial = new Point(right, midPointHeight);
				pFinal = new Point(left, midPointHeight);
				pInicioAjuste = new Point((int) (right * 0.5), midPointHeight);
				pFimAjuste = new Point(left, (int) (midPointHeight*multBordaFim));

				try {
					webElementoFoco = defineElemento(elementoFoco);
					Rectangle eLocation = webElementoFoco.getRect();
					while (eLocation.x >= ((size.x + size.width) * 0.98) || eLocation.y <= size.x) {
						swipe(pInicial, pFinal, SCROLL_DURATION);
						eLocation = webElementoFoco.getRect();
					}
					swipeBreaker = 0;
				} catch (Exception e) {
					swipe(pInicioAjuste, pFimAjuste, SCROLL_DURATION);
					swipeBreaker++;
					swipe(dir, elementoFoco, elementoScroll);
				}
				break;

			case RIGHT:
				pInicial = new Point(left, midPointHeight);
				pFinal = new Point(right, midPointHeight);
				pInicioAjuste = new Point((int) (left * 0.5), midPointHeight);
				pFimAjuste = new Point(right, (int) (midPointHeight*multBordaFim));

				try {
					webElementoFoco = defineElemento(elementoFoco);
					Rectangle eLocation = webElementoFoco.getRect();
					while (eLocation.x >= ((size.x + size.width) * 0.98) || eLocation.y <= size.x) {
						swipe(pInicial, pFinal, SCROLL_DURATION);
						eLocation = webElementoFoco.getRect();
					}
					swipeBreaker = 0;

				} catch (Exception e) {
					swipe(pInicioAjuste, pFimAjuste, SCROLL_DURATION);
					swipeBreaker++;
					swipe(dir, elementoFoco, elementoScroll);
				}

				break;

			case UP:
				pInicial = new Point(midPointWidht, top);
				pFinal = new Point(midPointWidht, midPointHeight);
				pInicioAjuste = new Point(midPointWidht, (int) ((bottom + top) * 0.5));
				pFimAjuste = new Point(midPointWidht, (int) (bottom*multBordaFim));

				try {
					webElementoFoco = defineElemento(elementoFoco);
					Rectangle eLocation = webElementoFoco.getRect();
					while (eLocation.x >= ((size.x + size.width) * 0.98) || eLocation.y <= size.x) {
						swipe(pInicial, pFinal, SCROLL_DURATION);
						eLocation = webElementoFoco.getRect();
					}
					swipeBreaker = 0;

				} catch (Exception e) {
					swipe(pInicioAjuste, pFimAjuste, SCROLL_DURATION);
					swipeBreaker++;
					swipe(dir, elementoFoco, elementoScroll);
				}
				break;

			default:
				break;

			}

		} else {
			swipeBreaker = 0;
			throw new AutomacaoBusinessException("Tentativas de swipe esgotadas.");
		}
	}

	public static void scroll(ScrollDirection dir, double distance) {
		if (distance < 0 || distance > 1) {
			throw new Error("Scroll distance must be between 0 and 1");
		}
		Dimension size = getWindowSize();
		Point midPoint = new Point((int) (size.width * 0.5), (int) (size.height * 0.5));
		int top = midPoint.y - (int) ((size.height * distance) * 0.5);
		int bottom = midPoint.y + (int) ((size.height * distance) * 0.5);
		int left = midPoint.x - (int) ((size.width * distance) * 0.5);
		int right = midPoint.x + (int) ((size.width * distance) * 0.5);
		if (dir == ScrollDirection.UP) {
			swipe(new Point(midPoint.x, top), new Point(midPoint.x, bottom), SCROLL_DUR);
		} else if (dir == ScrollDirection.DOWN) {
			swipe(new Point(midPoint.x, bottom), new Point(midPoint.x, top), SCROLL_DUR);
		} else if (dir == ScrollDirection.LEFT) {
			swipe(new Point(left, midPoint.y), new Point(right, midPoint.y), SCROLL_DUR);
		} else {
			swipe(new Point(right, midPoint.y), new Point(left, midPoint.y), SCROLL_DUR);
		}
	}

	/**
	 * Realiza um swipe em um elemento específico da tela.
	 * 
	 * @param direction     direcao em que o swipe será realizado
	 * @param elementScroll elemento o qual sera efetuado o swipe
	 */
	public static void swipeOnElement(ScrollDirection direction, WebElement elementScroll) {
		int borda = 10;
		Rectangle dims = elementScroll.getRect();
		Point pointOptionStart = null;
		Point pointOptionEnd = null;

		switch (direction) {
		case DOWN:
			pointOptionStart = new Point(dims.getWidth() / 2, dims.getHeight() - borda);
			pointOptionEnd = new Point(dims.getWidth() / 2, (int) (dims.getHeight() * 0.75));
			break;
		case UP:
			pointOptionStart = new Point(dims.getWidth() / 2, (int) (dims.getHeight() * 0.75));
			pointOptionEnd = new Point(dims.getWidth() / 2, dims.getHeight() - borda);
			break;

		case LEFT:
			pointOptionStart = new Point((int) ((dims.getWidth() + dims.getX()) * 0.80),
					(int) (dims.getHeight() + dims.getY() * 0.5));
			pointOptionEnd = new Point((int) (dims.getY() * 0.15), (int) (dims.getHeight() + dims.getY() * 0.5));
			break;
		default:
			break;
		}
		try {
			swipe(pointOptionStart, pointOptionEnd, SCROLL_DURATION);
		} catch (Exception e) {
			System.err.println("swipeOnElement(): FAILED\n" + e.getMessage());
			return;
		}
	}

	/**
	 * Realiza um swipe em um elemento específico da tela, possibilitando a
	 * manipulação dos limites iniciais e finais.
	 * 
	 * @param direction       direcao em que o swipe será realizado
	 * @param elementScroll   elemento o qual sera efetuado o swipe
	 * @param multBordaInicio multiplicador para a borda do toque inicial para o
	 *                        swipe
	 * @param multBordaFim    multiplicador para a borda do toque final para o swipe
	 */
	public static void swipeOnElement(ScrollDirection direction, WebElement elementScroll, Double multBordaInicio,
			Double multBordaFim) {

		WebElement element = defineElemento(elementScroll);
		Rectangle dims = element.getRect();
		Point pointOptionStart = null;
		Point pointOptionEnd = null;

		switch (direction) {
		case DOWN:
			pointOptionStart = new Point(dims.getWidth() / 2, (int) (dims.getHeight() * multBordaInicio));
			pointOptionEnd = new Point(dims.getWidth() / 2, (int) (dims.getHeight() * multBordaFim));
			break;
		case UP:
			pointOptionStart = new Point(dims.getWidth() / 2, (int) (dims.getHeight() * multBordaInicio));
			pointOptionEnd = new Point(dims.getWidth() / 2, (int) (dims.getHeight() * multBordaFim));
			break;

		case LEFT:
			pointOptionStart = new Point((int) ((dims.getWidth() + dims.getX()) * multBordaInicio),
					(int) (dims.getHeight() + dims.getY() / 2));
			pointOptionEnd = new Point((int) (dims.getY() * multBordaFim), (int) (dims.getHeight() + dims.getY() / 2));
			break;
		default:
			break;
		}
		try {
			swipe(pointOptionStart, pointOptionEnd, SCROLL_DURATION);
		} catch (Exception e) {
			System.err.println("swipeOnElement(): FAILED\n" + e.getMessage());
			return;
		}
	}

	public static void scroll(ScrollDirection dir) {
		scroll(dir, SCROLL_RATIO);
	}

	public static void scroll() {
		scroll(ScrollDirection.DOWN, SCROLL_RATIO);
	}

	public enum ScrollDirection {
		UP, DOWN, LEFT, RIGHT
	}

	public enum ScrollPercent {
		COMPLETO(1.0), METADE(0.5), QUARTO(0.25), OITAVO(1.125);

		double valor;

		private ScrollPercent(double valor) {
			this.valor = valor;
		}

		double retornaValor(ScrollPercent percent) {
			double v = 1;
			for (ScrollPercent p : ScrollPercent.values()) {
				if (p.equals(percent)) {
					v = p.valor;
				}
			}
			return v;
		}
	}

	private static WebElement defineElemento(Object elementoFoco) throws AutomacaoBusinessException {
		if (elementoFoco instanceof RemoteWebElement || elementoFoco instanceof WebElement) {
			return (WebElement) elementoFoco;
		} else if (elementoFoco instanceof By || elementoFoco instanceof ByXPath) {
			return getElement((By) elementoFoco);
		}
		return null;
	}

	private static WebElement getElement(By by) {
		return ActionUi.getDriver().findElement(by);
	}
}
