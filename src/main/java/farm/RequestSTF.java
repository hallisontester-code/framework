package farm;

import static io.restassured.RestAssured.given;

import java.util.List;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
@Deprecated
public class RequestSTF {
		RequestSpecification request;
		public JsonPath jsonObject;
		static String AUTH_TOKEN = "995fa5791bf84faaa7c4a4e2ecb296b921a80381642c47379d65b8f9b67e83bd";


		public RequestSTF(String uriBase) {
			request = new RequestSpecBuilder().
					setContentType(ContentType.JSON).
					setBaseUri(uriBase).				
					addHeader("Authorization", "Bearer " + AUTH_TOKEN).
					build();		
		}

		public boolean isAliveSTF() {
			try {
				get("/api/v1/devices");
				return true;
			} catch (Exception e) {
				return false;
			}
		}
		
		public List<Object> getDeviceList() {
			return get("/api/v1/devices/")
						.getBody().jsonPath()
							.getList("devices");
		} 
		
		public boolean getStatusDevice(String serial) {
			return get("/api/v1/devices/" + serial).getBody().jsonPath().getBoolean("device.remoteConnect");
		}
		
		public void setUserDevice(String serial) {
			post("{\"serial\":\"" + serial + "\"}", "/api/v1/user/devices");			
		}
		
		public void deleteUserDevice(String serial) {
			delete("/api/v1/user/devices/" + serial);		
		}
				
		private Response post(Object json,String path) {
			return given().
					spec(request).
					basePath(path).
					body(json).
					when().
					post();
		}
		
		private Response delete(String path) {
			return given().
					spec(request).
					basePath(path).
					when().
					delete();
		}

		private Response get(String path) {
			return given().
					spec(request).
					when().
					get(path);
		}
		
		public static void main(String[] args) {
			RequestSTF stf = new RequestSTF("http://192.168.15.142:80");
			System.out.println(stf.getDeviceList());
//			stf.getStatusDevice(AUTH_TOKEN);
		}
}
