package uteis;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.bson.Document;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONPointer;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import exception.AutomacaoBusinessException;
import io.restassured.internal.common.path.ObjectConverter;
import io.restassured.path.json.JsonPath;

public class JsonUtil {
	
	private JSONObject json;
	private JSONArray jsonArray; 

	/**
	 * Inicializa o objeto JSON a partir de um objeto.
	 * Tipos aceitos:
	 * <ul>
	 *   <li>{@link JSONObject}</li>
	 *   <li>{@link JsonPath}</li>
	 *   <li>{@link JsonObject}</li>
	 *   <li>{@link Map}</li>
	 *   <li>{@link HashMap}</li>
	 *   <li>{@link Document}</li>
	 *   <li>{@link String}</li>
	 *   <li>{@link JSONArray}</li>
	 * </ul>
	 * @param jsonObj O objeto a ser convertido para um JSON.
	 */
	public JsonUtil(Object jsonObj) {
		try {
			try {
				json = serializacao(jsonObj, jsonObj.getClass());
			} catch (Exception e) {
				jsonArray = new JSONArray(jsonObj.toString());
			}
		} catch (Exception s) {
			throw new AutomacaoBusinessException("Nao ha conversor definido para o tipo: " + jsonObj.getClass());
		}
	}
	
	/**Construtor generic JsonUtil
	 * 
	 */
	public JsonUtil() {
		json = new JSONObject();
	}
	
	/**
	 * Serializa um objeto para um formato {@link JSONObject} com base no tipo da classe fornecida.
	 * 
	 * Utiliza conversores predefinidos para transformar diferentes tipos de objetos
	 * (como {@link JSONObject}, {@link JsonPath}, {@link JsonObject}, {@link Map}, {@link Document}, e {@link String})
	 * em uma instancia de {@link JSONObject}. 
	 * 
	 * @param json O objeto a ser serializado. Este objeto sera convertido para o formato {@link JSONObject}.
	 * @param typeClass A classe do tipo do objeto a ser serializado. O conversor sera escolhido com base neste tipo.
	 * @return Uma instancia de {@link JSONObject} representando o objeto serializado.
	 * @throws IllegalArgumentException Se nao houver um conversor definido para o tipo fornecido.
	 */

	private JSONObject serializacao(Object json, Class<?> typeClass) {
	       Map<Class<?>, Function<Object, JSONObject>> converters =
	            Map.of(
	                JSONObject.class, JSONObject.class::cast,
	                JsonPath.class, obj -> new JSONObject(((JsonPath) obj).getMap("")),
	                JsonObject.class, obj -> new JSONObject(obj.toString()),
	                Document.class, obj -> new JSONObject((Map<?, ?>) obj),
	                Map.class, obj -> new JSONObject((Map<?, ?>) obj),
	                LinkedHashMap.class , obj->  new JSONObject((Map<?, ?>) obj), 
	                HashMap.class, obj -> new JSONObject((Map<?, ?>) obj),
	                String.class, obl ->  new JSONObject(obl.toString()),
	                org.json.simple.JSONObject.class,obj ->  new JSONObject(obj.toString()));
	       
	        Function<Object, JSONObject> converter = converters.get(typeClass);
 
	        if (converter == null) {
	            throw new IllegalArgumentException("Nao ha conversor definido para o tipo: " + typeClass.getName());
	        }

	        return converter.apply(json);
	    }

	/**
	 * Substitui o valor de uma chave especifica em um caminho dentro do objeto JSON.
	 * 
	 * Utiliza uma expressao do tipo "JSON Path" para localizar e modificar um valor especifico dentro de uma estrutura JSON.
	 * 
	 * </p>
	 * Exemplo:
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * Para alterar a idade do usuario "Joao" para 35, voce pode utilizar uma expressao "JSON Path" como:
	 * <pre>
	 * "usuarios[0].idade"
	 * </pre>
	 * e chamar o metodo da seguinte maneira:
	 * <pre>
	 * replaceJson("usuarios[0].idade", 35);
	 * </pre>
	 * 
	 * @param path O caminho do JSON Path para o objeto a ser substituido. Exemplo: "usuarios[0].idade" para substituir a idade do primeiro usuario.
	 * @param value O novo valor que substituira o valor existente no caminho especificado.
	 * @return O objeto JSON atualizado com o valor substituido.
	 */
	
