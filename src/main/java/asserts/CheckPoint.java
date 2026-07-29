package asserts;

import static io.qameta.allure.Allure.step;

import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.google.common.collect.Lists;
import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.OutputFormat;
import com.networknt.schema.output.OutputUnit;

import io.qameta.allure.Allure;
import io.qameta.allure.model.Status;
import io.restassured.path.json.JsonPath;
import io.restassured.path.xml.XmlPath;
import io.restassured.response.Response;
import manager.api.Request;
import manager.ui.ExtractorElementName;
import reporter.ReportListener;
import uteis.Diretorios;
import uteis.FileUtil;
import uteis.LeitorProperties;
import uteis.Log;
import uteis.Padrao;

public class CheckPoint {
	private static ThreadLocal<SoftAssert> soft = ThreadLocal.withInitial(SoftAssert::new);
	private static ThreadLocal<WebDriver> driver = new ThreadLocal<WebDriver>();
	private ExtractorElementName extractor = new ExtractorElementName(getClass());
	private static ThreadLocal<Request> request = new ThreadLocal<Request>();
	private static ThreadLocal<Response> response = new ThreadLocal<Response>();
	private static ThreadLocal<String> environment = new ThreadLocal<String>();
	public static Properties PROPS = new LeitorProperties("config.properties").getProperties();

	private ObjectMapper mapper = new ObjectMapper();

	public CheckPoint() {
		ReportListener.setAsserts(soft.get());
	}

	/**
	 * Define instancia do WebDriver
	 * @param webDriver
	 */
	public static void setDriver(WebDriver webDriver) {
		driver.set(webDriver);
	}	

	/**
	 * Retorna a instancia do WebDriver
	 * @return
	 */
	protected static WebDriver getDriver() {
		return driver.get();
	}

	/**
	 * Retorna a instancia do SoftAsser
	 * @return softAssert
	 */
	protected SoftAssert getSoft() {
		return soft.get();
	}

	/**
	 * Retorna a Request base
	 * @return
	 */
	public static Request getRequest() {
		return request.get();
	}

	/**
	 * Define a Request base
	 * @param req
	 */
	public static void setRequest(Request req) {
		request.set(req);
	}

	/**
	 * Validador para texto do WebElement
	 * 
	 * @param element
	 * @param baseline
	 */
	protected void validateElement(WebElement element, Object baseline) {
		try {
			getSoft().setValidate(element.getText(), baseline)
				.assertTrue(element.getText().equals(String.valueOf(baseline)), "Validação do texto do elemento: " + getReferenceNameElement(element));

		}catch (Exception e) {
			genericFail(e.getMessage(), baseline, "Erro ao tentar validar elemento - " + getReferenceNameElement(element), e);
		}
	}

	/**
	 * Validador de WebElements pelo atributo
	 * 
	 * @param element
	 * @param baseline
	 * @param attribute
	 */
	protected void validateElement(WebElement element, String baseline, String attribute) {
		try {
			getSoft().setValidate(element.getDomProperty(attribute), baseline)
				.assertTrue(element.getDomProperty(attribute).equals(baseline), "Validação do campo: " + getReferenceNameElement(element) + " - Pelo atributo: '" + attribute + "'");

		}catch (Exception e) {
			genericFail(e.getMessage(), baseline, "Erro ao tentar validar elemento - " + getReferenceNameElement(element), e);			
		} 
	}
	
	/**
	 * Validador de WebElements pelo atributo
	 * 
	 * @param element
	 * @param baseline
	 * @param attribute
	 * @param funcao 
	 */
	protected void validateElement(WebElement element, String baseline, String attribute, BiFunction<WebElement, String, String> funcao) {
		try {
			getSoft().setValidate(funcao.apply(element, attribute), baseline)
				.assertTrue(funcao.apply(element, attribute).equals(baseline), "Validação do campo: " + getReferenceNameElement(element) + " - Pelo atributo: '" + attribute + "'");

		}catch (Exception e) {
			genericFail(e.getMessage(), baseline, "Erro ao tentar validar elemento - " + getReferenceNameElement(element), e);			
		} 
	}	
	
