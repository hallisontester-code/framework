package manager.api;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URI;
import java.net.URLConnection;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
 


public class Connection_JsonServer {

	/** 
	 * Metodo para envio de requisicao REST/JSON
	 * @param url
	 * @param arquivoJSON
	 */
	public String enviarRequisicao_JSON(String URL_Servidor, String msgJSON) {
		String result;
		try {
 
			JSONObject jsonObject = (JSONObject) new JSONParser().parse(msgJSON);
			System.out.println(jsonObject);
 
			try {
				URLConnection connection = URI.create(URL_Servidor).toURL().openConnection();
				connection.setDoOutput(true);
				connection.setRequestProperty("Content-Type", "application/json");
				connection.setConnectTimeout(10000);
				connection.setReadTimeout(10000);
				OutputStreamWriter out = new OutputStreamWriter(connection.getOutputStream());
				out.write(jsonObject.toString());
				out.close();
 
				BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
 
				while (in.readLine() != null) {
				}
				result = "Mensagem enviada com sucesso!";
				in.close();
			} catch (Exception e) {
				result = "\nErro ao enviar mensagem";
				e.printStackTrace();
			}
			return result;
		} catch (Exception e) {
			result = "\nErro ao tentar conectar no servidor!";
			e.printStackTrace();
		}
		return result;
	}
}