	public JSONObject replaceJson(String path, Object value) {
		JSONObject tmp = json;
		String[] pathInfo = extractJsonPath(path);
		
		if (pathInfo[1].isBlank()) {
			tmp.put(pathInfo[0], value);
			return json;
		}  

		Map<Class<?>, Function<Object, ?>> cast = Map.of(
				JSONObject.class, obj -> ((JSONObject) obj).put(pathInfo[1], value), 
				JSONArray.class,  obj -> ((JSONArray) obj).getJSONObject(0).put(pathInfo[1], value));
 
		Object replaceObj = tmp.optQuery(pathInfo[0]);
		
			if (replaceObj == null) {
				Log.info(">> JsonUtil: JSONObject[" + pathInfo[1] + "] not found.");
				return json;
			}

		cast.get(replaceObj.getClass()).apply(replaceObj);
		return json;
	}
	 
	/**
	 * Substitui todo objeto JSON em um caminho especificado por um novo valor.
	 * </p>
	 * Exemplo:
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * @param filterPathObj O caminho do JSON Path para o objeto a ser substituido. Exemplo: "usuarios[0]" para alterar todo o objeto
	 * @param newValue      o novo valor para substituir o objeto existente no caminho especificado.
	 *                      Sera convertido para um {@link JSONObject}.
	 * @return o {@link JSONObject} atualizado apos a substituicao.
	 */
	public JSONObject replaceAllObj(String filterPathObj, Object newValue) {
		JSONObject tmp = json;
		String[] pathInfo = extractJsonPath(filterPathObj);

		if (pathInfo[1].isBlank()) {
			tmp.put(pathInfo[0], new JSONObject(newValue.toString()));
			return json;
		}
		
		JSONObject replaceObj = (JSONObject) tmp.query(new JSONPointer(pathInfo[0]));
		replaceObj.put(pathInfo[1], new JSONObject(newValue.toString()));
		return json;
	}
	
	/**
	 * Filtra e substitui o valor de uma chave especifica dentro de uma lista de objetos JSON.
	 * 
	 * Este metodo permite localizar um objeto dentro de uma lista de objetos JSON, utilizando um valor de filtro para identificar 
	 * o objeto alvo, e em seguida, substitui o valor de uma chave especifica nesse objeto.
	 * 
	 * </p>
	 * Exemplo:
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * Para alterar a idade do usuario cujo nome e "Joao" para 35, voce pode utilizar um caminho de filtro e valor como:
	 * <pre>
	 * filterReplaceJsonInList("usuarios", "Joao", "idade", 35);
	 * </pre>
	 * 
	 * @param filterPathList O caminho JSON Path que indica a lista de objetos. Exemplo: "usuarios".
	 * @param filterValue O valor do filtro que sera usado para identificar o objeto alvo na lista. Exemplo: "Joao".
	 * @param key A chave dentro do objeto alvo cujo valor sera substituido. Exemplo: "idade".
	 * @param newValue O novo valor que substituira o valor existente na chave especificada. Exemplo: 35.
	 * @return O objeto JSON atualizado com o valor substituido no objeto alvo.
	 */
	public JSONObject filterReplaceJsonInList(String filterPathList, String filterValue, String key, Object newValue) {
		JSONObject replaceObj = getObjectListReplace(filterPathList, filterValue);
		replaceObj.put(key, newValue);
		return json;
	}
	
	/**
	 * Substitui todo o objeto em uma lista JSON que correspondem a um filtro especifico por um novo valor.
	 *
	 * @param filterPathList o caminho do JSON Path para a lista de objetos a ser filtrada.
	 *                       Deve estar no formato de uma string de JSON Path.
	 * @param filterValue    o valor usado para filtrar a lista de objetos. 
	 *                       O objeto que corresponde a esse valor sera substituido.
	 * @param newValue       o novo valor que substituira o objeto existente na posicao filtrada.
	 *                       Sera convertido para um {@link JSONObject}.
	 * @return o {@link JSONObject} atualizado apos a substituicao.
	 */
	public JSONObject filterReplaceAllObjInList(String filterPathList, String filterValue, Object newValue) {
		JSONObject tmp = json;
		int positionObj = getPositionObj(getJSONObjectList(filterPathList), filterValue);
		JSONArray ss = (JSONArray) tmp.query(new JSONPointer("/" + filterPathList.replace(".", "/")));
		
		ss.remove(positionObj);
		ss.put(new JSONObject(newValue.toString()));
		return json;
	}
	