	public static BiFunction<WebElement, String, String> getDomAttribute() {
		return WebElement::getDomAttribute;
	}


	public static BiFunction<WebElement, String, String> getDomProperty() {
		return WebElement::getDomProperty;
	}
	
	/**
	 * Validador de child element baseado em shadow element 
	 * @param element
	 * @param childLocator
	 * @param baseline
	 */
	protected void validateShadowElement(WebElement element, By childLocator, String baseline) {
		String regex = "[\\n\\r\\t\\f\\v]+";
		String actual = element.getShadowRoot().findElement(childLocator).getText().replaceAll(regex, " "),
				expected = baseline.replaceAll(regex, " ");
		
		try {
			getSoft().setValidate(actual, expected)
				.assertTrue(actual.equals(expected), "Validação do shadowElement: " + getReferenceNameElement(element) + " - Child: '" + childLocator + "'");

		}catch (Exception e) {
			genericFail(e.getMessage(), expected, "Erro ao tentar validar elemento - " + getReferenceNameElement(element), e);			
		} 
	}

	/**
	 * Validador para List of WebElements
	 * 
	 * @param elements
	 * @param baselines
	 */
	protected void validateListElements(List<WebElement> elements, List<?> baselines) {
		try {
			validateLists(elements.stream().map(element -> element.getText()).collect(Collectors.toList()), baselines);		

		} catch (Exception e) {
			genericFail(e.getMessage(), baselines, "Falha na extração de texto dos elementos", e);
		}	}

	/**
	 * Validador de List of WebElements por lista de Baselines com atributo 
	 *  
	 * @param elements
	 * @param baselines
	 * @param attribute
	 */
	protected void validateListElements(List<WebElement> elements, List<?> baselines, String attribute) {
		try {			
			validateLists(elements.stream().map(element -> element.getDomProperty(attribute)).collect(Collectors.toList()), baselines);

		} catch (Exception e) {
			genericFail(e.getMessage(), baselines, "Falha na extração dos valores de attributos dos elementos", e);
		}		
	}

	/**
	 * Validador para List of WebElements e String baseline com separador
	 * @param elements
	 * @param baselines
	 * @param regex - Pode ser usado Expressao Regular ou Delimitador
	 */
	protected void validateListElements(List<WebElement> elements, String baselines, String regex) {
		validateListElements(elements, Lists.newArrayList(baselines.split(regex)));
	}


	/**
	 * Validador para List of WebElements e String baseline 
	 * O Baseline pode ser ter um ou mais valores, contanto que possua o mesmo tamanho da lista de WebElements 
	 *  
	 * @param elements
	 * @param baseline - Deve ser separado por ";"
	 */
	protected void validate(List<WebElement> elements, String baseline) {
		validateListElements(elements, Lists.newArrayList(baseline.split(";")));
	}

	/**
	 * Validador de List of WebElements pelo atributo
	 * O Baseline pode ser ter um ou mais valores, contanto que possua o mesmo tamanho da lista de WebElements  
	 * 
	 * @param elements
	 * @param baselines
	 * @param attribute
	 */
	protected void validate(List<WebElement> elements, String baselines, String attribute) {
		validateListElements(elements,  Lists.newArrayList(baselines.split(";")), attribute);
	}

	/**
	 * Validador de visibilidade de WebElement
	 * 
	 * @param element
	 */
	protected void validateElement(WebElement element) {
		try {
			boolean displayed = element.isDisplayed();
			getSoft().setValidate("Displayed = " + displayed, "Displayed = true")
				.assertTrue(displayed, "Validação de visibilidade do elemento: " + getReferenceNameElement(element));

		}catch (Exception e) {
			genericFail(e.getMessage(), "Displayed: true", "Erro ao tentar interagir com elemento - " + getReferenceNameElement(element), e);
		}
	}

