package uteis;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import entity.Usuario;
import exception.AutomacaoBusinessException;
import io.restassured.path.json.JsonPath;
import io.restassured.path.json.config.JsonPathConfig;
import jxl.Sheet;
import jxl.Workbook;
import jxl.WorkbookSettings;
import jxl.read.biff.BiffException;
import reporter.ReportListener;

/**
 * Classe para obter massa de testes de arquivos JSON ou XLS
 */
public class Datapool {
	private String localArquivo = null;
	public ThreadLocal<JSONArray> dpFull = new ThreadLocal<JSONArray>();
	public ThreadLocal<JsonPath> dpJsonPath = new ThreadLocal<JsonPath>();
	static String cenario = null;
	static int countCT, countGeneral = 0;

	/**
	 * construtor para obter dados de arquivos json ou xls.
	 * 
	 * @param localOrFile String - pode ser como parametro o path do arquivo ou
	 *                    somente o nome, sera realizada uma busca pelo arquivo
	 *                    dentro do diretorio do projeto. <strong>Exemplo:
	 *                    file.txt</strong>
	 */
	public Datapool(String localOrFile) {
		if (new File(localOrFile).isAbsolute() || localOrFile.contains("/") || localOrFile.contains("\\")) {
			this.localArquivo = localOrFile;
		} else {
			this.localArquivo = Diretorios.getPathArquivo(localOrFile);
		}
		if (localOrFile.contains(".json"))
			getDatapoolJson();
	}

	public String[][] retornaDadosPlanilha() {
		Workbook workbook = null;
		try {

			WorkbookSettings ws = new WorkbookSettings();
			ws.setEncoding("ISO-8859-1");

			workbook = Workbook.getWorkbook(new File(localArquivo), ws);

		} catch (BiffException e1) {
			e1.printStackTrace();
		} catch (IOException e1) {
			e1.printStackTrace();
		}
		Sheet sheet = workbook.getSheet(0);
		int linhas = sheet.getRows();
		int colunas = sheet.getColumns();
		String[][] dpt = new String[linhas][colunas];
		try {
			for (int i = 0; i < linhas; i++) {
				for (int j = 0; j < colunas; j++) {
					dpt[i][j] = sheet.getCell(j, i).getContents();
				}
			}
		} catch (Exception e) {
		}
		return dpt;
	}

	/**
	 * Metodo para carregar arquivo Json e armazenar lista de cenrios
	 * 
	 * @dpFull Variavel definida com execuo do mtodo
	 */

	public void getDatapoolJson() {
		try {
			dpFull.set((JSONArray) new JSONParser().parse(new FileReader(localArquivo)));
			dpJsonPath.set(JsonPath.with(new FileReader(localArquivo)));
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Problema encontrado ao realizar parse de arquivo para JSON", e);
		}
	}

	/**
	 * Metodo para obter caso de teste, com base no ID declarado no Json e nome do
	 * mtodo de testes
	 * 
	 * @return
	 * @return
	 * 
	 * @return Objeto Json iteravel
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<JSONObject> getListTestCases() {
		for (Object object : dpFull.get()) {
			if (ReportListener.getCenario().contains(((JSONObject) object).get("id").toString())) {
				return (ArrayList<JSONObject>) ((JSONArray) ((JSONObject) object).get("casosTestes"));
			}
		}
		throw new AutomacaoBusinessException("Problema encontrado ao obter JSONObject");
	}

	/**
	 * Metodo para obter caso de teste, com base no ID declarado no Json e nome do
	 * mtodo de testes
	 * 
	 * @return Objeto Json iteravel
	 */