	/**
	 * Retorna um objeto JSON de uma lista, com base em um valor de filtro e um caminho especificado.
	 *
	 * @param filterPathList o caminho do JSON Path para a lista de objetos.
	 *                       Deve estar no formato de uma string de JSON Path.
	 * @param filterValue    o valor usado para filtrar a lista de objetos. 
	 *                       O objeto que corresponde a esse valor sera retornado.
	 * @return o {@link JSONObject} encontrado na posicao filtrada na lista.
	 * @throws AutomacaoBusinessException se o objeto nao for encontrado no caminho especificado.
	 */
	private JSONObject getObjectListReplace(String filterPathList, String filterValue) {
		List<JSONObject> jsonObjectList = getJSONObjectList(filterPathList);

		int positionObj = getPositionObj(jsonObjectList, filterValue);
		String[] jsonPath = extractJsonPath(filterPathList);

		return Optional.ofNullable((JSONObject) json.query(new JSONPointer( jsonPath[0] + "/" + jsonPath[1] + "/" + positionObj)))
				.orElseThrow(() -> new AutomacaoBusinessException("Objeto nao encontrado no caminho especificado"));
	}
 
	/**
	 * Obtem a posicao de um objeto em uma lista de objetos JSON com base em um valor de filtro.
	 *
	 * @param jsonObjectList a lista de objetos JSON na qual a busca sera realizada.
	 * @param filterValue    o valor usado para filtrar e localizar o objeto na lista.
	 * @return a posicao do objeto na lista que contem o valor de filtro especificado.
	 * @throws AutomacaoBusinessException se o objeto com o valor de filtro nao for encontrado na lista.
	 */
	private int getPositionObj(List<JSONObject> jsonObjectList, String filterValue) {
		return  IntStream.range(0, jsonObjectList.size()).filter(i -> jsonObjectList.get(i).toString().contains(filterValue))
				  .findFirst().orElseThrow(()-> new AutomacaoBusinessException("Objeto |"+filterValue+"| nao encontrado para fazer alteracao")) ;
	}
	
	/**
	 * Remove um atributo especifico de um objeto JSON localizado em um caminho.
	 * 
	 * Utiliza uma expressao do tipo JSON Path para localizar e remover um atributo especifico dentro de uma estrutura JSON.
	 * </p>
	 * Exemplo:
	 * 
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * Para remover a chave "idade" do primeiro usuario, voce pode utilizar uma expressao "JSON Path" como:
	 * <pre>
	 * "usuarios[0].idade"
	 * </pre>
	 * e chamar o metodo da seguinte maneira:
	 * <pre>
	 * deleteAttribute("usuarios[0].idade");
	 * </pre>
	 * Onde "usuarios[0].idade" e o caminho "JSON Path" que identifica o atributo "idade" a ser removido do primeiro usuario.
	 * 
	 * @param path O caminho JSON Path para o atributo a ser removido. Exemplo: "usuarios[0].idade" para remover a idade do primeiro usuario.
	 * @return O objeto JSON atualizado com o atributo removido.
	 */
	public JSONObject deleteAttribute(String path) {
		JSONObject tmp = json;
		String[] pathInfo = extractJsonPath(path);
		
		if (pathInfo[1].isBlank()) {
			tmp.remove(pathInfo[0]);
			return json;
		}
		JSONObject replaceObj = (JSONObject) tmp.query(pathInfo[0]);
		replaceObj.remove(pathInfo[1]);
	 
		return json;
	}
	
