package manager.db;

import static io.qameta.allure.Allure.step;

import java.lang.reflect.InvocationTargetException;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

import exception.AutomacaoBusinessException;
import io.qameta.allure.Allure;
import io.qameta.allure.model.Status;
import uteis.Log;


public class DriverFactoryJDBC {
	private  Connection connection;
	private  Statement statement;

	private void setConnection(ConnectionType connectionType) {
		try {
			Class.forName(connectionType.getDriver());
			connection = ((DriverManager) Class.forName(connectionType.getClassName()).getDeclaredConstructor().newInstance())
					.getConnection();
		} catch (ClassNotFoundException | InstantiationException | IllegalAccessException | SQLException | IllegalArgumentException | InvocationTargetException | NoSuchMethodException | SecurityException e) {
			throw new AutomacaoBusinessException(
					"Falha ao carregar driver JDBC: " + connectionType + " | " + e.getMessage(), e.getCause());
		}
	}

	private void setConnection(ConnectionType connectionType, String url) {
		try {
			Class.forName(connectionType.getDriver());
			connection = ((DriverManager) Class.forName(connectionType.getClassName()).getDeclaredConstructor().newInstance())
					.getConnection(url);
		} catch (ClassNotFoundException | InstantiationException | IllegalAccessException | SQLException | IllegalArgumentException | InvocationTargetException | NoSuchMethodException | SecurityException e) {
			throw new AutomacaoBusinessException(
					"Falha ao carregar driver JDBC: " + connectionType + " | " + e.getMessage(), e.getCause());
		}
	}
	
	private void setConnection(ConnectionType connectionType, String bd, String host, String port) {
		try {
			Class.forName(connectionType.getDriver());
			connection = ((DriverManager) Class.forName(connectionType.getClassName()).getDeclaredConstructor().newInstance())
					.getConnection(host, port, bd);
		} catch (ClassNotFoundException | InstantiationException | IllegalAccessException | SQLException | IllegalArgumentException | InvocationTargetException | NoSuchMethodException | SecurityException e) {
			throw new AutomacaoBusinessException(
					"Falha ao carregar driver JDBC: " + connectionType + " | " + e.getMessage(), e.getCause());
		}
	}
	
