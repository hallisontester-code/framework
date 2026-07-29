package uteis;

import java.util.Base64;

import org.json.JSONObject;

import io.restassured.path.json.JsonPath;

public class JWT_Util {

	public JWT_Util() {	
		
	}
	
	/**
	 * Retorn parte especifica de um JWT
	 * @param jwt
	 * @param part - posicao da fracao do JWT
	 * @param field - caso o campo a ser extraido possua hierarquia separar por ponto "resultado.nomePessoa"
	 * @see Exemplo: JWT_Util.getValueJWT(jwt, 1, "sub")
	 * @return  
	 */
	public static String getValueJWT(String jwt, int part, String field) {
		return new JsonPath(decodeBase64(jwt, part).toString()).getString(field);
	}
	
	/**
	 * Retorn parte especifica de um JWT
	 * @param jwt
	 * @param field - caso o campo a ser extraido possua hierarquia separar por ponto "resultado.nomePessoa"
	 * @see Exemplo: JWT_Util.getValueJWT(jwt, 1, "sub")
	 * @return
	 */
	public static String getValueJWT(String jwt, String field) {
		return new JsonPath(decodeBase64(jwt).toString()).getString(field);
	}
	
	/**
	 * Decodifica parte especifica de um JWT 
	 * @param jwt
	 * @param part
	 * @return
	 */
	public static JSONObject decodeBase64(String jwt, int part) {
		String[] parts = jwt.split("\\.");
		return decodeBase64(parts[part]);
	}

	/**
	 * Decodifica um JWT 
	 * @param jwt
	 * @return
	 */
	public static JSONObject decodeBase64(String jwt) {		
		
		return new JSONObject(new String(Base64.getDecoder().decode(jwt)));
	}
	
	/**
	 * Encode Strig 
	 * @param String
	 * @return
	 */
	public static String encodeBase64(String originalInput) {		
		
		return Base64.getEncoder().encodeToString(originalInput.getBytes());
	}
	
}