	/**
	 * Validador de visibilidade de WebElemente pelo locator By
	 *  
	 *  @param by
	 */ 
	protected void validateElementBy(By by) {
		try {
			validateElement(getDriver().findElement(by));
		} catch (Exception e) {
			genericFail(e.getMessage(), "Displayed: true", "Erro ao tentar validar o elemento - Locator: " + by, e);
		}
	}

	/**
	 * Validador para quantidade de caracteres suportados pelo WebElement
	 * 
	 * @param element
	 * @param attribute
	 * @param lenth
	 */
	protected void validateElementLength(WebElement element, String attribute, int length) {
		try {
			String actual = element.getDomProperty(attribute);
			if (element.getDomProperty("type").equals("hidden")) {
				getSoft().setValidate("Length = '" + actual.split(";").length + "'", "Length = '" + length + "'")
					.assertEquals(actual.split(";").length, length,
						"Validação do limite de caracteres do campo: " + getReferenceNameElement(element));

			} else {
				getSoft().setValidate("Length = '" + actual.length() + "'", "Length = '" + length + "'")
				.assertEquals(actual.length(), length,
						"Validação do limite de caracteres do campo: " + getReferenceNameElement(element));					
			}

		} catch (Exception e) {
			genericFail(e.getMessage(), "Length = '" + length + "'", "Erro ao tentar interagir com elemento - " + getReferenceNameElement(element), e);
		}
	}

	/**
	 * Validador de texto em alerta nativo do navegador	 
	 *  
	 * @param valorCheck - Valor esperado
	 */
	protected void validateAlert(String alertText) {
		try {
			String actual = getDriver().switchTo().alert().getText();
			getSoft().setValidate(actual, alertText)
				.assertTrue(actual.contains(alertText), "Validação do texto na mensagem de alerta: ");	

		} catch (Exception e) {
			genericFail(e.getMessage(), alertText, "Erro ao tentar interagir com componente Alert: ", e);
		}
	}

	/**
	 * Verifica a existencia de popup e alerts
	 */
	public void checkAlert() {
		if (!StringUtils.containsIgnoreCase(getDriver().toString(), "android")) {
			try {
				getDriver().switchTo().alert().getText();
				throw new AssertionError(
						"Alerta ou Popup indevido. Mensagem: " + getDriver().switchTo().alert().getText());

			} catch (Exception e) {
				Log.info("No pop-up or alert detected!");
			}
		}
	}

	/**
	 * Validador de jsonSchema com schema String
	 * 
	 * @param schemaName
	 * @param schema
	 * @return
	 */
	public void validateJsonSchemaString(String schema, String schemaName) {
		try {
			validateSchema(mapper.readTree(schema), schemaName);
		} catch (Exception e) {
			genericFail(e.getMessage(), schema, "Falha na validação do JsonSchema Schema: '" + schemaName + "'", e);
		} 
	}

	/**
	 * Validador de jsonSchema com schema por variável
	 * 
	 * @param schemaName
	 * @param schema
	 * @return
	 */
	public void validateJsonSchema(String file, String schemaName) {
		try {
			validateSchema(mapper.readTree(FileUtil.getContentToString(Diretorios.getPathArquivo(file))).path(schemaName), file + " |  Schema: " + schemaName);
		} catch (Exception e) {
			genericFail(e.getMessage(), file, "Falha na validação do JsonSchema Schema: '" + schemaName + "'", e);
		} 
	}

	/**
	 * Validador de jsonSchema com aquivo Json
	 *
	 * @param schema json file
	 * @return
	 */