	@SuppressWarnings("unchecked")
	public ArrayList<JsonPath> getTestCasesToJsonPath(String... casosTestes) {
		ArrayList<JsonPath> list = new ArrayList<>();

		dpFull.get().forEach((Consumer<JSONObject>) obj -> {
			try {
				if (ReportListener.getCenario().contains(obj.get("id").toString())) {

					((JSONArray) obj.get("casosTestes")).forEach(ct -> {
						list.add(JsonPath.from(ct.toString()).using(new JsonPathConfig()
								.numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL)));
					});

					if (casosTestes.length != 0) {
						ArrayList<JsonPath> listTmp = new ArrayList<>(list);
						list.clear();
						Arrays.stream(casosTestes).forEach(argument -> {
							list.addAll((ArrayList<JsonPath>) listTmp.stream()
									.filter(c -> c.getString("CT").contains(argument)).collect(Collectors.toList()));
						});
					}
				}

			} catch (Exception e) {
				// Chave do Json ignorada.
			}
		});
		return list;
	}

	/**
	 * Metodo para obter lista de atributos, com base no ID declarado no Json
	 * 
	 * @param chave informada no arquivo Json
	 * @return Objeto Json iteravel
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<JSONObject> getListContents(String chave) {
		for (Object object : dpFull.get()) {
			if (object.toString().contains(chave)) {
				return (ArrayList<JSONObject>) ((JSONArray) ((JSONObject) object).get(chave));
			}
		}
		throw new AutomacaoBusinessException("Problema encontrado ao obter JSONObject");
	}

	/**
	 * Metodo para obter lista de atributos, com base no ID declarado no Json e path
	 * Procura em todo o arquivo a chave/path informado
	 * 
	 * @param chave = chave unica ou path (chave/sub1/sub2)
	 * @return Objeto Json iteravel
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<JSONObject> getListContents(String id, String chave) {
		try {
			String[] path = chave.split("/");
			Object finalObj = null;

			for (Object object : dpFull.get()) {
				if (((JSONObject) object).toString().contains(id)) {
					finalObj = ((JSONObject) object);
					for (String pth : path) {
						try {
							finalObj = ((JSONObject) finalObj).get(pth);
						} catch (Exception e) {
							for (Object ob : ((JSONArray) finalObj)) {
								if ((ob).toString().contains(id)) {
									finalObj = ((JSONObject) ob).get(pth);
								}
							}
						}
					}
					break;
				}
			}
			return (ArrayList<JSONObject>) ((JSONArray) finalObj);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Problema encontrado ao obter objeto Json", e);
		}
	}

	/**
	 * Metodo para obter caso de teste, com base no ID declarado no Json
	 * 
	 * @param id    informado no arquivo Json
	 * @param chave do conjunto de parametros
	 * @return Objeto Json iteravel
	 */
	public Object getContent(String id, String chave) {
		for (Object object : dpFull.get()) {
			if (object.toString().contains(id)) {
				return ((JSONObject) ((JSONObject) object).get(id)).get(chave);
			}
		}
		throw new AutomacaoBusinessException("Problema encontrado ao obter JSONObject");
	}

	/**
	 * Metodo para obter lista de atributos, com base no ID declarado no Json
	 * 
	 * @param chave informada no arquivo Json
	 * @return Objeto Json iteravel
	 */
	public Object getContent(String chave) {
		try {
			for (Object object : dpFull.get()) {
				if (object.toString().contains(chave)) {
					return ((JSONObject) object).get(chave);
				}
			}
			return null;
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Problema encontrado ao obter objeto Json", e);
		}
	}

	/**
	 * @param classe Este metodo recebe um arquivo json e mapeia este arquivo para
	 *               um objeto java de forma genrica, note que ele no retorna um
	 *               array.
	 */
	public <T> T jsonToJava(Class<?> classe) {

		try {
			return new GsonBuilder().create().fromJson(new FileReader(localArquivo), (Type) classe);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * @param classe Este metodo recebe um arquivo json e mapeia um array de um
	 *               determinado objeto java de forma genrica, favor iterar com
	 *               stream o retorno.
	 */
	public <T> List<T> jsonToJavaList(Class<?> classe) {

		try {
			return new GsonBuilder().create().fromJson(new FileReader(localArquivo),
					TypeToken.getParameterized(ArrayList.class, classe).getType());
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * @param perfil Este metodo tem a finalidade de retornar um usurio passando um
	 *               determinado perfil.
	 */
	public Usuario buscarUsuarioPorPerfil(String perfil) {

		List<Usuario> objects = jsonToJavaList(Usuario.class);
		return objects.stream().filter(o -> o.getPerfil().equals(perfil)).findAny().get(); // TODO - ajustar esse
																							// optional.
	}

	/**
	 * Metodo para obter caso de teste, com base no ID declarado no Json e nome do
	 * mtodo de testes
	 * 
	 * @return Objeto Json iteravel
	 */
	@SuppressWarnings("unchecked")
	public JsonPath getCenario() {
		return JsonPath.from(dpFull.get().stream()
				.filter(cen -> ReportListener.getCenario().contains(JsonPath.from(cen.toString()).getString("id")))
				.findFirst().get().toString());
	}

	/**
	 * Metodo para extrair valor de algum atributo do datapool usando path absoluto
	 * 
	 * @param path - caminho absoluto
	 * @return String com o valor da primeira chave encontrada
	 * @see >> getStringAbsolute("instrucaoSQL.cooperativaSingular")
	 * @see >> getStringAbsolute("instrucaoSQL.updates.alterDate")
	 */
	public String getStringAbsolute(String path) {
		try {
			return dpJsonPath.get().getString(path + "[0]");
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao tentar obter valor com path absoluto: " + path, e);
		}
	}

	/**
	 * Metodo para extrair um map do datapool usando path absoluto
	 * 
	 * @param path - caminho absoluto
	 * @return Map<String, String> com o valor da primeira chave encontrada
	 * @see >> getMapAbsolute("instrucaoSQL.cooperativaSingular")
	 * @see >> getMapAbsolute("instrucaoSQL.updates.alterDate")
	 */
	public Map<String, String> getMapAbsolute(String path) {
		try {
			return dpJsonPath.get().getMap(path + "[0]");
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao tentar obter valor com path absoluto: " + path, e);
		}
	}

	/**
	 * Metodo para extrair um map do datapool usando path absoluto
	 * 
	 * @param path - caminho absoluto
	 * @return Map<String, String> com o valor da primeira chave encontrada
	 * @see >> getMapAbsolute("instrucaoSQL.cooperativaSingular")
	 * @see >> getMapAbsolute("instrucaoSQL.updates.alterDate")
	 */
	public List<Object> getListAbsolute(String path) {
		try {
			return dpJsonPath.get().getList(path + "[0]");
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao tentar obter valor com path absoluto: " + path, e);
		}
	}

	/**
	 * Metodo para extrair Map<String, String> do datapool
	 * 
	 * @param path - caminho
	 * @return Map<String, String>
	 * @see <b>>> Exemplo de uso:</b><br>
	 *      <code>
	 * Datapool.getMap("instrucaoSQL");</code>
	 *      <p>
	 * @see <b>>> Exemplo da estrutura do Json:</b>
	 * 
	 *      <pre>
	 *{
	 *     "instrucaoSQL":{
	 *        "baseSRTB":"SQLH112:1433/BDSRTB",
	 *        "baseDB2":"DB2H302:50001/COB_TBP",
	 *        "cooperativaCentral":"1005",
	 *        "cooperativaSingular":"3066"				
	 *     }
	 *}
	 *      </pre>
	 */
	public Map<String, String> getMap(String path) {
		try {
			return getJsonFiltered(path).getMap(path, String.class, String.class);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao tentar obter Map com path: " + path, e);
		}
	}
	
	/**
	 * Metodo para extrair Map<String, String> do datapool
	 * quando objeto possui sub hieraquia no json.
	 * 
	 * @param path - caminho
	 * @return Map<String, String>
	 * @see <b>>> Exemplo de uso:</b><br>
	 *      <code>
	 * Datapool.getMapObj("instrucaoSQL");</code>
	 *      <p>
	 * @see <b>>> Exemplo da estrutura do Json:</b>
	 * 
	 *      <pre>
	 *{
	 *     "instrucaoSQL":{
	 *     		"conta":{
	 *     			"contaPF":"12345",
	 *     			"contaPJ":"54321" 
	 *     		}
	 *        "baseSRTB":"SQLH112:1433/BDSRTB",
	 *        "baseDB2":"DB2H302:50001/COB_TBP",
	 *        "cooperativaCentral":"1005",
	 *        "cooperativaSingular":"3066"				
	 *     }
	 *}
	 *      </pre>
	 */
	public Map<String, String> getMapObj(String path) {
		try {
			return getJsonFiltered(path).get(path);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao tentar obter Map com path: " + path, e);
		}
	}

	/**
	 * Metodo para extrair List de valores do datapool
	 * 
	 * @param path - caminho
	 * @return List<?>
	 * @see <b>>> Exemplo de uso:</b><br>
	 *      <code>
	 * Datapool.getList("instrucaoDescarte");</code>
	 *      <p>
	 * @see <b>>> Exemplo da estrutura do Json:</b>
	 * 
	 *      <pre>
	 *{
	 *     "instrucaoDescarte": [
	 *        "qualquer coisa 001",
	 *        "qualquer coisa 002",
	 *        "qualquer coisa 003",
	 *        "qualquer coisa 099"
	 *     ]
	 *}
	 *      </pre>
	 */
	public List<?> getList(String path) {
		try {
			return getJsonFiltered(path).getList(path);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao tentar obter List com path: " + path, e);
		}
	}

	/**
	 * Metodo para extrair List de Maps do datapool
	 * 
	 * @param path - caminho
	 * @return List de Maps
	 * @see <b>>> Exemplo de uso:</b><br>
	 *      <code>
	 * Datapool.getListMap("instrucaoGenerica");</code>
	 *      <p>
	 * @see <b>>> Exemplo da estrutura do Json:</b>
	 * 
	 *      <pre>
	 *{
	 *    "instrucaoGenerica": [
	 *        {
	 *            "msgBot": "Como quer ser chamado",
	 *            "msgHuman": "AutoBot @hash"
	 *        },
	 *        {
	 *            "msgBot": "BLOCK",
	 *            "msgHuman": "RETORNAR BOT @hash"
	 *        },
	 *        {
	 *            "msgBot": "podemos tentar de novo",
	 *            "msgHuman": "RETORNAR BOT @hash"
	 *     ]
	*}
	 *      </pre>
	 */
	public List<?> getListMap(String path) {
		try {
			return getJsonFiltered(path).getList(path, Map.class);
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha ao tentar obter List<Map> com path: " + path, e);
		}
	}

	/**
	 * Metodo para extrair valor sem hierarquia do datapool
	 * 
	 * @param path - caminho
	 * @return String
	 * @see <b>>> Exemplo de uso:</b><br>
	 *      <code>
	 * Datapool.getValueNoHierarchy("baseSRTB2");</code>
	 *      <p>
	 * @see <b>>> Exemplo da estrutura do Json:</b>
	 * 
	 *      <pre>
	 *{
	 *   "baseDados2":"AAASQLH112:1433/%s",
	 *   "baseSRTB2":"BBBSQLH112:1433/BDSRTB",
	 *   "baseDB22":"CCCDB2H302:50001/COB_TBP"
	 *}
	 *      </pre>
	 */
	public String getValueNoHierarchy(String path) {
		try {
			return getJsonFiltered(path).getString(path);
		} catch (Exception e) {
			throw new AutomacaoBusinessException(
					"Falha ao tentar obter valor de elemento sem hieraquia com path: " + path, e);
		}
	}

	/**
	 * Extrator genrico de blocos de Json do datapool
	 * 
	 * @param path - id referencial do Json
	 * @return JsonPath
	 */
	@SuppressWarnings("unchecked")
	private JsonPath getJsonFiltered(String path) {
		return JsonPath
				.from(dpFull.get().stream().filter(obj -> obj.toString().contains(path)).findAny().get().toString());
	}
}

