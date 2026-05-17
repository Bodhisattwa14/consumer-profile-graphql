package com.example.consumerprofile.service;

import com.example.consumerprofile.dto.MnRDetailInput;
import com.example.consumerprofile.exception.InvalidJsonPayloadException;
import com.example.consumerprofile.exception.ResourceNotFoundException;
import com.example.consumerprofile.model.MnRDetail;
import com.example.consumerprofile.repository.MnRDetailRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Service
public class MnRDetailService {

    private final MnRDetailRepository repository;
    private final ObjectMapper objectMapper;
    private final JsonProjectionService jsonProjectionService;

    public MnRDetailService(MnRDetailRepository repository,
                            ObjectMapper objectMapper,
                            JsonProjectionService jsonProjectionService) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.jsonProjectionService = jsonProjectionService;
    }

    @Transactional(readOnly = true)
    public JsonNode getProjectedValue(Long id, List<String> fields) {
        MnRDetail detail = findById(id);
        if (CollectionUtils.isEmpty(fields)) {
            return detail.getValue().deepCopy();
        }
        return jsonProjectionService.project(detail.getValue(), fields);
    }

    @Transactional(readOnly = true)
    public List<MnRDetail> findAll() {
        return repository.findAll();
    }

    @Transactional
    public MnRDetail create(MnRDetailInput input) {
        MnRDetail detail = new MnRDetail();
        detail.setValue(parseJson(input.value()));
        return repository.save(detail);
    }

    @Transactional
    public MnRDetail update(Long id, MnRDetailInput input) {
        MnRDetail existing = findById(id);
        existing.setValue(parseJson(input.value()));
        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        MnRDetail existing = findById(id);
        repository.delete(existing);
    }

    @Transactional(readOnly = true)
    public MnRDetail findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MnRDetail not found for id: " + id));
    }

    private JsonNode parseJson(String rawJson) {
        try {
            return objectMapper.readTree(rawJson);
        } catch (JsonProcessingException exception) {
            throw new InvalidJsonPayloadException("The supplied payload is not valid JSON", exception);
        }
    }
}
