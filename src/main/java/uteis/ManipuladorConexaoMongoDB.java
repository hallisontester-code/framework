/**
 * As informacoes para criacao desta classe
 * foram retiradas dos sites abaixo.
 *  - http://mongodb.github.io/mongo-java-driver/3.6/driver/getting-started/quick-start/
 *  - http://mongodb.github.io/mongo-java-driver/3.6/driver/tutorials/perform-write-operations/
 *  - https://docs.mongodb.com/manual/reference/operator/query/
 */

package uteis;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoIterable;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;

public class ManipuladorConexaoMongoDB {

	private static ThreadLocal<MongoClient> mongoClient = new ThreadLocal<MongoClient>();
	private static  ThreadLocal<MongoDatabase> database = new ThreadLocal<MongoDatabase>();
	private static MongoCursor<Document> cursor = null;
	private static MongoCollection<Document> collection = null;

	/**
	 * Metodo para manipular conexoes com banco de dados MongoBD
	 */
	public ManipuladorConexaoMongoDB(String host, String porta, String banco,
			String user, String senha) {
		mongoClient.set(MongoClients.create("mongodb://" + user + ":" + senha + "@" + host + ":" + porta + "," + host + ":" + porta + "/" + banco));
		database.set(mongoClient.get().getDatabase(banco));
	}
	
	public ManipuladorConexaoMongoDB(String URI, String banco) {
		mongoClient.set(MongoClients.create(URI));
		database.set(mongoClient.get().getDatabase(banco));
	}

	public void fecharConexao() {
		mongoClient.get().close();
	}
	/**
	 * @return Tipo: List<String> - Todas as tabelas da base
	 */
	public List<String> getTabelas() {
		List<String> list = new ArrayList<String>();
		MongoIterable <String> collectionsNames = database.get().listCollectionNames();
		for (String collectionName: collectionsNames) {
			list.add(collectionName);
		}
		fecharConexao();
		return list;

	}

	/**
	 * @param tabela
	 * @return retorna lista de registros na tabela
	 */
	public List<String> getRegistros(String tabela) {
		List<String> list = new ArrayList<String>();
		collection = database.get().getCollection(tabela);
		cursor = collection.find().iterator();

		try {
			while (cursor.hasNext()) {
				list.add(cursor.next().toJson());
			}
		} finally {
			cursor.close();
		}
		fecharConexao();
		return list;
	}

	/**
	 * @param tabela
	 * @return retorna lista de registros na tabela
	 */
	public List<String> getRegistrosOrder(String tabela, Bson condicao, Object key) {
		List<String> list = new ArrayList<String>();
		collection = database.get().getCollection(tabela);
		cursor = collection.find().sort(condicao).limit(1).iterator();

		try {
			while (cursor.hasNext()) {
				list.add(cursor.next().get(key).toString());				
			}
		} finally {
			cursor.close();
		}
		fecharConexao();
		return list;
	}
	
	/**
	 * @param tabela
	 * @return retorna lista de registros na tabela
	 */
	public Object getLastRegisterFilterOrder(String tabela, Bson condicao, Bson order, Object key) {
		Object result = null;
		collection = database.get().getCollection(tabela);
		cursor = collection.find(condicao).sort(order).limit(1).iterator();

		try {
			result = cursor.next().get(key);				
		} finally {
			cursor.close();
		}
		fecharConexao();
		return result;
	}

	/**
	 * @param tabela
	 * @param condicao - Ex1: new Document("cooperativa","4364").append("conta","43")
	 *                   Ex2: Filters.eq("price", 0.99),Filters.eq("price", "1.99")
	 * @return retorna lista de registros, retornando somente a coluna declarada
	 */
	public List<String> getRegistros(String tabela, Bson allQuery, Object key) {
		List<String> list = new ArrayList<String>();
		collection = database.get().getCollection(tabela);
		cursor = collection.find(allQuery).iterator();
		try {
			while (cursor.hasNext()) {
				list.add(cursor.next().get(key).toString());				
			}
		} finally {
			cursor.close();
		}
		fecharConexao();
		return list;
	}

	/**
	 * @param tabela
	 * @param condicao - Ex1: eq("nome", "Teste Cadastro Auto")
	 *                   Ex2: Filters.eq("price", 0.99),Filters.eq("price", "1.99")
	 * @return retorna lista de registros encontrados podendo ser um ou mais
	 */
	public List<String> getRegistros(String tabela, Bson condicao) {
		List<String> list = new ArrayList<String>();
		collection = database.get().getCollection(tabela);
		cursor = collection.find(condicao).iterator();
		try {
			while (cursor.hasNext()) {
				list.add(cursor.next().toJson());
			}
		} finally {
			cursor.close();
		}
		fecharConexao();
		return list;
	}
	
	
	/**
	 * @param tabela
	 * @param condicao - Ex1: eq("nome", "Teste Cadastro Auto")
	 *                   Ex2: Filters.eq("price", 0.99),Filters.eq("price", "1.99")
	 * @return retorna lista de registros encontrados podendo ser um ou mais
	 */
	public List<String> getRegistrosOrdenados(String tabela, Bson condicao, Bson ordenacao) {
		List<String> list = new ArrayList<String>();
		collection = database.get().getCollection(tabela);
		cursor = collection.find(condicao).sort(ordenacao).iterator();
		try {
			while (cursor.hasNext()) {
				list.add(cursor.next().toJson());
			}
		} finally {
			cursor.close();
		}
		fecharConexao();
		return list;
	}
	
