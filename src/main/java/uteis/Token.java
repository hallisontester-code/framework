package uteis;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.lang.ArrayUtils;
import org.apache.http.HttpHeaders;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import entity.Usuario;
import exception.AutomacaoBusinessException;
import io.qameta.allure.Allure;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import manager.api.Request;
import manager.driver.DriverManagerFactory;

public class Token{
	private String ambiente;
	private String SERVICE;
	private String SERVICE_WEB;
	private String USERNAME;
	private String PASSWORD;
	private String COOPERATIVA;
	private String ID_INSTITUICAO;
	private String API_MANAGER_HOST;
	private String API_MANAGER_URL;
	private String FORMULARIO;
	private String APPLICATION;
	private String CAS_URL;
	private String CAA_HOST;
	private String AUTH_URL;
	private String AUTH_PATH;
	private String BASIC;
	private String WEB_URL;
	private String WEB_PATH;
	private String WEB_PATH_TOKEN;
	private String REDIRECT_URI;
	private String CLIENT_ID;
	private String CLIENT_SECRET;
	private String VERSAO_HASH;
	private String SCOPE;
	private String GRANT_TYPE;
	public String location, tgt, st, tokenSSO, access_token, resposta, code, ACCESS_TOKEN_PERMISSION, AUTH_HOM, app;
	public static String uriServiceFirstAcess = null;
	public JsonPath accessToken, infConta, ACCESS_TOKEN_GW, ACCESS_TOKEN_RHSSO;
	public String access_token_app;
	private Request request = new Request().createRequest(false);

	Map<String, Object> map = new HashMap<String, Object>();

	/**
	 * Construtor usado em acesso com certificado
	 */
	public Token() {
		this.API_MANAGER_HOST = DriverManagerFactory.PROPS.getProperty("apimanager_host");
		this.CAS_URL = DriverManagerFactory.PROPS.getProperty("cas.url");
		this.CAA_HOST = DriverManagerFactory.PROPS.getProperty("caa_host");
		this.AUTH_URL = DriverManagerFactory.PROPS.getProperty("auth.url");
		this.AUTH_PATH = DriverManagerFactory.PROPS.getProperty("auth.path");
		this.SERVICE = DriverManagerFactory.PROPS.getProperty("service");
		this.BASIC = DriverManagerFactory.PROPS.getProperty("basic");
		this.REDIRECT_URI = DriverManagerFactory.PROPS.getProperty("redirect_uri");
		this.WEB_URL = DriverManagerFactory.PROPS.getProperty("web_url");
		this.GRANT_TYPE = DriverManagerFactory.PROPS.getProperty("grant_type");
		this.CLIENT_ID = DriverManagerFactory.PROPS.getProperty("client_id");
		this.CLIENT_SECRET = DriverManagerFactory.PROPS.getProperty("client_secret");
		this.SCOPE = DriverManagerFactory.PROPS.getProperty("scope");
	}

	/**
	 * MAP USADO PARA PASSAR PARAMETROS CONFORME NECESSIDADE DO PROJETO
	 * 
	 * @param map
	 */
	public Token(Map<String, Object> map) {
		this.map = map;
		this.API_MANAGER_HOST = DriverManagerFactory.PROPS.getProperty("apimanager_host");
		this.CAS_URL = DriverManagerFactory.PROPS.getProperty("cas.url");
		this.CAA_HOST = DriverManagerFactory.PROPS.getProperty("caa_host");
		this.AUTH_URL = DriverManagerFactory.PROPS.getProperty("auth.url");
		this.AUTH_PATH = DriverManagerFactory.PROPS.getProperty("auth.path");
		this.SERVICE = DriverManagerFactory.PROPS.getProperty("service");
		this.BASIC = DriverManagerFactory.PROPS.getProperty("basic");
		this.WEB_URL = DriverManagerFactory.PROPS.getProperty("web_url");
		this.WEB_PATH = DriverManagerFactory.PROPS.getProperty("web_path");
		this.WEB_PATH_TOKEN = DriverManagerFactory.PROPS.getProperty("web_path_token");
		this.REDIRECT_URI = DriverManagerFactory.PROPS.getProperty("redirect_uri");
		this.CLIENT_ID = DriverManagerFactory.PROPS.getProperty("client_id");
		this.CLIENT_SECRET = DriverManagerFactory.PROPS.getProperty("client_secret");
		this.SCOPE = DriverManagerFactory.PROPS.getProperty("scope");
		this.GRANT_TYPE = DriverManagerFactory.PROPS.getProperty("grant_type");		
	}

