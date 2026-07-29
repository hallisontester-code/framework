package asserts;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.stream.StreamSupport;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;


public class JsonSchemaCheckVersion {


	/**
	 * Verificar versao do schema draft baseado em keyword da versao do draft
	 * 
	 * @param schemaNode
	 * @return
	 */
	public static JsonSchemaFactory getJsonSchemaFactory(JsonNode schemaNode) {

		// Keywords introduced in different drafts
		Map<String, SpecVersion.VersionFlag> versionKeywords = new HashMap<>();
		// Draft-04
		versionKeywords.put("definitions", SpecVersion.VersionFlag.V4);
		versionKeywords.put("dependencies", SpecVersion.VersionFlag.V4);
		versionKeywords.put("patternProperties", SpecVersion.VersionFlag.V4);
		// Draft-06
		versionKeywords.put("contains", SpecVersion.VersionFlag.V6);
		versionKeywords.put("propertyNames", SpecVersion.VersionFlag.V6);
		versionKeywords.put("examples", SpecVersion.VersionFlag.V6);
		// Draft-07
		versionKeywords.put("if", SpecVersion.VersionFlag.V7);
		versionKeywords.put("then", SpecVersion.VersionFlag.V7);
		versionKeywords.put("else", SpecVersion.VersionFlag.V7);
		versionKeywords.put("const", SpecVersion.VersionFlag.V7);
		versionKeywords.put("readOnly", SpecVersion.VersionFlag.V7); 
		versionKeywords.put("writeOnly", SpecVersion.VersionFlag.V7);  
		// Draft-2019-09
		versionKeywords.put("$id", SpecVersion.VersionFlag.V201909);
		versionKeywords.put("$anchor", SpecVersion.VersionFlag.V201909);
		versionKeywords.put("$recursiveRef", SpecVersion.VersionFlag.V201909);
		versionKeywords.put("$recursiveAnchor", SpecVersion.VersionFlag.V201909);
		versionKeywords.put("dependentRequired", SpecVersion.VersionFlag.V201909);
		versionKeywords.put("dependentSchemas", SpecVersion.VersionFlag.V201909);
		versionKeywords.put("unevaluatedProperties", SpecVersion.VersionFlag.V201909);
		versionKeywords.put("unevaluatedItems", SpecVersion.VersionFlag.V201909);
		// Draft-2020-12
		versionKeywords.put("$defs", SpecVersion.VersionFlag.V202012);
		versionKeywords.put("$dynamicRef", SpecVersion.VersionFlag.V202012);
		versionKeywords.put("$dynamicAnchor", SpecVersion.VersionFlag.V202012);
		versionKeywords.put("prefixItems", SpecVersion.VersionFlag.V202012);


		return versionKeywords.entrySet().stream()
				.filter(entry -> containsKeyword(schemaNode, entry.getKey())) 
				.map(Map.Entry::getValue)
				.findFirst()
				.map(JsonSchemaFactory::getInstance)
				.orElse(JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7));
	}


	/**
	 * Verificar se keyword existe no json schema
	 * 
	 * @param node
	 * @param keyword
	 * @return
	 */
	private static boolean containsKeyword(JsonNode node, String keyword) {
		if (node.has(keyword)) {
			return true;
		}

		if (node.isObject() || node.isArray()) {
			Iterator<JsonNode> elements = node.elements();
			return StreamSupport.stream(((Iterable<JsonNode>) () -> elements).spliterator(), false)
					.anyMatch(child -> containsKeyword(child, keyword));
		}
		return false;
	}

	/**
	 * Aplicar uso default da keyword additionalProperties
	 * 
	 * @param schemaNode
	 * @return
	 */
	public static void enforceAdditionalProperties(JsonNode schemaNode) {
		if (schemaNode.isObject()) {
			ObjectNode objectNode = (ObjectNode) schemaNode;

			if (!objectNode.has("additionalProperties") && objectNode.has("properties") ) {
				objectNode.put("additionalProperties", false);
			}

			if (objectNode.has("properties")) {
				objectNode.get("properties").forEach(JsonSchemaCheckVersion::enforceAdditionalProperties);
			}

			if (objectNode.has("items")) {
				enforceAdditionalProperties(objectNode.get("items"));
			}
		}
	}
}