	/**
	 * Remove todo o objeto de uma lista JSON que correspondem a um valor de filtro especifico.
	 *
	 * @param filterPathList o caminho do JSON Path para a lista de objetos a ser filtrada.
	 *                       Deve estar no formato de uma string de JSON Path.
	 * @param filterValue    o valor usado para filtrar e localizar o objeto na lista.
	 *                       O objeto que corresponde a esse valor sera removido.
	 * @return o {@link JSONObject} atualizado apos a remocao do objeto filtrado.
	 */
	public JSONObject filterDeleteAllObjInList(String filterPathList, String filterValue){
		int positionObj = getPositionObj(getJSONObjectList(filterPathList), filterValue);
		String[] jsonPath = extractJsonPath(filterPathList);
		JSONArray ss = (JSONArray) json.query(new JSONPointer(jsonPath[0] +  "/" + jsonPath[1]));
		ss.remove(positionObj);
		return json;
	}
	
	/**
	 * Filtra e remover o valor de uma chave especifica dentro de uma lista de objetos JSON.
	 * 
	 * Este metodo permite localizar um objeto dentro de uma lista de objetos JSON, utilizando um valor de filtro para identificar 
	 * o objeto alvo, e em seguida, remover o valor de uma chave especifica nesse objeto.
	 * 
	 * </p>
	 * Exemplo:
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * Para remover a idade do usuario cujo nome e "Joao", voce pode utilizar um caminho de filtro e valor como:
	 * <pre>
	 * filterDeleteAttributeInList("usuarios", "Joao", "idade");
	 * </pre>
	 * 
	 * @param filterPathList O caminho JSON que indica a lista de objetos. Exemplo: "usuarios".
	 * @param filterValue O valor do filtro que sera usado para identificar o objeto alvo na lista. Exemplo: "Joao".
	 * @param key A chave dentro do objeto alvo cujo valor sera removido. Exemplo: "idade".
	 * @return O objeto JSON atualizado com o valor substituido no objeto alvo.
	 */
	
	public JSONObject filterDeleteAttributeInList(String filterPathList, String filterValue, String key) {
		JSONObject replaceObj = getObjectListReplace(filterPathList, filterValue);
		replaceObj.remove(key);
		return json;
	}
	
	/**
	 * Extrai o caminho "JSONPointer" e a chave para substituicao a partir de uma string de caminho fornecida.
	 * 
	 * Converte um caminho de ponto (como "objeto.campo.subcampo") para um formato de caminho "JSONPointer",
	 * onde os pontos sao substituidos por barras ("/"). Ele tambem separa o caminho "JSONPointer" da chave final,
	 * retornando tanto o caminho quanto a chave final para substituicao em um array de strings.
	 * 
	 * @param path O caminho no formato de pontos (por exemplo, "objeto.campo.subcampo") a ser convertido.
	 * @return Um array de duas strings:
	 * 			</br>
	 *         - A primeira string e o caminho JSONPointer sem a chave final (por exemplo, "/objeto/campo").
	 *         </br>
	 *         - A segunda string e a chave final do caminho (por exemplo, "subcampo").
	 */
	private String[] extractJsonPath(String path) {
		path = path.replaceAll("\\[(\\d+)\\]", ".$1");
		 if (!path.contains(".")) {
		        return new String[]{path, ""};
		    }
        String keys = "/" + path.replace(".", "/");
        int ultimaBarra = keys.lastIndexOf('/');
        String jsonPath = keys.substring(0, ultimaBarra);
        String chaveParaSubstituir = keys.substring(ultimaBarra + 1);
        return new String[]{jsonPath, chaveParaSubstituir};
    }
	
	public void clear() {
		json = new JSONObject();   
	}

	public JSONObject get() {
		return json;
	}
	
	public JSONArray getArray() {
		return jsonArray;
	}
	
	/**
	 * Obtem um objeto JSON a partir de um caminho especificado.
	 * 
	 * Utiliza o JsonPath para extrair um objeto do JSON. O objeto encontrado e entao convertido para uma instancia de {@link JSONObject}.
	 * </p>
	 * Exemplo:
	 * 
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * E quiser obter o primeiro usuario como um objeto JSON, voce pode chamar o metodo da seguinte maneira:
	 * <pre>
	 * JSONObject usuarioJoao = getJSONObject("usuarios[0]");
	 * </pre>
	 * Onde "usuarios[0]" e o caminho para o primeiro usuario no array de usuarios.
	 * 
	 * @param pathObj O caminho JSON para o objeto desejado. Exemplo: "usuarios[0]" para obter o primeiro usuario. Esse caminho e uma expressao do tipo "JsonPath".
	 * @return O objeto JSON localizado pelo caminho fornecido.
	 */
	public JSONObject getJSONObject(String pathObj) {
		return new JSONObject((Map<?, ?>) JsonPath.from(json.toString()).getJsonObject(pathObj));
	}
	