	/**
	 * MAP USADO PARA PASSAR PARAMETROS + O AMBIENTE
	 * 
	 * @param user
	 * @param ambiente
	 */
	public Token(Usuario user, String ambiente) {
		this.ambiente = ambiente;
		this.USERNAME = user.getLogin();
		this.PASSWORD = user.getPassword();
		this.COOPERATIVA = user.getDados().get("cooperativa");
		this.ID_INSTITUICAO = user.getDados().get("instituicao");
		this.CAS_URL = String.format(DriverManagerFactory.PROPS.getProperty("cas.url"), this.ambiente);
		this.SERVICE_WEB = String.format(DriverManagerFactory.PROPS.getProperty("web.url"), this.ambiente);
		this.API_MANAGER_URL = DriverManagerFactory.PROPS.getProperty("api_manager.url." + this.ambiente);
		this.APPLICATION = DriverManagerFactory.PROPS.getProperty("application." + this.ambiente);
		this.FORMULARIO = DriverManagerFactory.PROPS.getProperty("formulario");
		this.AUTH_URL = DriverManagerFactory.PROPS.getProperty("auth.url");
		this.AUTH_PATH = DriverManagerFactory.PROPS.getProperty("auth.path");
	}	

	public void setCLIENT_ID(String cLIENT_ID) {
		CLIENT_ID = cLIENT_ID;
	}