	/**
	 * @param tabela
	 * @param condicao - Ex1: eq("nome", "Teste Cadastro Auto")
	 *                   Ex2: Filters.eq("price", 0.99),Filters.eq("price", "1.99")
	 * @return retorna lista de registros encontrados podendo ser um ou mais
	 */
	public List<Object> getRegistrosObject(String tabela, Bson condicao) {
		List<Object> list = new ArrayList<Object>();
		collection = database.get().getCollection(tabela);
		cursor = collection.find(condicao).iterator();
		try {
			while (cursor.hasNext()) {
				list.add(cursor.next());
			}
		} finally {
			cursor.close();
		}
		fecharConexao();
		return list;
	}


	/**
	 * @param tabela
	 * @return retorna ultimo de registro inserido na tabela
	 */
	public List<String> getUltimoRegistro(String tabela) {
		List<String> list = new ArrayList<String>();
		collection = database.get().getCollection(tabela);
		//		cursor = collection.find().sort(orderBy(descending("_id"))).limit(1).iterator();
		try {
			while (cursor.hasNext()) {
				list.add(cursor.next().toJson());
			}
		} finally {
			cursor.close();
		}
		fecharConexao();
		return list;
	} 

	/**
	 * @param tabela
	 * @param condicao - Ex: eq("nome", "Teste Cadastro Auto")
	 * @return retorna quantidade de registros deletados
	 */
	public String deletarRegistro(String tabela, Bson condicao) {
		collection = database.get().getCollection(tabela);
		DeleteResult count = collection.deleteMany(condicao);
		fecharConexao();
		Log.info("MongoDB - Registros Removidos: " + count.getDeletedCount());
		return String.valueOf(count.getDeletedCount());
	}


	/**
	 * @param tabela
	 * @param condicao - Ex: eq("nome", "Teste Cadastro Auto")
	 * 					 Ex2: Filters.eq("price", 0.99),Filters.eq("price", "1.99")
	 * @param set Ex uma mudanca: set("celular", "6198888888")
	 * @param set Ex duas mudancas: combine(set("celular", "6198888888"), set("nomeMae", "Teste Update Mae"))
	 * @return 
	 * @see Exemplo de Update - update("carteiras", eq("nome", "Teste Cadastro Auto"), combine(set("celular", "6198888888"), set("nomeMae", "Teste Update Mae")));
	 */
	public String update(String tabela, Bson condicao, Bson set) {
		collection = database.get().getCollection(tabela);
		UpdateResult count = collection.updateMany(condicao, set);
		fecharConexao();
		Log.info("MongoDB - Registros Alterados: " + count.getModifiedCount());
		return String.valueOf(count.getModifiedCount());
	}

	/**
	 * @param tabela
	 * @param condicao - Ex: eq("cpf", "cpf")
	 * @param String Json 
	 * @return 
	 */
	public String replaceOne(String tabela, Bson condicao, String JsonString) {
		Document doc = Document.parse(JsonString);
		collection = database.get().getCollection(tabela);
		UpdateResult count = collection.replaceOne(condicao, doc);
		fecharConexao();
		Log.info("MongoDB - Registros Alterados: " + count.getModifiedCount());
		return String.valueOf(count.getModifiedCount()) ;
	}

	/**
	 * Recupera registros executando uma operacao de lookup entre duas colecoes e aplicando uma condicao especifica.
	 *
	 * @param collectionOrigin O nome da colecao de origem.
	 * @param collectionJoin O nome da colecao a ser unida.
	 * @param localField O campo na colecao de origem para correspondencia.
	 * @param foreignField O campo na colecao de união para correspondencia.
	 * @param out O nome do campo para armazenar os documentos unidos.
	 * @param condicao A condicao para filtrar os resultados (por exemplo, Filters.eq("status", "ativo")).
	 * @return Uma lista de strings JSON representando os documentos unidos.
	 */
	public List<String> getRegistrosLookup(String collectionOrigin, String collectionJoin, String localField, String foreignField, String out, Bson condicao) {
		List<String> list = new ArrayList<>();
		collection = database.get().getCollection(collectionOrigin);
		collection.aggregate(
				  Arrays.asList(
						  Aggregates.lookup(collectionJoin, localField, foreignField, out),
				          Aggregates.match(condicao)
				  )
				).forEach(e -> list.add(e.toJson()));		
		
		fecharConexao();
		return list;
	}
	
	/**
	 * Insere um unico documento em uma colecao.
	 * @param collectionOrigin colecao a ser inserido o documento
	 * @param jsonString texto JSON
	 * @see Exemplo  { "idPessoa": 1232321, "idInstituicao": 322, "aprovacoes": { "resgate": { "dadosInclusao": { "data": "2023-01-27T14:01:43.955Z" } } } }
	 */
	public ObjectId insertOneRegistro(String collectionOrigin, String jsonString) {
		Document doc = Document.parse(jsonString);
		collection = database.get().getCollection(collectionOrigin);
		InsertOneResult result = collection.insertOne(doc);
		fecharConexao();
		return result.getInsertedId().asObjectId().getValue();
	}
	
} 
