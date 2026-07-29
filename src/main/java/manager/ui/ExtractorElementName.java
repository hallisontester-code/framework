package manager.ui;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import uteis.Log;

public class ExtractorElementName {
	Class<?> clazz;
	Object proxyOrigin;
	
	public ExtractorElementName() {
		proxyOrigin = null;
	}
	
	public ExtractorElementName(Class<?> clss) {
		proxyOrigin = null;
		clazz = clss;
	}
	
    /**
     * Retorna o nome referencial do objeto definido no PageObject.
     * 
     * @param elemento WebElement a ser analisado.
     * @return Nome do elemento definido no PageObject ou descricao dinamica.
     */
	public String getReferenceNameElement(WebElement elemento) {
		Field[] fields = (Field[]) ArrayUtils.addAll(clazz.getSuperclass().getDeclaredFields(),
				clazz.getDeclaredFields());
		for (Field field : fields) {
			String name = field.getType().getName().toLowerCase();
			if (name.contains("menu") && !name.contains("pagemenu")) {
				for (Field fieldMenu : field.getType().getDeclaredFields()) {
					if (fieldMenu.getType().getName().toString().contains("pageObject")) {
						fields = (Field[]) ArrayUtils.add(fields, fieldMenu);
					}
				}
			}
		}
		return "" + getFieldFinder(fields, elemento) + "";
	}

    /**
     * Retorna uma lista com referencia e valor do locator.
     * 
     * @param element WebElement a ser analisado.
     * @return Lista contendo a estrategia e o valor do locator.
     */
	public List<String> getLocator(WebElement element) {
		proxyOrigin = null;//, locator = null, findBy = null;
		List<String> by = new ArrayList<String>();

		// Tenta localizar por fields locais
		try {				
			proxyOrigin = FieldUtils.readField(FieldUtils.readField(FieldUtils.readField(element, "h", true),"locator", true),"by", true);
			
			if (proxyOrigin.toString().contains("By.all")) {
				proxyOrigin = ((By[]) FieldUtils.readField(proxyOrigin, "bys", true))[0];
			}
		} catch (Exception ignored) {
			try {
				proxyOrigin = FieldUtils.readField(element, "foundBy", true)
						.toString()
						.replaceAll("[\\[\\]]", "")
						.split(" -> ")[1];				
			} catch (Exception ignored2) {
				try {
					String regex = "(.*?-> |.*Appium?|.*\\{By.Android|.*\\{By.|.*'By.)(.*?)( ?(S|s)elector)?: (.*a?)(.*\\}\\)|\\'|])";
					proxyOrigin = element.toString().replaceAll(regex, "$2" + ": " + "$5").split(",")[0];
				} catch (Exception e2) {
					Log.info("Falha ao tentar extrair locator do elemento\n>> " + element);
					return null;
				}
			}
		}

		if (element.toString().contains("unknown locator")) {
			for (Field fieldClass : FieldUtils.getAllFields(proxyOrigin.getClass())) {
				if (!fieldClass.getName().equals("rootSelector")) {
					try {
						by.add(fieldClass.toString().contains("CssContainingText") 
								? fieldClass.getName().toString() 
								: fieldClass.getDeclaringClass().getName().split("ByAngular")[1]);
						by.add((String) FieldUtils.readField(proxyOrigin, fieldClass.getName(), true));
					} catch (Exception e) {
						Log.info("Ignorando fieldElements NULL");
					}
				}
			}
		} else {
			by = Arrays.asList(proxyOrigin.toString().replaceAll("By.", "").split(": "));
		}

		if (by != null) {			
			if(by.get(0).toLowerCase().contains("css")) {
				by.set(0, "css");			
				
			}else if(by.get(0).toLowerCase().contains("uiautomator")) {
				by.set(0, "uiautomator");
			}
		}
		return by;
	}
	
    /**
     * Retorna um objeto By correspondente ao WebElement.
     * 
     * @param element WebElement a ser analisado.
     * @return Objeto By correspondente.
     */
	public By getLocatorByObject(WebElement element) {		
		try {
			List<String> by = new ExtractorElementName().getLocator(element);
			return switch (by.get(0)) {
				case "xpath" -> By.xpath(by.get(1));
				case "cssSelector" -> By.cssSelector(by.get(1));
				case "css" -> By.cssSelector(by.get(1));
				case "id" -> By.id(by.get(1));
				case "tagName" -> By.tagName(by.get(1));
				case "name" -> By.name(by.get(1));
				case "linkText" -> By.linkText(by.get(1));
				case "partialLinkText" -> By.partialLinkText(by.get(1));
				case "className" -> By.className(by.get(1));
				default -> {
	                Log.warn("Tipo de localizador desconhecido: " + by.get(0));
	                yield (By) element;
	            }
			};
		} catch (Exception e1) {
			Log.info("Falha ao tentar extrair locator do elemento: \n>> " + element);
		}
		return (By) element;	
	}
	
    /**
     * Obtem o nome do elemento correspondente no PageObject.
     * 
     * @param fields   Campos do PageObject.
     * @param element  WebElement a ser analisado.
     * @return Nome do campo correspondente ou descricao dinamica.
     */
	private String getFieldFinder(Field[] fields, WebElement element) {
		List<String> by = getLocator(element);
		if (by==null) {
			return "[Dynamic Element: " + element.toString() + "]";
		}
		for (Field field : fields) {
			if (field.toString().contains("pageObject")) {
				try {
					String name = getFieldName(field.getType(), by);
					if (name != null) {
						return name;
					}
					name = getFieldName(field.getType().getSuperclass(), by);
					if (name != null) {
						return name;
					}
				} catch (Exception ignored) {
					Log.info("Field ignorada - Elemento incompativel.");
				}
			}
		}
		return "[Dynamic Element Locator: " + proxyOrigin + "]";
	}
	
    /**
     * Retorna o nome do campo correspondente ao locator no PageObject.
     * 
     * @param cl Classe do PageObject.
     * @param by Lista de estrategias e valores do locator.
     * @return Nome do campo correspondente ou null.
     */
	private String getFieldName(Class<?> cl, List<String> by) {
		boolean located;
		for (Field fieldClass : FieldUtils.getAllFieldsList(cl)) {
			located = true;
			String annotation = StringEscapeUtils.unescapeJava(fieldClass.getDeclaredAnnotations()[0].toString().toLowerCase());
			for (String loc : by) {
				if (!annotation.contains(loc.toLowerCase())) {
					located = false;
					break;
				}
			}

			if (located) {
				return fieldClass.getName();
			}
		}
		return null;
	}
}
