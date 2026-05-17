package com.example.consumerprofile.service;

import com.example.consumerprofile.exception.InvalidJsonPathException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class JsonProjectionService {

    public JsonNode project(JsonNode source, List<String> fields) {
        if (source == null) {
            return null;
        }
        if (CollectionUtils.isEmpty(fields)) {
            return source.deepCopy();
        }

        ObjectNode projection = JsonNodeFactory.instance.objectNode();
        for (String field : fields) {
            if (!StringUtils.hasText(field)) {
                throw new InvalidJsonPathException("Field path must not be blank");
            }
            JsonNode extracted = navigate(source, field);
            assign(projection, field, extracted.deepCopy());
        }
        return projection;
    }

    private JsonNode navigate(JsonNode source, String fieldPath) {
        JsonNode current = source;
        for (String segment : fieldPath.split("\\.")) {
            if (!StringUtils.hasText(segment)) {
                throw new InvalidJsonPathException("Invalid field path: " + fieldPath);
            }
            if (current.isArray()) {
                int index = parseIndex(segment, fieldPath);
                if (index >= current.size()) {
                    throw new InvalidJsonPathException("Array index out of range for field path: " + fieldPath);
                }
                current = current.get(index);
                continue;
            }
            current = current.get(segment);
            if (current == null) {
                throw new InvalidJsonPathException("Field path not found: " + fieldPath);
            }
        }
        return current;
    }

    private void assign(ObjectNode target, String fieldPath, JsonNode value) {
        String[] segments = fieldPath.split("\\.");
        JsonNode cursor = target;
        for (int index = 0; index < segments.length - 1; index++) {
            String segment = segments[index];
            String nextSegment = segments[index + 1];

            if (cursor.isObject()) {
                ObjectNode objectNode = (ObjectNode) cursor;
                JsonNode next = objectNode.get(segment);
                if (next == null) {
                    next = isArrayIndex(nextSegment) ? JsonNodeFactory.instance.arrayNode() : JsonNodeFactory.instance.objectNode();
                    objectNode.set(segment, next);
                }
                cursor = next;
                continue;
            }

            if (cursor.isArray()) {
                ArrayNode arrayNode = (ArrayNode) cursor;
                int arrayIndex = parseIndex(segment, fieldPath);
                ensureArraySize(arrayNode, arrayIndex);
                JsonNode next = arrayNode.get(arrayIndex);
                if (next == null || next.isNull()) {
                    next = isArrayIndex(nextSegment) ? JsonNodeFactory.instance.arrayNode() : JsonNodeFactory.instance.objectNode();
                    arrayNode.set(arrayIndex, next);
                }
                cursor = next;
            }
        }

        String leaf = segments[segments.length - 1];
        if (cursor.isObject()) {
            ((ObjectNode) cursor).set(leaf, value);
            return;
        }
        if (cursor.isArray()) {
            int arrayIndex = parseIndex(leaf, fieldPath);
            ArrayNode arrayNode = (ArrayNode) cursor;
            ensureArraySize(arrayNode, arrayIndex);
            arrayNode.set(arrayIndex, value);
            return;
        }
        throw new InvalidJsonPathException("Unable to assign field path: " + fieldPath);
    }

    private void ensureArraySize(ArrayNode arrayNode, int arrayIndex) {
        while (arrayNode.size() <= arrayIndex) {
            arrayNode.addNull();
        }
    }

    private int parseIndex(String value, String fieldPath) {
        if (!isArrayIndex(value)) {
            throw new InvalidJsonPathException("Expected numeric array index in field path: " + fieldPath);
        }
        return Integer.parseInt(value);
    }

    private boolean isArrayIndex(String value) {
        return value.chars().allMatch(Character::isDigit);
    }
}