	public void validateJsonSchema(String file) {
		try {	
			validateSchema(mapper.readTree(FileUtil.getContentToString(Diretorios.getPathArquivo(file))), file);
		} catch (Exception e) {
			genericFail(e.getMessage(), file, "Falha na validação do JsonSchema File: '" + file + "'", e);
			Allure.addAttachment("Erro_JsonSchema: " + file, e.getMessage());
		} 
	}

	/**
	 * Encapsulamento para validar schema genericamente
	 * @param schemaNode
	 * @param fileOrName
	 * @throws JsonProcessingException 
	 * @throws JsonMappingException 
	 */
	private void validateSchema(JsonNode schemaNode, String fileOrName) throws JsonMappingException, JsonProcessingException {
		JsonSchemaCheckVersion.enforceAdditionalProperties(schemaNode);
		JsonSchema schema = JsonSchemaCheckVersion.getJsonSchemaFactory(schemaNode).getSchema(schemaNode);	
		schema.initializeValidators();

		OutputUnit result = schema.validate(mapper.readTree(getResponse().asString()).toString(), InputFormat.JSON, OutputFormat.LIST, 
				executionContext ->	executionContext.getExecutionConfig().setFormatAssertionsEnabled(true));

		if(!result.isValid()) {
			step("Validação do JsonSchema File: '" + fileOrName + "' - Total de Campos com Falhas: " + result.getDetails().size(), Status.FAILED);     
			result.getDetails().forEach(erros -> {
				erros.getErrors().entrySet().forEach(erro -> {
					getSoft().setValidate(erro)   
						.assertTrue(false, "Validação do Path:" + erros.getInstanceLocation());	
				});
			});

			step(step ->{
				step.name("Schema Validate Result");
				Allure.addAttachment("Detalhamento Completo", result.getDetails().toString());
			});

		}else{
			getSoft().setValidate("JsonSchema '"+ fileOrName+ "'. Validado com Sucesso")   
				.assertTrue(true, "Validação do JsonSchema File: '" + fileOrName + "'");
		}
	}

	/**
	 * Validador de Status Code	 
	 *  
	 * @param expected - referencia a ser comparada com a mensagem
	 */
	public void validateStatusCode(int expected) {
		try {
			validateEquals(getResponse().getStatusCode(), expected, "Validação do StatusCode");

		} catch (Exception e) {
			genericFail(e.getMessage(), expected, "Falha na validação do Status Code", e);
		}
	}

	/**
	 * Validador de Status Code
	 * 
	 * @param expected - referencia a ser comparada com a mensagem
	 */
	public void validateStatusMessage(String expected) {
		try {
			validateContains(getResponse().getStatusLine(), expected, "Validação da Mensagem de Status");

		} catch (Exception e) {
			genericFail(e.getMessage(), expected, "Falha na validação da Mensagem de Status", e);
		}
	}

	/**
	 * Validador de campos do Header
	 * 
	 * @param headerName - campo a ser validado do header
	 * @param expected   - campo a ser comparado com o campo da mensagem
	 */
	public void validateHeaders(String headerName, String expected) {
		try {
			validateContains(getResponse().getHeader(headerName), expected, "Validação do campo do Header: '" + headerName + "'");

		} catch (Exception e) {
			genericFail(e.getMessage(), expected, "Falha na validação do campo do Header: '" + headerName + "'", e);
		}
	}

	/**
	 * Validador de Body (completo)
	 * 
	 * @param expected - referencia a ser comparada com a mensagem
	 */
	public void validateBody(String expected) {
		validateBodyAttributes(".", expected, "Validação do Body (Completo)");
	}

	/**
	 * Validador de atributos do Body
	 * 
	 * @param attribute
	 * @param expected
	 * @param description
	 * @return
	 */
	public void validateBodyAttributes(String attribute, Object expected, String ... description) {
		validateJSON(getResponse().getBody().jsonPath(), attribute, expected, description);
	}	

	/**
	 * Validador body com lista usando map
	 * @param msg
	 */
	public void validateBodyAttributes_Map(Map<String, String> msg) {
		msg.entrySet().iterator().forEachRemaining(map -> {
			validateBodyAttributes(map.getKey(), map.getValue());
		});
	}