	private void conectar() {
		try {
			Log.info("Conectando do Banco: " + connection.getMetaData().getURL() + " | User: " + connection.getMetaData().getUserName());
			statement = connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, 
				    ResultSet.CONCUR_READ_ONLY);
		} catch (Exception e) {
			throw new AutomacaoBusinessException(
					"Falha ao conectar no banco de dados: " + connection.toString() + " | " + e.getMessage(), e.getCause());
		}
	}

	private void desconectar() {
		try {
			Log.info("Desconectando do Banco: " + connection.getMetaData().getURL() + " | User: " + connection.getMetaData().getUserName());
			connection.close();
		} catch (SQLException e) {
			throw new AutomacaoBusinessException(
					"Falha ao desconectar no banco de dados: " + connection.toString() + " | " + e.getMessage(), e.getCause());
		}
	}
	
	private ResultSet executeQuery(String query) {
		conectar();
		ResultSet rs;
			try {
				Log.info("Executando query: " + query);
				rs = statement.executeQuery(query);
				step(step -> {
					step.name("Executando de query - 'SELECT' | Registros localizados: " + getRowSize(rs));
					Allure.addAttachment("Query: ", query);
				});
				return rs;
			} catch (Exception e) {
				desconectar();
				Allure.step("Executando de query - 'SELECT'", Status.FAILED);
				throw new AutomacaoBusinessException(
						"Falha ao executar query: " + query + " | " + e.getMessage(), e.getCause());
			}
	}

	private void executeUpdate(String query) {
		conectar();
		int result;
		try {
			Log.info("Executando query: " + query);
			result = statement.executeUpdate(query);
			Log.info("Registros afetados: " + result);
			step(step -> {
				step.name("Executando de query - '" + query.split(" ")[0].toUpperCase() + "' | Registros afetados: " + result);
				Allure.addAttachment("Query: ", query);
			});
			desconectar();
		} catch (Exception e) {
			desconectar();
			Allure.step("Executando de query - '" + query.split(" ")[0].toUpperCase() + "'", Status.FAILED);
			throw new AutomacaoBusinessException(
					"Falha ao executar query: " + query + " | " + e.getMessage(), e.getCause());
		}
	}
	
	/**
	 * 
	 * @param dados
	 */
	
	private DriverFactoryJDBC configureConnection(String ... dados) {
		ConnectionType connection;
        
		try {
			connection = ConnectionType.valueOf(dados[0]);
		} catch (Exception e) {
			if(dados[0].contains("BD")) 
				connection = ConnectionType.SQL_SERVER;
			else 
				connection = ConnectionType.DB2;
		}
		
		switch (dados.length) {
		case 1:
			setConnection(connection);
			break;
			
		case 2:
			setConnection(connection, dados[0]);
			break;
			
		case 3:
			setConnection(connection, dados[1]);
			break;

		case 4:
			setConnection(connection, dados[0], dados[1], dados[2]);
			break;
			
		default:
			throw new AutomacaoBusinessException("Dados insuficientes ou incorretos para abrir conexao com BD");
		}
		return this;
	}
	
	/**
	 * Metodo insert
	 * @param dados
	 * @see 
	 * <pre>Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *</pre>
	 */	
	public void insert(String ... dados) {
		configureConnection(dados).executeUpdate(dados[dados.length-1]);
	}
	
	/**
	 * Metodo delete
	 * @param dados
	 * @see 
	 * <pre>Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *</pre>
	 */	
	public void delete(String ...dados) {
		configureConnection(dados).executeUpdate(dados[dados.length-1]);
	}
	
	/**
	 * Metodo update
	 * @param dados
	 * @see 
	 * <pre>Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *</pre>
	 */	
	public void update(String ... dados) {
		configureConnection(dados).executeUpdate(dados[dados.length-1]);
	}
	
	/**
	 * Metodo select com retorno ArrayList<String>
	 * @param dados
	 * @see 
	 * <pre>Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *</pre>
	 */	
	public ArrayList<String> select(String ... dados) {
		ResultSet resultSet = configureConnection(dados).executeQuery(dados[dados.length-1]);
		ArrayList<String> lista = new ArrayList<>();
		try {
			while (resultSet != null && resultSet.next()) {
				for (int i = 1; i <= resultSet.getMetaData().getColumnCount(); i++) {
					lista.add(resultSet.getString(i));
				}
			}
		} catch (SQLException e) {
			desconectar();
			throw new AutomacaoBusinessException("Problema no retorno da lista de objetos", e);
		}
		desconectar();
		return lista;		
	}
	
	/**
	 * Metodo select com retorno ArrayList<String> para objetos BLOB do oracle
	 * @param dados
	 * @see 
	 * <pre>Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *</pre>
	 */	
	public ArrayList<String> selectBlob(String ... dados) {
		ResultSet resultSet = configureConnection(dados).executeQuery(dados[dados.length-1]);
		ArrayList<String> lista = new ArrayList<>();
		try {
			while (resultSet != null && resultSet.next()) {
				for (int i = 1; i <= resultSet.getMetaData().getColumnCount(); i++) {
					Blob blob = resultSet.getBlob(i);
					lista.add(new String(blob.getBytes(i, (int) blob.length())));
				}
			}
		} catch (SQLException e) {
			desconectar();
			throw new AutomacaoBusinessException("Problema no retorno da lista de objetos", e);
		}
		desconectar();
		return lista;		
	}
	
	
	/**
	 * Metodo select com retorno String (concatenando o resultado com ;)
	 * @param dados
	 * @see 
	 * <pre>Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *</pre>
	 */		
	public String selectResultConcatenate(String ... dados) {
		ResultSet resultSet = configureConnection(dados).executeQuery(dados[dados.length-1]);
		StringBuilder resultadoConcatenado = new StringBuilder();
		try {
			while (resultSet != null && resultSet.next()) {
				for (int i = 1; i <= resultSet.getMetaData().getColumnCount(); i++) {
					resultadoConcatenado.append(resultSet.getString(i) + ";");
				}
			}
		} catch (SQLException e) {
			desconectar();
			throw new AutomacaoBusinessException("Problema no retorno da lista de objetos", e);
		}
		desconectar();
		return resultadoConcatenado.substring(0, resultadoConcatenado.length() - 1);		
	}
	
	/**
	 * Metodo select com retorno List<JSONobject>
	 * @param dados
	 * @see 
	 * <pre>Os dados devem seguir<b> rigorosamente o padrao</b> abaixo:
	 * 1 - Com 2 parametros (<b>ConnectionType.SQL_SERVER.name(), query</b>)
	 *    > Nesse caso, os dados de conexao serao extraidos do arquivo config.properties
	 *      
	 * 2 - Com 2 parametros (<b>urlConnection, query</b>)
	 *    > Nesse caso, a urlConnection deve conter todos os dados para abrir uma conexao JDBC, 
	 *    os dados de autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *    
	 * 3 - Com 4 parametros (<b>bdSchema, host, port, query)</b>
	 *    > Nesse caso, devem ser informados bdSchema, host, port e query, os dados de 
	 *    autenticaçao usuario e senha serao extraidos do arquivo config.properties.
	 *</pre>
	 */	
	public List<JSONObject> selectAsJson(String ... dados) {
		ResultSet resultSet = configureConnection(dados).executeQuery(dados[dados.length-1]);
		List<JSONObject> lista = new ArrayList<>();
		try {
		    // Itere sobre o ResultSet
			while (resultSet != null && resultSet.next()) {
		        // Crie um novo objeto JSON para cada linha
		        JSONObject jsonObject = new JSONObject();

		        // Adicione cada nome de coluna e valor ao objeto JSON
		        for (int i = 1; i <= resultSet.getMetaData().getColumnCount(); i++) {
					String nomeColuna = resultSet.getMetaData().getColumnLabel(i);
		            Object valorColuna = resultSet.getObject(i);
		            jsonObject.put(nomeColuna, valorColuna);
		        }

		        //AdicionaJson a lista
		        lista.add(jsonObject);
		    }
		} catch (SQLException e) {
			desconectar();
			throw new AutomacaoBusinessException("Problema no retorno da lista de objetos", e);
		}
		desconectar();
		return lista;		
	}
	
	private int getRowSize(ResultSet rs) {
		int size = 0;
        try {
        	rs.last();
            size = rs.getRow();
            rs.beforeFirst();
		} catch (Exception e) {}
        return size;	 
	}
	
	

	
}