	/**
	 * Obtem um objeto a partir de um caminho especificado e o converte para o tipo generico.
	 * 
	 * Utiliza o JsonPath para extrair um objeto do JSON, e entao o converte para o tipo especificado. 
	 * </p>
	 * Exemplo:
	 * 
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * Extrair um objeto especifico da lista de usuarios, voce pode chamar o metodo da seguinte maneira:
	 * <pre>
	 * JsonPath usuario = getJSONObject("usuarios[0]", JsonPath.class);
	 * </pre>
	 * Onde o caminho "usuarios[0]" especifica o primeiro usuario na lista de usuarios dentro do JSON.
	 * O metodo ira retornar o objeto {@link JsonPath.class}.
	 * 
	 * @param <T> O tipo do objeto que sera retornado apos a conversao.
	 * @param pathObj O caminho do objeto JSON a ser extraido do JSON principal. Esse caminho e uma expressao do tipo "JsonPath".
	 * @param genericType A classe que representa o tipo desejado para o objeto convertido.
	 * @return O objeto do tipo especificado, representando o conteudo extraido do JSON no caminho indicado.
	 */
	public <T> T getJSONObject(String pathObj, Class<T> genericType) {
		return convertObjectTo(JsonPath.from(json.toString()).getJsonObject(pathObj), genericType);
	}
	
	/**
	 * Retorna o primeiro objeto JSON de uma lista que contem um valor especifico.
	 * 
	 * Este metodo busca na lista de {@link JSONObject} e retorna  o primeiro que contem o valor em seu conteudo. 
	 * <p>
	 * Exemplo:
	 * <pre>
	 * List<JSONObject> resultado = getJSONObjectList(list, "Joao");
	 * </pre>
	 * 
	 * @param list A lista de objetos {@link JSONObject} a ser pesquisada.
	 * @param valorObj O valor a ser procurado nos objetos JSON.
	 * @return O primeiro objeto {@link JSONObject} que contem o valor ou {@code null} se nao encontrado.
	 */
	public JSONObject getJSONObjectList(List<JSONObject> list, String valorObj) {
		return list.stream().filter(jsonObj -> jsonObj.toString().contains(valorObj)).findFirst().orElse(null);
	}
	
	/**
	 * Retorna o primeiro objeto JSON de uma lista com base em um caminho e valor especificados.
	 * 
	 * Utiliza o  JsonPath para extrair um objeto de em uma lista obtida pelo caminho path, 
	 * que contem o valor especificado. O valor pode ser qualquer objeto e sera comparado 
	 * com os dados no JSON.
	 * </p>
	 * Exemplo:
	 *   Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * <pre>
	 * JSONObject resultado = getJSONObjectList("usuarios", "Joao");
	 * </pre>
	 * Onde o caminho "usuarios" especifica a lista de usuarios dentro do JSON.
	 * 
	 * @param pathList O caminho JSON para a lista de objetos a ser pesquisada. Esse caminho e uma expressao do tipo "JsonPath".
	 * @param valorObj O valor a ser procurado nos objetos JSON.
	 * @return O primeiro objeto {@link JSONObject} que contem o valor ou {@code null} se nao encontrado.
	 */
	public JSONObject getJSONObjectList(String pathList, Object valorObj) {
	    return getObjectGenericLists(pathList, valorObj, JSONObject.class);
	}

	/**
	 * Retorna uma lista de objetos JSON a partir de um caminho especificado.
	 * 
	 * Utiliza uma expressao do tipo "JsonPath" para localizar e extrair uma lista de objetos dentro de uma estrutura JSON.
	 * </p>
	 * Exemplo:
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * <pre>
	 * List<JSONObject> usuarios = getJSONObjectList("usuarios");
	 * </pre>
	 * Onde o caminho "usuarios" especifica a lista de usuarios dentro do JSON.
	 * 
	 * @param pathList O caminho JSON para a lista de objetos a ser obtida. Esse caminho e uma expressao do tipo "JsonPath".
	 * @return Uma lista de objetos {@link JSONObject} extraidos do JSON no caminho especificado.
	 */
	public List<JSONObject> getJSONObjectList(String pathList) {
		return getGenericLists(pathList, JSONObject.class);
	}

