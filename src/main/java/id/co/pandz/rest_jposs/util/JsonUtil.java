package id.co.pandz.rest_jposs.util;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.fge.jackson.JsonLoader;

import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class JsonUtil {
    private static ObjectMapper objectMapper;

    static {
        objectMapper = new ObjectMapper();
    }

    public static <T> String toJson(T obj) throws JsonProcessingException {
        return objectMapper.writeValueAsString(obj);
    }

    public static <T> T fromJson(String json, Class<T> clazz) throws Exception {
        return objectMapper.readValue(json.getBytes(), clazz);
    }

    public static <T> T fromJson(String json, TypeReference<T> valueTypeRef) throws Exception {
        return objectMapper.readValue(json.getBytes(), valueTypeRef);
    }

    public static <T> T json2Dto(String jsonStr, Class<T> dto) throws JsonParseException, JsonMappingException, IOException {
        return objectMapper.readValue(jsonStr.getBytes(), dto);
    }

    public static <T> List<T> json2ListDto(String jsonStr, Class<T> dto) throws JsonParseException, JsonMappingException, IOException {
        return objectMapper.readValue(jsonStr.getBytes(), objectMapper.getTypeFactory().constructCollectionType(List.class, dto));
    }

    public static Map<String, Object> convertValueToMap(JsonNode jn) {
        return objectMapper.convertValue(jn, new TypeReference<Map<String, Object>>(){});
    }

    public static String getString(JsonNode jsonNode, String field) {
        JsonNode node = jsonNode.findValue(field);
        return node.asText();
    }

    public static Long getLong(JsonNode jsonNode, String field) {
        JsonNode node = jsonNode.findValue(field);
        return node.asLong();
    }

    public static ObjectNode createObjectNode() {
        return objectMapper.createObjectNode();
    }

    public static void main(String[] args) throws IOException {
        JsonNode jn = JsonLoader.fromString("{\"nik\":\"331012020920\"}");
        Iterator<String> fieldNames = jn.fieldNames();
        for (Iterator<String> iterator = fieldNames; fieldNames.hasNext();) {
            String type = iterator.next();
            System.out.println(type);
        }
    }
}
