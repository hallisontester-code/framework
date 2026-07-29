package manager.api;

import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.proxy;

import java.io.File;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.Map;
import java.util.concurrent.Callable;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.http.conn.ssl.SSLSocketFactory;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import asserts.CheckPoint;
import exception.AutomacaoBusinessException;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.EncoderConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.specification.RequestSpecification;
import reporter.ReportListener;
import uteis.Await;
import uteis.Diretorios;
import uteis.Log;

@SuppressWarnings("deprecation")
public class Request extends CheckPoint{

	public RequestSpecification request;
	static String SICOOB_PROXY = "http://192.168.50.178:80";
	protected String baseUri;
	boolean redirect = true;
	public static final JsonPathConfig JSONPATH_CONFIG = new JsonPathConfig()
			.numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL);

	@BeforeTest
	@Parameters({"environment"})
	public void createRequest(@Optional  String environment) {
		createRequest(true, environment);
	}
	
	public Request createRequest(String... environment) { 
		return createRequest(true, environment);
	}
	
	public Request createRequest(boolean setRequest, String... environment) {
		CheckPoint.setEnvironment(environment);
		baseUri = "";
		redirect = true;
		request = new RequestSpecBuilder().setContentType(ContentType.JSON).addFilter(new AllureRestAssured()).build().accept(ContentType.ANY)
				.log().everything(true).relaxedHTTPSValidation();
		if (setRequest) {
			setRequest(this);
		}			
		return this;
	}

	public Request setContentType(ContentType contentType) {
		request.contentType(contentType);
		return this;
	}
	
	/**
	 * Usado para definir os cookies
	 * @param cookies
	 * @return
	 */
	public Request setCookies(Map<String, String> cookies) {
		request.cookies(cookies);
		return this;
	}
	
	/**
	 * Usado para definir o Content-Type enviado na request
	 * @param application
	 * @param contentType
	 * @return
	 */
	public Request setContentType(String application, ContentType contentType) {
		request.config(RestAssured.config().encoderConfig(new EncoderConfig().encodeContentTypeAs(application, contentType))
				.and().sslConfig(SSLConfig.sslConfig().relaxedHTTPSValidation()));
		return this;
	}	
	
	/**
	 * Usado para definir proxy	 * 
	 * @param needProxy
	 * @return
	 */
	public Request enableProxy(boolean needProxy) {
		if (needProxy)
			proxy(SICOOB_PROXY);
		return this;
	}
	
	/**
	 * Chaveamento para habilitar redirecionamentos
	 * @param enable
	 * @return
	 */
	public Request enableRedirects(boolean enable) {
		redirect = enable;
		return this;
	}
	
	/**
	 * Chaveamento para habilitar encodingUrl
	 * @param enable
	 * @return
	 */
	public Request encodingEnabled(boolean enable) {
		request.urlEncodingEnabled(enable);
		return this;
	}
	
	/**
	 * Chaveamento para habilitar autenticacao oauth2
	 * @param enable
	 * @return
	 */
	public Request enableOauth2(String accessToken) {
		request.auth().preemptive().oauth2(accessToken);
		return this;
	}

	/**
	 * Define URI Base da RequestSpecBuilder	 * 
	 * @param baseUri
	 * @return
	 */
	public Request baseUri(String baseUri) {
		request.baseUri(baseUri);
		setBaseUri(baseUri);
		return this;
	}

	/**
	 * Habilita o chasetDefault da RequestSpecBuilder
	 * 
	 * @param charsetDefault
	 * @return
	 */
	public Request enableCharsetDefault(boolean charsetDefault) {
		request.config(RestAssured.config().encoderConfig(
				EncoderConfig.encoderConfig().appendDefaultContentCharsetToContentTypeIfUndefined(charsetDefault))
				.and().sslConfig(SSLConfig.sslConfig().relaxedHTTPSValidation()));
		return this;
	}

	/**
	 * Adiciona o header padrao na RequestSpecBuilder
	 * 
	 * @param header
	 * @return
	 */
	public Request addHeader(Map<String, String> header) {
		if (header != null) {
			request.headers(header);
		}
		return this;
	}

	/**
	 * Adiciona o header padrao na RequestSpecBuilder
	 * 
	 * @param headerName
	 * @param headerValue
	 * @return
	 */
	public Request addHeader(String headerName, Object headerValue, Object... parameterNameValuePairs) {
		request.headers(headerName, headerValue, parameterNameValuePairs);
		return this;
	}

	/**
	 * Adiciona parametros na RequestSpecBuilder
	 * 
	 * @return
	 * @see Map<String, String> parameters = new HashMap<String, String>();
	 *      parameters.put("username", "John"); parameters.put("token", "1234");
	 */
	public Request setParams(Map<String, String> parametersMap) {
		request.params(parametersMap);
		return this;
	}
	
	/**
	 * Adiciona parametros na RequestSpecBuilder
	 * 
	 * @return
	 * @see parameters.put("username", "John"); parameters.put("token", "1234");
	 */
	public Request setParam(String parameterName, Object... parameterValues) {
		request.param(parameterName, parameterValues);
		return this;
	}
	

	/**
	 * Adiciona parametros na RequestSpecBuilder
	 * 
	 * @return
	 * @see Map<String, String> parameters = new HashMap<String, String>();
	 *      parameters.put("username", "John"); parameters.put("token", "1234");
	 */
	public Request setParams(String key, Object value, Object... parameterNameValuePairs) {
		request.params(key, value, parameterNameValuePairs);
		return this;
	}

	
	/**
	 * Adiciona parametros de consulta na RequestSpecBuilder
	 * 
	 * @param parametersMap
	 * @return
	 */
	public Request setQueryParam(String param) {
		request.queryParam(param);
		return this;
	}
	
	
	/**
	 * Adiciona parametros de consulta na RequestSpecBuilder
	 * 
	 * @param parametersMap
	 * @return
	 */
	public Request setQueryParams(Map<String, String> parametersMap) {
		request.queryParams(parametersMap);
		return this;
	}

	/**
	 * Adiciona parametros de consulta na RequestSpecBuilder
	 * 
	 * @param key
	 * @param value
	 * @return
	 */
	public Request setQueryParams(String key, Object value, Object... parameterNameValuePairs) {
		request.queryParams(key, value, parameterNameValuePairs);
		return this;
	}

	/**
	 * Adiciona parametros de formulario na RequestSpecBuilder
	 * 
	 * @param parametersMap
	 * @return
	 */
	public Request setFormParams(Map<String, String> parametersMap) {
		request.formParams(parametersMap);
		return this;
	}

	/**
	 * Adiciona parametros de formulario na RequestSpecBuilder
	 * 
	 * @param key
	 * @param value
	 * @return
	 */
	public Request setFormParams(String key, Object value, Object... parameterNameValuePairs) {
		request.formParams(key, value, parameterNameValuePairs);
		return this;
	}

	/**
	 * Adiciona parametros de caminho na RequestSpecBuilder
	 * 
	 * @param parametersMap
	 * @return
	 */
	public Request setPathParams(Map<String, String> parametersMap) {
		request.pathParams(parametersMap);
		return this;
	}

	/**
	 * Adiciona parametros de caminho na RequestSpecBuilder
	 * 
	 * @param parametersMap
	 * @return
	 */
	public Request setPathParams(String key, Object value, Object... parameterNameValuePairs) {
		request.pathParams(key, value, parameterNameValuePairs);
		return this;
	}
	
	
	/**
	 * Envia certificado para autentificacao
	 * @param pathCertificate
	 * @param keyStorePassword
	 * @return
	 */	
	public Request addCertificate(String pathCertificate, String keyStorePassword) throws Exception {
        String cert = Diretorios.getPathArquivo(pathCertificate); 
        char[] keystorePassword = keyStorePassword.toCharArray();
        KeyStore clientKeystore = KeyStore.getInstance("PKCS12");
        clientKeystore.load(new FileInputStream(cert), keystorePassword);
        KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagerFactory.init(clientKeystore, keystorePassword);
        SSLContext sslContext = SSLContext.getInstance("SSL");
        sslContext.init(keyManagerFactory.getKeyManagers(), new TrustManager[]{new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() {
                    return null;
                }
                public void checkClientTrusted(X509Certificate[] certs, String authType) {
                }
                public void checkServerTrusted(X509Certificate[] certs, String authType) {
                }
            }}, null);
        
        request.config(RestAssured.config()
        		.sslConfig(RestAssured.config.getSSLConfig().sslSocketFactory(new SSLSocketFactory(sslContext, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER))));
	
		return this;
    }

	/**
	 * Envia requisicao POST para host
	 * 
	 * @param json
	 * @param basePath
	 * @param path
	 * @return
	 */
	public Request post(Object json, String basePath, String path) {
		step(step -> {
			step.name("Enviando request POST para host: " + baseUri + basePath + path + "");
			setResponse(given()
					.spec(request)
						.redirects().follow(redirect)
						.basePath(basePath)
						.body(json)
					.when()
					.post(path));
		});
		return this;
	}
	
	/**
	 * Envia request POST para host
	 * 
	 * @param json
	 * @param path
	 * @return
	 */
	public Request post(Object json, String path) {
		step(step -> {
			step.name("Enviando request POST para host: " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.redirects().follow(redirect)
						.body(json)
					.when()
					.post(path));
		});
		return this;
	}
		
	/**
	 * Envia request POST para host
	 * 
	 * @param path
	 * @return
	 */
	public Request post(String path) {
		step(step -> {
			step.name("Enviando request POST para host: " + baseUri + path + "");
			setResponse(given()
					.spec(request)
					.redirects().follow(redirect)
					.when()
					.post(path));			
		});
		return this;
	}
	
	/**
	 * Envia request POST para host
	 * @return
	 */
	public Request post() {
		step(step -> {
			step.name("Enviando request POST para host: " + baseUri + "");
			setResponse(given()
					.spec(request)
					.redirects().follow(redirect)
					.when()
					.post());
		});
		return this;
	}
	/**
	 * Envia request GET para host
	 * 
	 * @param path
	 * @return
	 */
	public Request get(String path) {
		step(step -> {
			step.name("Enviando request GET para host:  " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.redirects().follow(redirect)
					.when()
					.get(path));
		});
		return this;
	}

	/**
	 * Envia request GET para host
	 * @param json
	 * @param path
	 * @return
	 */
	public Request get(Object json, String path) {
		step(step -> {
			step.name("Enviando request GET para host:  " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.redirects().follow(redirect)
						.body(json)
					.when()
					.get(path));
		});
		return this;
	}
	
	/**
	 * Envia request DELETE para o host
	 * @param json
	 * @param path
	 * @return
	 */
	public Request delete(Object json, String path) {
		step(step -> {
			step.name("Enviando request DELETE para host: " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.redirects().follow(redirect)
						.basePath(path)
						.body(json)
					.when()
					.delete());
		});
		return this;
	}
	
	/**
	 * Envia request DELETE para o host
	 * 
	 * @param path
	 * @return
	 */
	public Request delete(String path) {
		step(step -> {
			step.name("Enviando request DELETE para host: " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.redirects().follow(redirect)
						.basePath(path)
					.when()
					.delete());
		});
		return this;
	}

	/**
	 * Envia request PUT para o host
	 * 
	 * @param json
	 * @param path
	 * @return
	 */
	public Request put(Object json, String path) {
		step(step -> {
			step.name("Enviando request PUT para host: " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.redirects().follow(redirect)
						.basePath(path)
						.body(json)
					.when()
					.put());
		});
		return this;
	}

	/**
	 * Envia request PUT para o host
	 * 
	 * @param path
	 * @return
	 */
	public Request put(String path) {
		step(step -> {
			step.name("Enviando request PUT para host: " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.basePath(path)
						.redirects().follow(redirect)
					.when()
					.put());
		});
		return this;
	}

	/**
	 * Envia request PATCH para o host
	 * 
	 * @param path
	 * @return
	 */
	public Request patch(String path) {
		step(step -> {
			step.name("Enviando request PATCH para host: " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.basePath(path)
						.redirects().follow(redirect)
					.when()
					.patch());
		});
		return this;
	}

	/**
	 * Envia request PATCH para o host
	 * 
	 * @param json
	 * @param path
	 * @return
	 */
	public Request patch(Object json, String path) {
		step(step -> {
			step.name("Enviando request PATCH para host: " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.basePath(path)
						.redirects().follow(redirect)
						.body(json)
					.when()
					.patch());
		});
		return this;
	}

	/**
	 * Envia request OPTIONS para o host
	 * 
	 * @param json
	 * @param path
	 * @return
	 */
	public Request options(Object json, String path) {
		step(step -> {
			step.name("Enviando request OPTIONS para host: " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.basePath(path)
						.redirects().follow(redirect)
					.when()
					.options());
		});
		return this;
	}
	
	/**
	 * Envia request HEAD para o host
	 * 
	 * @param json
	 * @param path
	 * @return
	 */
	public Request head(Object json, String path) {
		step(step -> {
			step.name("Enviando request HEAD para host: " + baseUri + path + "");
			setResponse(given()
					.spec(request)
						.basePath(path)
						.redirects().follow(redirect)
					.when()
					.head());
		});
		return this;
	}

	/**
	 * Anexa Descricao no relatorio
	 * 
	 * @param desc
	 */
	public Request anexaDescricao(String desc) {
		ReportListener.setSteps(desc);
		Log.info(desc);
		return this;
	}

	public String getBaseUri() {
		return baseUri;
	}

	private void setBaseUri(String baseUri) {
		this.baseUri = baseUri;
	}

	/**
	 * Aguarda condicao verdadeira em espera
	 * 
	 * @param condition
	 * @return
	 * @see <b>Exemplo: </b><br>
	 *      wait(() ->
	 *      response.getBody().jsonPath().getString("field").contains("text"));
	 */
	public Request wait(Callable<Boolean> condition) {		
		if (!new Await().wait(condition))
			throw new AutomacaoBusinessException("Condicao nao atendida dentro do tempo esperado");
		return this;
	}
	
	/**
	 * Adicionar um arquivo a uma request multipart/form-data.
	 * 
	 * @param file O nome do arquivo a ser enviado nos dados do formulario.
	 * @return  
	 */
	public Request multiPart(String file) {
		request.multiPart(new File(Diretorios.getPathArquivo(file))); 
		return this;
	}
	
	/**
	 * Adicionar um arquivo a uma request multipart/form-data com uma chave especifica.
	 *
	 * @param key  A chave associada ao arquivo na request multipart/form-data.
	 * @param file O nome do arquivo a ser enviado nos dados do formulario.
	 * @return 
	 */
	public Request multiPart(String key, String file) {
		request.multiPart(key,new File(Diretorios.getPathArquivo(file))); 
		return this;
	}	 
}
