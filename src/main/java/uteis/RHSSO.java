package uteis;

import java.net.URI;
import java.util.Arrays;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import asserts.CheckPoint;
import entity.Usuario;
import exception.AutomacaoBusinessException;
import io.qameta.allure.Allure;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import manager.api.Request;

public class RHSSO{
	private String AMBIENTE, AUTH_URL, AUTH_PATH, RHSSO_API_PATH, RHSSO_URL, RHSSO_WEB_PATH;
	private Map<String, String> DADOSPERFIL;
	public String action, code;
	Map<String, String> cookies;
	public static Properties PROPS = CheckPoint.PROPS;
	private Request request = new Request().createRequest(false);
	
	/**
	 * MAP USADO PARA PASSAR PARAMETROS + O AMBIENTE
	 * 
	 * @param user
	 * @param ambiente
	 */
	public RHSSO(Usuario user, String ambiente) {
		setAmbiente(ambiente);
		setRHSSO();
		DADOSPERFIL = user.getDados();
	}

	public RHSSO(String... ambiente) {
		setAmbiente(ambiente);
		setAUTH();
		setRHSSO();
	}	
	
	private void setRHSSO() {
		RHSSO_URL = PROPS.getProperty("rhsso.url" + AMBIENTE);
		RHSSO_WEB_PATH = PROPS.getProperty("rhsso.web.path" + AMBIENTE);
		RHSSO_API_PATH = PROPS.getProperty("rhsso.api.path" + AMBIENTE);
	}
	
	private void setAUTH() {
		AUTH_PATH = PROPS.getProperty("auth.path" + AMBIENTE);
		AUTH_URL = PROPS.getProperty("auth.url" + AMBIENTE);
	}
	
	private void setAmbiente(String... ambiente) {
		AMBIENTE = ambiente.length>0 && !ambiente[0].isBlank() ? ((ambiente[0].startsWith(".")) ? ambiente[0] : "." + ambiente[0]) : "";
	}