	/**
	 * Validador de body com lista usando Json
	 * @param json
	 */
	public void validateBodyAttributes_Map(JsonPath json) {
		validateBodyAttributes_Map(json.getMap("."));
	}

	/**
	 * Validador de atributos do Body não estão vazios
	 * 
	 * @param attribute - campo a ser validado
	 */
	public void validateBodyAttributes_NotEmpty(String attribute) {		
		try {
			String actual = getResponse().getBody().jsonPath().getString(attribute);
			getSoft().setValidate(actual, attribute + ":  NOT EMPTY")
				.assertFalse(getResponse().getBody().jsonPath().getString(attribute).isEmpty(), "Valida se atributo do Body: '" + attribute + "' não está vazio");

		} catch (Exception e) {
			genericFail(e.getMessage(), attribute, "Falha na validação do atributo do Body: '" + attribute + "'", e);
		}
	}

	/**
	 * Validador de atributos do Body não estão vazios
	 * 
	 * @param xmlObject - objeto do response que contem XML
	 * @param xmlPath - caminho do XML (estrutura de árvore) que resultará em um valor a ser comparado
	 */
	public void validateBodyAttributesXML_NotEmpty(String xmlObject, String xmlPath) {
		String[] attribute = xmlPath.split("\\.");	
		try {
			XmlPath actual = new XmlPath(getResponse().getBody().jsonPath().get(xmlObject).toString());
			getSoft().setValidate(actual, attribute[attribute.length - 1] + ":  NOT EMPTY")
				.assertFalse(actual.get(xmlPath).toString().isEmpty(), "Verificar se atributo: '" + attribute[attribute.length - 1] + "' do XML não está vazio");

		} catch (Exception e) {
			genericFail(e.getMessage(), xmlPath, "Falha na validação do atributo XML do Body", e);
		}
	}


	/**
	 * Validador de atributos do Body de um XML
	 * 
	 * @param xmlObject - objeto do response que contem XML
	 * @param xmlPath - caminho do XML (estrutura de árvore) que resultará em um valor a ser comparado
	 * @param expected  - valor a ser comparado com o campo do XML
	 */
	public void validateBodyAttributes_XML(String xmlObject, String xmlPath, String expected) {
		String[] attribute = xmlPath.split("\\.");		
		try {
			XmlPath actual = new XmlPath(getResponse().getBody().jsonPath().get(xmlObject).toString());
			getSoft().setValidate(actual, expected)
				.assertTrue(actual.get(xmlPath).toString().contains(expected), "Validação do atributo: '" + attribute[attribute.length - 1] + "'  do XML");

		} catch (Exception e) {
			genericFail(e.getMessage(), xmlPath, "Falha na validação do atributo XML do Body", e);

		}		
	}	

	/**
	 * Validador de atributos do Body contidos em objeto List
	 * 
	 * @param attribute - campo a ser validado da resposta
	 * @param baseline  - valor a ser comparado com o campo da resposta
	 */
	public void validateBodyAttributes_List(List<?> baseline, String attribute) {			
		validateLists(getResponse().getBody().jsonPath().getList(attribute), baseline, "Validação do atributo do Body: '" + attribute + "'");
	}

	/**
	 * Validador de body com Json externo
	 * @param jsonAtual
	 * @param jsonEsperado
	 */
	public void validateJSON(JsonPath jsonAtual, JsonPath jsonEsperado) {
		jsonEsperado.getMap(".").entrySet().iterator().forEachRemaining(map -> {
			validateJSON(jsonAtual, map.getKey().toString(), map.getValue().toString());
		});
	}	