	/**
	 * Retorna um JSONArray a partir de um caminho especificado.
	 * 
	 * </p>
	 * Exemplo:
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * <pre>
	 * JSONArray usuarios = getJSONArray("usuarios");
	 * </pre>
	 * Onde o caminho "usuarios" especifica a lista de usuarios dentro do JSON.
	 * 
	 * @param pathList O caminho JSON para a lista de objetos a ser obtida e convertida em {@link JSONArray}. Esse caminho e uma expressao do tipo "JsonPath".
	 * @return Um {@link JSONArray} contendo os objetos extraidos do JSON no caminho especificado.
	 */
	public JSONArray getJSONArray(String pathList) {
		return new JSONArray(getObjectLists(pathList, Map.class));
	}

	/**
	 * Retorna o primeiro objeto de uma lista obtida de um caminho, filtrado por um valor especifico 
	 * e convertido para o tipo generico fornecido.
	 * 
	 * Obtem uma lista de objetos do JSON no caminho, 
	 * filtra os objetos que contem o valor especificado e, em seguida, converte o primeiro objeto correspondente para o tipo 
	 * generico fornecido.
	 * </p>
	 * Exemplo:
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * <pre>
	 * JsonPath resultado = getObjectGenericLists("usuarios", "Joao", JsonPath.class);
	 * </pre>
	 * Onde o caminho "usuarios" especifica a lista de usuarios e o valor "Joao" e utilizado para filtrar o objeto desejado.
	 * 
	 * @param <T> O tipo do objeto que sera retornado apos a conversao.
	 * @param pathList O caminho JSON para a lista de objetos a ser pesquisada. Esse caminho e uma expressao do tipo "JsonPath".
	 * @param valorObj O valor a ser procurado dentro dos objetos JSON.
	 * @param genericType A classe que representa o tipo desejado para o objeto convertido.
	 * @return O primeiro objeto do tipo especificado que contem o valor, ou {@code null} se nao encontrado.
	 */
	public <T> T getObjectGenericLists(String pathList, Object valorObj, Class<T> genericType) {
		return getObjectLists(pathList).stream().filter(jsonObj -> jsonObj.toString().contains(valorObj.toString()))
												 .map(jsonObj -> convertObjectTo(jsonObj, genericType))
												 .findFirst().orElse(null);
	}
	
	/**
	 * Retorna uma lista de objetos convertidos para o tipo generico, a partir de um caminho especificado.
	 * </p>
	 * Exemplo:
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * <pre>
	 * List<JsonObject> usuarios = getGenericLists("usuarios", JsonObject.class);
	 * </pre>
	 * Onde o caminho "usuarios" especifica a lista de usuarios no JSON e o tipo `JsonObject.class` e usado para converter 
	 * os objetos extraidos para o tipo desejado.
	 * 
	 * @param <T> O tipo do objeto que sera retornado apos a conversao.
	 * @param pathList O caminho JSON para a lista de objetos a ser obtida e convertida. Esse caminho e uma expressao do tipo "JsonPath".
	 * @param genericType A classe que representa o tipo desejado para os objetos convertidos.
	 * @return Uma lista de objetos do tipo especificado, contendo os dados extraidos e convertidos do JSON.
	 */
	public <T> List<T> getGenericLists(String pathList, Class<T> genericType) {
		return getObjectLists(pathList).stream().map(jsonObj -> convertObjectTo(jsonObj, genericType)).collect(Collectors.toList());
	}
	