	/**************************************************************************************************************************************************
	 * 
	 * AUTH TOKEN com Certificado
	 * 
	 **************************************************************************************************************************************************/
	/**
	 * Obtem dados do token de autenticacao com Certificado -
	 * Parametros de configuracao padrao:
	 *  client_id, grant_type e scope.* 
	 * 
	 * @param pathCertificate
	 * @param keyStorePassword
	 * @param parametersMap
	 * @return jsonPath
	 */
	public JsonPath getTokenCertificado(String pathCertificate, String keyStorePassword, Map<String,String> parametersMap, boolean ... createRequest) {
		try {
			checkCreateRequest(createRequest);		
			request.addCertificate(pathCertificate, keyStorePassword)
				.baseUri(AUTH_URL)
				.setContentType(ContentType.URLENC)
				.setFormParams(parametersMap)
				.wait(() -> request.post(AUTH_PATH).getResponse().getStatusCode() <500 || getResponse().getStatusCode() > 511);
			return getResponse().getBody().jsonPath();
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Erro ao obter Token com Cerificado: " + pathCertificate
					+ "\n========= Resposta: " + errorMessage(), e);
		}
	}	
	
	/**************************************************************************************************************************************************
	 * 
	 * RHSSO - API
	 * 
	 **************************************************************************************************************************************************/	
	/**
	 * Obtem dados do token de autenticacao no RH-SSO -
	 * Parametros de configuracao padrao:
	 *  client_id, grant_type e scope.* 
	 * @param parametersMap
	 * @return jsonPath
	 */
	public JsonPath getTokenRHSSO_API(Map<String,String> parametersMap, boolean ... createRequest) {
		Map<String,String> map = getMapParams(parametersMap);
		try {
			checkCreateRequest(createRequest);		
			request.baseUri(RHSSO_URL)
				.setContentType(ContentType.URLENC)
				.setFormParams(map)
				.wait(() -> request.post(RHSSO_API_PATH).getResponse().getStatusCode() <500 || getResponse().getStatusCode() > 511);
			return getResponse().jsonPath();
		} catch (Exception e) {
			throw new AutomacaoBusinessException(
					"Erro ao obter token rh-sso: Dados de Acesso: " + map.get("username") + "\n========= Resposta: " + errorMessage(), e);
		}
	}
	
	/**************************************************************************************************************************************************
	 * 
	 * RHSSO - WEB
	 * @param params 
	 * 
	 **************************************************************************************************************************************************/
	private String getAction(Map<String,String> parametersMap, boolean ... createRequest) {
		try {
			checkCreateRequest(createRequest);
			request.baseUri(RHSSO_URL)
				.setContentType(ContentType.URLENC)
				.setQueryParams(parametersMap)
				.wait(() -> request.get(RHSSO_WEB_PATH).getResponse().getStatusCode() <500 || getResponse().getStatusCode() > 511);
			cookies = getResponse().cookies();
			Document doc = Jsoup.parse(getResponse().getBody().asString());
			return doc.getElementsByAttributeValue("id", "kc-form-login").attr("action");
		} catch (Exception e) {
			throw new AutomacaoBusinessException(
					"Erro ao obter Action: Dados de Acesso: " + DADOSPERFIL.get("username") + "\n========= Resposta: " + errorMessageWeb(), e);
		}
	}
	
	/**
	 * Gera URL de autenticacao do RH-SSO -
	 * Parametros de configuracao padrao:
	 *  client_id, redirect_uri, getResponse()_type e scope* 
	 * @param parametersMap
	 * @return URL
	 */
	public URI getTokenRHSSO(Map<String,String> parametersMap, boolean ... createRequest) {
		try {
			URI authURL = new URI(getAction(parametersMap));
			checkCreateRequest(createRequest);
			request.enableRedirects(false)
				.encodingEnabled(false)
				.baseUri(authURL.getScheme() + "://" + authURL.getHost())
				.setQueryParams(parseQueryParams(authURL.getQuery()))
				.setContentType(ContentType.URLENC)
				.setFormParams(DADOSPERFIL)
				.setCookies(cookies)
				.wait(() -> request.post(authURL.getPath()).getResponse().getStatusCode() <500 || getResponse().getStatusCode() > 511);
			return URI.create(getResponse().getHeader("Location").toString());
		} catch (Exception e) {
			throw new AutomacaoBusinessException(
					"Erro ao obter Token RH-SSO: " + DADOSPERFIL.get("username") + "\n========= Resposta: " + errorMessageWeb(), e);
		}
	}

	/**************************************************************************************************************************************************
	 * 
	 * Metodos de Apoio
	 * 
	 **************************************************************************************************************************************************/
	/**
	 * Retorna mensagem de erro tratada
	 * @return
	 */
	private String errorMessage() {
		try {
			return ((getResponse() == null) || (getResponse().getBody().asString().isEmpty()))
					? "NULL (Mensagem nula, em branco ou ausencia de resposta) "
					: getResponse().getBody().jsonPath().getString("erro.mensagem");
		} catch (Exception e) {
			Allure.addAttachment("ERRO Token", getResponse().body().htmlPath().prettify());
			return getResponse().getStatusLine();
		}
	}

	private static Map<String, String> parseQueryParams(String query) {
		return Arrays.stream(query.split("&"))
			.map(param -> param.split("="))
			.collect(Collectors.toMap(
					keyValue -> keyValue[0], keyValue -> keyValue.length > 1 ? keyValue[1] : ""	));
	}
	
	private String errorMessageWeb() {
		try {
			Document doc = Jsoup.parse(getResponse().getBody().asString());
			return ((getResponse() == null) || (getResponse().getBody().asString().isEmpty()))
					? "NULL (Mensagem nula, em branco ou ausencia de resposta) "
					: doc.select(PROPS.getProperty("locator.html.error", "[id*='kc-content-wrapper'] > div:not([id='kc-form'])")).text();
		} catch (Exception e) {
			Allure.addAttachment("ERRO Token", getResponse().body().htmlPath().prettify());
			return getResponse().getStatusLine();
		}
	}
	
	public Response getResponse() {
		return request.getResponse();
	}
	
	private void checkCreateRequest(boolean ... createRequest) {
	    if (createRequest.length == 0 || createRequest[0]) {
	        request.createRequest(false);
	    }
	}
	
	public Request getRequest() {
		return request;
	}
	
	private Map<String, String> getMapParams(Map<String, String> parametersMap) {
	    if (DADOSPERFIL != null) {
	    	parametersMap.putAll(DADOSPERFIL);
	    }
	    return parametersMap;
	}

}