	/**
	 * Validador de atributos do Body de um JSON
	 * 
	 * @param json      - valor a ser comparado com o campo da baseline
	 * @param attribute - campo a ser validado
	 * @param baseline  - valor a ser comparado com o campo da mensagem
	 * @param description
	 */
	public void validateJSON(JsonPath json, String attribute, Object jsonExpected, String ... description) {
		JsonNode actual = null, expected = null;
		try {
			actual = mapper.valueToTree(json.get(attribute));
			expected = mapper.valueToTree(jsonExpected);
			validateEquals(actual, expected, description.length>0 ? description[0] : "Validação do atributo: '" + attribute + "'");

		} catch (Exception e) {
			genericFail(e.getMessage(), expected, "Falha na validação do atributo: '" + attribute + "'", e);
		}
	}
	
	/**
	 * Validador Json com elementos Json filhos
	 * 
	 * @param jsonActual
	 * @param jsonExpected
	 * @param attribute
	 * @param description
	 */
	public void validateJSON_Childs(JsonPath jsonActual, JsonPath jsonExpected, String attribute, String ... description) {		
		step("Validação de lista de elementos e valores", (step) ->{
			try {
				ArrayNode actual = (ArrayNode)mapper.valueToTree(jsonActual.get(attribute)),
						expected = (ArrayNode)mapper.valueToTree(jsonExpected.get(attribute));
	
				for (JsonNode expectedElement : expected) {
		            boolean found = false;
		            for (int i = 0; i < actual.size(); i++) {
		                if (expectedElement.equals(actual.get(i))) {
		                    validateEquals(actual.get(i), expectedElement, description.length > 0 ? description[0] : "Validação do Json Element - Count: ");
		                    actual.remove(i);
		                    found = true;
		                    break;
		                }
		            }
		            if (!found) {
		                genericFail("ELEMENTO NÃO LOCALIZADO", expectedElement, "Falha " + (description.length > 0 ? description[0] : "ao tentar localizar parte do Json"), new Throwable("Valor não encontrado"));
		            }
		        }
	
				if(!actual.isEmpty()) {
					actual.forEach(actualElement ->{
						genericFail("Elemento: " + actualElement, "Apresentado indevidamente", "Campos apresentados indevidamente", new Throwable("Valores incorretos"));					
					});
				}
			} catch (Exception e) {
				genericFail(e.getMessage(), jsonExpected, "Falha na validação do Json Element: '" + attribute + "'", e);
	
			}
		});
	}

	/**
	 * Validador de Objetos genéricos - Atual X Esperado
	 * 
	 * @param descricao
	 * @param value
	 * @param base
	 */
	protected void validateEquals(Object actual, Object expected, String ... description) {
		try {
			getSoft().setValidate(actual, expected)
				.assertEquals(actual, expected, description.length>0 ? description[0] : "Validação de valores");	

		} catch (Exception e) {
			genericFail(e.getMessage(), expected, "Falha ao tentar comparar valores", e);
		}
	}

	/**
	 * Validador de Objetos genéricos - Atual X Esperado
	 * 
	 * @param descricao
	 * @param value
	 * @param base
	 */
	protected void validateContains(Object actual, Object expected, String ... description) {
		try {
			getSoft().setValidate(actual, expected)
				.assertTrue(actual.toString().contains(expected.toString()), description.length>0 ? description[0] : "Validação de valores");	

		} catch (Exception e) {
			genericFail(e.getMessage(), expected, "Falha ao tentar comparar valores", e);
		}
	}    

	/**
	 * Validador para checar se Lista contém um objeto específico     * 
	 * @param actual
	 * @param expected
	 * @param description
	 */
	protected void validateListContains(List<Object> actual, Object expected, String ... description) {
		try {   
			getSoft().setValidate(actual, expected)
				.assertTrue(actual.contains(expected), description.length>0 ? description[0] : "Validação dos valores contidos na Lista");

		} catch (Exception e) {
			genericFail(e.getMessage(), expected, "Falha ao validar lista", e); 
		}
	}