	/**
	 * Converte um objeto {@link JSONObject} para um tipo generico especificado.
	 * 
	 * Usa um mapa de conversores predefinidos para transformar o objeto {@link JSONObject} em diferentes tipos,
	 * como {@link JsonPath}, {@link JsonObject}, {@link Map}, {@link Document}, entre outros. Se o tipo fornecido
	 * estiver presente no mapa de conversores, o objeto sera convertido de acordo. Caso contrario, o metodo recorre
	 * a um conversor generico adicional.
	 * 
	 * @param <T> O tipo generico para o qual o objeto sera convertido.
	 * @param jsonObj O objeto a ser convertido.
	 * @param genericType A classe do tipo para o qual o objeto sera convertido.
	 * @return O objeto convertido para o tipo especificado.
	 * @throws ClassCastException Se a conversao para o tipo fornecido falhar.
	 */
	
	public static <T> T convertObjectTo(Object jsonObj, Class<T> genericType) {
		
		Map<Class<?>, Function<Object, ?>> converters = 
				             Map.of(
									JSONObject.class, obj -> obj, 
									JsonPath.class, obj -> JsonPath.from(obj.toString()), 
									JsonObject.class, obj -> JsonParser.parseString(obj.toString()).getAsJsonObject(), 
									Map.class, obj -> new JSONObject(obj.toString()).toMap(),
									Document.class , obj ->  Document.parse(obj.toString()),
									org.json.simple.JSONObject.class,obj -> parsertSimpleJSONObject(obj.toString())
									); 
		
		Function<Object, ?> converter = converters.get(genericType);
	
		if (converter != null) {
			 JSONObject jsonObject = (jsonObj instanceof Map<?, ?>)
														 			? new JSONObject((Map<?, ?>) jsonObj)
											                        : new JSONObject((String) jsonObj);
			return genericType.cast(converter.apply(jsonObject));
		}
		return ObjectConverter.convertObjectTo(jsonObj, genericType);
	}
	
	/**
	 * Converte um objeto para uma instancia de {@link org.json.simple.JSONObject}.
	 * Analisar o objeto como uma string JSON e converte em uma instancia de {@link org.json.simple.JSONObject}.
	 * 
	 * @param obj O objeto a ser convertido para {@link org.json.simple.JSONObject}. O objeto sera convertido para string antes de ser analisado.
	 * @return Uma instancia de {@link org.json.simple.JSONObject} representando o objeto fornecido, ou {@code null} se a analise falhar.
	 */
	private static org.json.simple.JSONObject parsertSimpleJSONObject(Object obj) {
		try {
			return (org.json.simple.JSONObject) new JSONParser().parse(obj.toString());
		} catch (ParseException e) {
			return  new org.json.simple.JSONObject();
		}
	}
	
	/**
	 * Obtem uma lista de objetos a partir de um caminho especificado dentro de um JSON.
	 * </p>
	 * Exemplo:
	 * 
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * <pre>
	 * List<Object> usuarios = getObjectLists("usuarios");
	 * </pre>
	 * Onde o caminho "usuarios" especifica a localizacao da lista de usuarios dentro do JSON.
	 * 
	 * @param pathList O caminho JSON para a lista de objetos que se deseja extrair. Exemplo: "usuarios" para obter a lista de usuarios.
	 * 				   Esse caminho e uma expressao do tipo "JsonPath".
	 * @return Uma lista de objetos extraidos do JSON, com base no caminho especificado.
	 */
	public  List<Object> getObjectLists(String pathList) {
	  return JsonPath.from(json.toString()).getList(pathList);
	}
	
