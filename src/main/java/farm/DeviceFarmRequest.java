package farm;

import java.util.List;
import java.util.Properties;

import asserts.CheckPoint;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import manager.api.Request;

public class DeviceFarmRequest extends Request{
	
	JsonPath jsonObject;
	static String AUTH_TOKEN = "6a097a7ce0b24a6b8ece7fa70cfca6ecb1d6f8f9eafd46b4b73a11a66a1ef3b4";
	static Properties PROPS = CheckPoint.PROPS;

	
	public DeviceFarmRequest() {
		createRequest()
			.baseUri(PROPS.getProperty("url.farm", "http://10.242.2.12:80"))
			.addHeader("Authorization", "Bearer " + PROPS.getProperty("auth.token", AUTH_TOKEN));
	}

	/**
	 * Verifica disponibilidade do servidor do Farm
	 * @return
	 */
	public boolean isAliveSTF() {
		try {
			get("/api/v1/devices");
			return true;
		} catch (Exception e) {
			return false;
		}
	}
	
	/**
	 * Retorna lista de dispositivos
	 * @return
	 */
	public List<Object> getDeviceList() {
		return get("/api/v1/devices/")
				.getResponse()
					.getBody().jsonPath()
						.getList("devices.serial");
	} 
	
	/**
	 * Obtem todas as informacoes do device
	 * @param serial
	 * @return
	 */
	public JsonPath getDeviceInfo(String serial) {
		return get("/api/v1/devices/" + serial)
				.getResponse()
					.getBody().jsonPath();
		
	}
	
	/**
	 * Retorna status do dispositivo
	 * @param serial
	 * @return
	 */
	public boolean getStatusDevice(String serial) {
		return get("/api/v1/devices/" + serial)
				.getResponse()
					.getBody().jsonPath()
						.get("device.owner")!=null;
	}
	
	/**
	 * Retorna as informacoes do usuario
	 * @return 
	 * @return
	 */
	public JsonPath getUser(){
		return get("/api/v1/user")
				.getResponse()
					.getBody().jsonPath();
	}
	
	/**
	 * Retorn AccessToken do usuario
	 * @param email
	 * @return
	 */
	public List<String> getUserAccessTokens(String email){
		return get("/api/v1/user")
				.getResponse()
					.getBody().jsonPath()
						.getList("/api/v1/users/" + email + "/accessTokens");
	}
	
	/**
	 * Reserva o dispositivo no pool
	 * @param serial
	 */
	public void setUserDevice(String serial) {
		post("{\"serial\":\"" + serial + "\",\"timeout\":" + PROPS.getOrDefault("timeout.farm", 7200000) + "}", "/api/v1/user/devices");
	}
	
	/**
	 * Libera o dispositivo para o pool
	 * @param serial
	 */
	public void deleteUserDevice(String serial) {
		delete("/api/v1/user/devices/" + serial);		
	}
	
	/**
	 * Reserve o dispositivo para conexoes remotas
	 * @param serial
	 */
	public void setUserRemoteConnect(String serial) {
		post("/api/v1/user/devices/" + serial + "/remoteConnect");		
	}	
	
	/**
	 * Libera o dispositivo de conexoes remotas para o pool
	 * @param serial
	 */
	public void deleteUserRemoteConnect(String serial) {
		delete("/api/v1/user/devices/" + serial + "/remoteConnect");		
	}
	
	/**
	 * Retorna API para consultas genericas
	 * @param path
	 * @return Response Object
	 */
	public Response getGeneric(String path) {
		return get(path).getResponse();
	}		
}