	/**
	 * Validador de listas genéricas 
	 * 
	 * @param actual
	 * @param expecteds
	 */
	protected void validateLists(List<?> actual, List<?> expecteds, String ... description) {
		List<?> listActual = Lists.newArrayList(actual),
				listEspecteds = Lists.newArrayList(expecteds);
		step("Validação de lista de elementos e valores", (step) ->{
			listEspecteds.stream().forEach(expected -> {
				if(listActual.contains(expected)) {
					getSoft().setValidate(listActual.stream().filter(c -> c.equals(expected)).findAny().get().toString(), expected)
						.assertTrue(true,  description.length>0 ? description[0] : "Validação do campo: '" + expected + "'");
					listActual.remove(expected);

				}else {
					genericFail("<NÃO LOCALIZADO>", expected, "Falha " + (description.length>0 ? description[0] : ("ao tentar localizar: '" + expected + "'")), new Throwable("Valor não encontrado"));
				}
			});

			if(!listActual.isEmpty()) {
				genericFail("Lista: " + listActual, listEspecteds, "Campos apresentados indevidamente", new Throwable("Valores incorretos"));
			}
		});
	}

	/**
	 * Validador de conteudo de WebElements por Expressoes Regulares
	 * 
	 * @param pattern
	 * @param element
	 * @param attribute
	 */
	protected void validateMatch(WebElement element, String attribute, Padrao pattern) {
		try {
			String actual = element.getDomProperty(attribute).replace("	", "");
			getSoft().setValidate(actual, "Padrao = '" + pattern.name() + "'")
				.assertTrue(pattern.getRegex().matcher(actual).find(), "Validação do campo: " + getReferenceNameElement(element));

		} catch (Exception e) {
			genericFail(e.getMessage(), "Padrao = '" + pattern + "'", "Erro ao tentar interagir com elemento - " + getReferenceNameElement(element), e);
		}
	}

	/**
	 * Validador de valores por Regex"
	 * 
	 * @param descricao
	 * @param value
	 * @param base
	 */
	protected void validateMatch(Object actual, Object pattern, String ... description) {
		try {
			getSoft().setValidate(actual, pattern)
				.assertTrue(actual.toString().matches(pattern.toString()), description.length>0 ? description[0] : "Validação de valores por Regex");	
		} catch (Exception e) {
			genericFail(e.getMessage(), pattern, "Falha ao tentar comparar valores", e);
		}
	}

	/**
	 * Encapsulamento das Falhas genericas 
	 * 
	 * @param actual
	 * @param expected
	 * @param description
	 * @param realCause
	 */
	private void genericFail(Object actual, Object expected, String description, Throwable realCause) {
		getSoft().setValidate(actual, expected)
			.assertTrue(false, description);
		Log.info(description + "\n\n" + realCause.getMessage());
		
	} 

	/**
	 * Retorna o nome referencial do objeto definido no pageObject
	 * 
	 * @param elemento
	 * @return String com nome do elemento definido na PageObject
	 */
	protected String getReferenceNameElement(WebElement elemento) {
		return extractor.getReferenceNameElement(elemento); 
	}

	/**
	 * Retorna o objeto response 
	 * @return
	 */
	public Response getResponse() {
		return response.get();
	}

	/**
	 * Define a response
	 * @param responseOriginal
	 */
	public void setResponse(Response responseOriginal) {
		response.set(responseOriginal);
	}

	/**
	 * Obtém o valor da variável de ambiente configurada para a thread atual.
	 * @return o valor da variável de ambiente para a thread corrente.
	 */
	public static String getEnvironment() {
		return environment.get();
	}

	/**
	 * Define o valor da variável de ambiente para a thread atual.
	 * @param env valor do ambiente para a thread corrente.
	 */
	public static void setEnvironment(String... env) {
		if(env.length == 0) return;
		environment.set(StringUtils.isNotEmpty(env[0]) ? "." + env[0]: "");
	}

}