	/**
	 * Obtem uma lista de objetos de um tipo especifico a partir de um caminho especificado dentro de um JSON.
	 * </p>
	 * Exemplo:
	 * 
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * <pre>
	 * List<Map> usuarios = getObjectLists("usuarios", Map.class);
	 * </pre>
	 * Onde o caminho "usuarios" especifica a localizacao da lista de usuarios no JSON, e {@link Map.class} e o tipo de objeto que voce deseja retornar na lista.
	 * 
	 * @param <T> O tipo generico para os objetos na lista.
	 * @param pathList O caminho JSON para a lista de objetos que se deseja extrair. Exemplo: "usuarios" para obter a lista de usuarios.
	 * 				   Esse caminho e uma expressao do tipo "JsonPath".	
	 * @param genericType A classe do tipo para o qual os itens da lista serao convertidos.
	 * @return Uma lista de objetos do tipo especificado, extraidos do JSON com base no caminho fornecido.
	 */
	public <T> List<T> getObjectLists(String pathList, Class<T> genericType) {
		return  JsonPath.from(json.toString()).getList(pathList, genericType).stream().collect(Collectors.toList());
	}
	
	
	/**
	 * Obtem uma lista de objetos correspondentes a uma chave especifica a partir de um caminho.
	 * 
	 * Usa o caminho para extrair uma lista de objetos, e em seguida filtra os objetos
	 * que contem a chave especificada. Para cada objeto que contem a chave, o valor associado a chave e extraido
	 * e coletado em uma lista.
	 * </p>
	 * Exemplo:
	 * 
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * E quiser extrair todos os valores associados a chave "nome", voce pode chamar o metodo da seguinte maneira:
	 * <pre>
	 * List<Object> nomes = getKeyObjectList("usuarios", "nome");
	 * </pre>
	 * Onde o caminho "usuarios" especifica a localizacao da lista de usuarios no JSON, e "nome" e a chave que deseja extrair.
	 * 
	 * @param pathArray O caminho JSON que aponta para a lista de objetos que se deseja filtrar. Exemplo: "usuarios" para obter a lista de usuarios.
	 * 					Esse caminho e uma expressao do tipo "JsonPath".
	 * @param key A chave cujos valores devem ser extraidos de cada objeto da lista.
	 * @return Uma lista de objetos contendo os valores associados a chave especificada.
	 */
    public List<Object>  getKeyObjectList(String pathArray, String key) {
        return getJSONObjectList(pathArray).stream()
						                .filter(obj -> obj.has(key))
						                .map(obj -> obj.get(key))
						                .collect(Collectors.toList());
    }
 
    /**
     * Verifica se um valor especifico existe em uma lista de objetos JSON, com base em um caminho.
     * 
     * Obtem uma lista de objetos JSON a partir do caminho especificado, e verifica se algum desses objetos contem o valor. 
     * </p>
     * Exemplo:
	 * 
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "usuarios": [
	 *     {"nome": "Joao", "idade": 30},
	 *     {"nome": "Maria", "idade": 25}
	 *   ]
	 * }
	 * </pre>
	 * <pre>
     * boolean existe = existsValueInLista("usuarios", "Joao");
     * </pre>
     * Onde o caminho "usuarios" especifica a lista de objetos JSON, e o valor "Joao" e o valor que se deseja procurar.
     * 
     * @param pathArray O caminho JSON para a lista de objetos a ser verificada.
     * 					Esse caminho e uma expressao do tipo "JsonPath".
     * @param objeto O valor que se deseja verificar se existe na lista.
     * @return {@code true} se o valor for encontrado na lista, caso contrario {@code false}.
     */
    public boolean existsValueInLista(String pathArray, Object objeto) {
		return getJSONObjectList(pathArray).stream().anyMatch(e -> e.toString().contains(objeto.toString())); //ver o contains na list
	}
    
    /**
     * Verifica se um valor especifico existe em um objeto JSON, com base em um caminho.
     * 
     * Obtem um objeto JSON a partir do caminho especificado, e verifica se o valor fornecido esta contido nesse objeto.  
     * </p>
     * Exemplo:
	 * 
	 * Se voce tiver o seguinte JSON:
	 * <pre>
	 * {
	 *   "informacoesGerais": {
	 *				    "observacoes": "Exemplo de JSON com lista dentro de objetos.",
	 *				    "data": "2024-11-22",
     *			    	"criador": "Usuario",
	 *				    "versao": "1.0.0"
	 *				  }
	 * }
	 * </pre>
     * <pre>
     * boolean existe = existsValueInObject("informacoesGerais", "Usuario");
     * </pre>
     * Onde o caminho "informacoesGerais" especifica o objeto JSON, e o valor "Usuario" e o valor que se deseja verificar.
     * 
     * @param pathObject O caminho JSON para o objeto a ser verificado. Esse caminho e uma expressao do tipo "JsonPath".
     * @param objeto O valor que se deseja verificar se existe no objeto.
     * @return {@code true} se o valor for encontrado no objeto, caso contrario {@code false}.
     */
    public boolean existsValueInObject(String pathObject, Object objeto) {
		return getJSONObject(pathObject).toString().contains(objeto.toString());
	}
    
}
