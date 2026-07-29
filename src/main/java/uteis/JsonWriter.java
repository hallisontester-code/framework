package uteis;

import java.io.FileWriter;
import java.io.IOException;

import org.json.JSONArray;

import exception.AutomacaoBusinessException;
import io.restassured.path.json.JsonPath;

public class JsonWriter {
	FileWriter writeFile;

	public JsonWriter(String path) {
		try {
			writeFile = new FileWriter(path);
		} catch (IOException e) {
			Log.info(">> JsonWriter: " + e.getMessage());
		}
	}

	/**
	 * Usado para escrever em um arquivo json
	 * 
	 * @param fileName -> Informar o caminho completo do arquivo
	 * @param array    -> estrutura json a ser escrita
	 * @implSpec <br>
	 *           <b>Exemplo:</b> <br>
	 *           JsonWriter.write("src//main//resources//datapools//File.json",
	 *           {"path": "/spi-lancamentos/infracoes"}
	 */
	public void write(JSONArray array) {

		try {
			writeFile.write(JsonPath.from(array.toString()).prettify());
			writeFile.close();
		} catch (Exception e) {
			throw new AutomacaoBusinessException("Falha na escrita do arquivo", e);
		}

	}

}