	/**************************************************************************************************************************************************
	 * 
	 * TOKEN com Certificado
	 * 
	 **************************************************************************************************************************************************/
	/**
	 * Obtem Acess Token com Certificado
	 * 
	 * @param baseUri
	 * @param path
	 * @param params
	 */
	public String getTokenCert(String pathCertificate, String keyStorePassword, String...scope ) {
		Map<String, String> mapService = new HashMap<String, String>();
		mapService.put("grant_type", this.GRANT_TYPE);
		mapService.put("client_id", this.CLIENT_ID);
		mapService.put("scope", ArrayUtils.isEmpty(scope) ? this.SCOPE :scope[0]);
		try {
			request.addCertificate(pathCertificate, keyStorePassword)
				.baseUri(this.AUTH_URL)
				.setContentType(ContentType.URLENC)
				.setFormParams(mapService)
				.wait(() -> request.post(this.AUTH_PATH).getResponse().getStatusCode() == 200);
			access_token = getResponse().getBody().jsonPath().getString("access_token");
			return access_token;
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Erro ao obter Token com Cerificado: " + pathCertificate
					+ "\n========= Resposta: " + errorMessage(), e);
		}
	}

	/**************************************************************************************************************************************************
	 * 
	 * CAS
	 * 
	 **************************************************************************************************************************************************/

	/**
	 * Obtem TGT CAS
	 * 
	 * @param baseUri
	 * @param path
	 * @param params
	 */
	public void getTGT(String baseUri, String path, Map<String, String> params) {
		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.URLENC)
				.setParams(params)
				.wait(() -> request.post(path).getResponse().getStatusCode() == 201);
			location = getResponse().getHeader("Location").replaceAll("http", "https");
			tgt = location.replaceAll(".*?\\/", "");
		} catch (Exception e) {
			throw new AutomacaoBusinessException(
					"Erro ao obter TGT: Dados de Acesso: " + getMap() + "\n========= Resposta: " + errorMessage(), e);
		}
	}

	/**
	 * Obtem ST CAS
	 * 
	 * @param params
	 * @return
	 */
	public String getST(String params) {
		try {
		 request.createRequest(false)
				.baseUri(location)
				.setContentType(ContentType.URLENC)
				.setFormParams("service", params) 
				.wait(()-> request.post().getResponse().getStatusCode() == 200);
			st = obterStringRegex("<tag0:body>(.*?)</tag0:body>", getResponse().prettyPeek().asString());
			return Token.uriServiceFirstAcess = this.CAS_URL + "/cookie/tickets/service?service=" + this.SERVICE_WEB + "&ticket=" + st;
		} catch (Exception e) {
			throw new AutomacaoBusinessException(
					"Erro ao obter ST: Dados de Acesso: " + getMap() + "\n========= Resposta: " + errorMessage(), e);
		}
	}
	
	/**
	 * Obtem a primeira substring que corresponde ao padrao especificado por uma regex.
	 * <p>
	 * Se houver correspondencia, retorna o conteúdo do primeiro grupo capturado, 
	 * removendo espacos em branco das extremidades. Caso contrario, retorna o texto original.
	 *
	 * @param regex o padrao regex para correspondencia.
	 * @param text  o texto de entrada onde a regex sera aplicada.
	 * @return a substring correspondente ao primeiro grupo capturado ou o texto original se nenhuma correspondencia for encontrada.
	 */
	public String obterStringRegex(String regex, String text) {
		Pattern pattern = Pattern.compile(regex);
		Matcher matcher = pattern.matcher(text);
		if (matcher.find()) {
			return matcher.group(1).trim();
		}                                                                                                                                    
		return text;
	}

	/**
	 * Obtem AccessToken
	 * 
	 * @return
	 */
	public String getAccessToken() {

		try {
			request.createRequest(false)
				.addHeader(HttpHeaders.AUTHORIZATION.toString(), this.BASIC)
				.baseUri(this.API_MANAGER_HOST)
				.setContentType(ContentType.URLENC)
				.setFormParams("grant_type", "st", "ST", st, "service", this.SERVICE)
				.wait(() -> request.post("token").getResponse().getStatusCode() == 200);
			accessToken = getResponse().jsonPath();
			return getResponse().getBody().jsonPath().getString("access_token");
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao obter AccessToken: " + errorMessage(), e);
		}
	}

	/**************************************************************************************************************************************************
	 * 
	 * PIX
	 * 
	 **************************************************************************************************************************************************/

	/**
	 * Obtem ST PIX
	 * 
	 * @param baseUri
	 * @param path
	 * @param params
	 * @return
	 */
	public String getST(String baseUri, String path, String params) {
		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.URLENC)
				.setFormParams("service", params)
				.wait(() -> request.post(path).getResponse().getStatusCode() == 200);
			return st = getResponse().getBody().asString();
		} catch (Exception e) {
			throw new AutomacaoBusinessException(
					"Erro ao obter ST: Dados de Acesso: " + getMap() + "\n========= Resposta: " + errorMessage(), e);
		}
	}

	/**
	 * Obtem AccessToken PIX
	 * 
	 * @param poupanca
	 * @return
	 */
	public String getAccessToken(boolean... poupanca) {

		Object dadospoupanca = null;
		if (poupanca.length > 0) {
			dadospoupanca = poupanca[0];
		}
		try {
			request.createRequest(false)
				.addHeader(HttpHeaders.AUTHORIZATION.toString(), this.BASIC)
				.baseUri(this.API_MANAGER_HOST)
				.setContentType(ContentType.URLENC)
				.setFormParams("grant_type", "st", "service", this.SERVICE, "ST", st, "dadospoupanca", dadospoupanca)
				.wait(() -> request.post("token").getResponse().getStatusCode() == 200);
			accessToken = getResponse().jsonPath();
			return getResponse().getBody().jsonPath().getString("access_token");
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao obter AccessToken: " + errorMessage(), e);
		}
	}

	/**
	 * Obtem informacoes da Conta
	 * 
	 * @param params
	 * @return
	 */
	public JsonPath getInformacoesConta(Map<String, String> params) {
		try {
			request.createRequest(false)
				.baseUri(this.CAA_HOST)
				.setQueryParams(params)
				.wait(() -> request.get("caa/api/autenticacao/obterassociado").getResponse().getStatusCode() == 200);
			infConta = getResponse().jsonPath();
			return getResponse().getBody().jsonPath();
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao obter dados da Conta: " + errorMessage(), e);
		}
	}

	/**************************************************************************************************************************************************
	 * 
	 * PIS
	 * 
	 **************************************************************************************************************************************************/

	/**
	 * Obtem token SSO
	 * 
	 * @param baseUri
	 * @param path
	 * @return
	 */
	public String getSSO(String baseUri, String path) {
		getTokenCAS();
		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.URLENC)
				.addHeader(HttpHeaders.AUTHORIZATION, this.APPLICATION)
				.setFormParams("service", this.SERVICE_WEB, "ticket", st, "formulario", this.FORMULARIO)
				.post(path);
			tokenSSO = getResponse().getBody().jsonPath().get("token");
			return tokenSSO;
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao gerar token SSO: " + errorMessage(), e);
		}
	}

	/**
	 * Obtem bearer token
	 * 
	 * @param baseUri
	 * @param path
	 * @return
	 */
	public String getBearer_Token(String baseUri, String path) {
		getTokenCAS();
		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.URLENC)
				.addHeader(HttpHeaders.AUTHORIZATION, this.APPLICATION)
				.setFormParams("grant_type", "st", "ST", st, "service", this.SERVICE_WEB, "scope", "", "ssotoken", tokenSSO)
				.post(path);
			access_token = getResponse().getBody().jsonPath().get("access_token");
			return access_token;
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao gerar ACCESS_TOKEN: " + errorMessage(), e);
		}
	}

	/**************************************************************************************************************************************************
	 * 
	 * APIMANAGER
	 * 
	 **************************************************************************************************************************************************/

	/**
	 * Acessa a url de login do apimanager, obtem resposta com os dados necessarios
	 * para gerar o code
	 * 
	 * @param baseUri
	 * @param path
	 * @return
	 */
	public String getDadosAcesso(String baseUri, String path) {
		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.URLENC)
				.setParams("getResponse()_type", "code", "redirect_uri", this.REDIRECT_URI, "client_id", this.CLIENT_ID,
						"versaoHash", this.VERSAO_HASH, "scope", this.SCOPE)
				.get(path);
			resposta = getResponse().getBody().asString();
			return resposta;
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao obter dados de acesso: " + errorMessage(), e);
		}
	}

	/**
	 * Obtem o param code
	 * 
	 * @param baseUri
	 * @param path
	 * @return
	 */
	public String getCode(String baseUri, String path) {

		Document doc = Jsoup.parse(resposta);
		String uniqueToken = doc.getElementsByAttributeValue("name", "uniqueToken").attr("value");
		String sessionDataKey = doc.getElementsByAttributeValue("name", "sessionDataKey").attr("value");

		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.URLENC)
				.setParams("getResponse()_type", "code", "redirect_uri", this.REDIRECT_URI, "client_id", this.CLIENT_ID,
						"versaoHash", this.VERSAO_HASH, "scope", this.SCOPE, "uniqueToken", uniqueToken, "botaoEntrar",
						"Entrar", "login", "login", "tocommonauth", "true", "sessionDataKey", sessionDataKey)
				.setParams(getParams(map))
				.post(path);
			String location = getResponse().getHeader("Location");
			code = location.replace("&", "=").split("=")[1];
			return code;

		} catch (Exception e) {
			throw new AutomacaoBusinessException(
					"Erro ao obter o code: " + getResponse().getBody().jsonPath().getString("erro.mensagem"), e);
		}
	}

	/**************************************************************************************************************************************************
	 * 
	 **************************************************************************************************************************************************/

	/**
	 * Obtem AccessToken COBRANCA BANCARIA
	 * 
	 * @param baseUri
	 * @param path
	 * @return
	 */
	public String getAccessTokenCOB(String baseUri, String path) {
		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.URLENC)
				.addHeader(HttpHeaders.AUTHORIZATION.toString(), "Basic " + this.BASIC)
				.setFormParams("code", code, "grant_type", "authorization_code", "redirect_uri", this.REDIRECT_URI)
				.post(path);
		
			return getResponse().getBody().jsonPath().getString("access_token");
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao obter AccessToken: " + errorMessage(), e);
		}
	}

	/**
	 * Retorna token CAS
	 * 
	 * @return
	 */
	public String getTokenCAS() {
		getTGT(this.CAS_URL, "/v1/tickets", getMap());
		return getST(this.SERVICE_WEB);
	}

	/**
	 * Retorna token PIX
	 * 
	 * @param poupanca
	 * @return
	 */
	public String getTokenPIX(boolean... poupanca) {
		getInformacoesConta(getMap());
		getTGT(this.CAS_URL, "cas/v1/tickets", getParams(map));
		getST(this.CAS_URL, "cas/v1/tickets/" + tgt, this.SERVICE);
		return getAccessToken(poupanca);
	}

	/**
	 * Retorna token PIS
	 * 
	 * @return
	 */
	public String getBearerTokenCAS() {
		getSSO(this.CAS_URL, "/auth/token");
		return getBearer_Token(this.API_MANAGER_URL, "/token");
	}

	/**
	 * Retorna token COB
	 * 
	 * @return
	 */
	public String getTokenCOB() {
		getDadosAcesso(this.WEB_URL, "/oauth2/authorize");
		getCode(this.WEB_URL, "/oauth2/authorize");
		return getAccessTokenCOB(this.API_MANAGER_HOST, "/token");
	}

	/**
	 * Retorna token cas api
	 * 
	 * @return
	 */
	public String getAccessTokenCAS() {
		getTGT(this.CAS_URL, "/cas/v1/tickets", getParams(map));
		getST(this.CAS_URL, "/cas/v1/tickets/" + tgt, this.SERVICE);
		return getAccessToken();
	}

	/**
	 * Retorna usuario autenticado no apimanager
	 * 
	 * @return
	 */
	public String getAcessoApic() {
		getDadosAcesso(this.API_MANAGER_HOST, "/oauth2/authorize");
		getCode(this.API_MANAGER_HOST, "/oauth2/authorize");
		return Token.uriServiceFirstAcess = this.REDIRECT_URI + "?code=" + code;
	}

	/**
	 * Retorna mensagem de erro tratada
	 * 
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

	/**
	 * RETORNA DADOS DE ACESSO DO USUARIO	 * 
	 * @return
	 */
	public Map<String, String> getMap() {
		Map<String, String> mapInfo = new HashMap<String, String>();
		if (this.USERNAME != null) {
			mapInfo.put("username", this.USERNAME);
			mapInfo.put("password", this.PASSWORD);

			if (this.ID_INSTITUICAO != null) {
				mapInfo.put("idInstituicao", this.ID_INSTITUICAO);
				mapInfo.put("numeroCooperativa", this.COOPERATIVA);
				mapInfo.put("idUnidadeInstituicao", "0");
				mapInfo.put("numeroPac", "0");
			}
		} else {
			mapInfo.put("numcontacorrente", map.get("conta").toString());
			mapInfo.put("numcooperativa", map.get("cooperativa").toString());
			mapInfo.put("titularidade", map.get("titularidade").toString());
			mapInfo.put("canal", map.get("idCanal").toString());
			mapInfo.put("dadospoupanca", "true");
		}
		return mapInfo;
	}

	/**
	 * 
	 * @param params
	 * @return
	 */
	public Map<String, String> getParams(Map<String, Object> params) {
		Map<String, String> newMap = params.entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, e -> (String) e.getValue()));
		return newMap;
	}

	/**
	 * Retorna access_token para ser consumido pelo backend
	 * 
	 * @param baseUri
	 * @param path
	 * @return
	 */
	public String getAcessTokenAuthHom(String baseUri, String path) {
		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.URLENC)
				.setFormParams("client_id", this.CLIENT_ID, "client_secret", this.CLIENT_SECRET, "grant_type",
						this.GRANT_TYPE, "scope", this.SCOPE)
				.wait(() -> request.post(path).getResponse().getStatusCode() == 200);
			return access_token = getResponse().getBody().jsonPath().getString("access_token");
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao obter AccessToken do Auth-hom " + errorMessage(), e);

		}
	}

	/**
	 * Retorna access_token após o login
	 * 
	 * @param baseUri
	 * @param path
	 * @return
	 */
	public JsonPath getAcessTokenGW(String baseUri, String path) {
		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.JSON)
				.addHeader(HttpHeaders.AUTHORIZATION.toString(), "Bearer " + access_token, "client_id", this.CLIENT_ID)
				.wait(() -> request.post(getParams(map), path).getResponse().getStatusCode() == 200);
			return this.ACCESS_TOKEN_GW = getResponse().getBody().jsonPath();
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao obter AccessTokenGW" + errorMessage(), e);
		}
	}

	/**
	 * 
	 * Retorna o token de permissao aos menus da aplicacao Retaguarda Portal
	 * Developers
	 * 
	 * @param baseUri 
	 * @param path
	 * @return 
	 */
	public String getAccessTokenPermission(String baseUri, String path) {
		Map<String, String> accessTokenGW = new HashMap<String, String>();
		accessTokenGW.put("access_token", this.ACCESS_TOKEN_GW.get("access_token"));
		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.JSON)
				.addHeader(HttpHeaders.AUTHORIZATION.toString(), "Bearer " + access_token, "client_id", this.CLIENT_ID)
				.wait(() -> request.post(accessTokenGW, path).getResponse().getStatusCode() == 200);
			return ACCESS_TOKEN_PERMISSION = getResponse().getBody().jsonPath().getString("token").toString();
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao obter Token de Permissao: " + errorMessage(), e);
		}
	}

	/**
	 * Retorna o token de credential para permissao a aplicacao Portal Developers
	 * 
	 * @param baseUri
	 * @param path
	 * @return
	 */
	public void getAccessTokenCredential(String baseUri, String path) {
		try {
			request.createRequest(false)
				.baseUri(baseUri)
				.setContentType(ContentType.JSON)
				.addHeader(HttpHeaders.AUTHORIZATION.toString(), "Bearer " + access_token, "X-Sicoob-Portal-Developers",
					this.ACCESS_TOKEN_GW.get("token"), "client_id", this.CLIENT_ID)
				.wait(() -> request.get(path).getResponse().getStatusCode() == 200);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("\nErro ao obter Credenciais: " + errorMessage(), e);
		}
	}

	/**
	 * Retorna usuario autenticado no PORTAL RETAGUARDA ADMIN
	 * @return
	 */
	public void loginPortalRetaguarda() {
		getAcessTokenAuthHom(this.AUTH_URL, this.AUTH_PATH);
		getAcessTokenGW(this.WEB_URL, this.WEB_PATH);
		getAccessTokenPermission(this.WEB_URL, this.WEB_PATH_TOKEN);
	}

	/**
	 * Retorna usuario autenticado no PORTAL DEVELOPERS
	 * @return
	 */
	public void loginPortalDevelopers() {
		getAcessTokenAuthHom(this.AUTH_URL, this.AUTH_PATH);
		getAcessTokenGW(this.WEB_URL, this.WEB_PATH);
		getAccessTokenCredential(this.WEB_URL, this.WEB_PATH_TOKEN);
	}
	
	/**
	 * 
	 * @return
	 */
	public Response getResponse() {
		return request.getResponse();
	}
}