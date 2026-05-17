package com.example.consumerprofile.controller;

import com.example.consumerprofile.dto.MnRDetailInput;
import com.example.consumerprofile.model.MnRDetail;
import com.example.consumerprofile.service.MnRDetailService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Controller
@Validated
public class MnRDetailGraphQlController {

    private final MnRDetailService mnRDetailService;

    public MnRDetailGraphQlController(MnRDetailService mnRDetailService) {
        this.mnRDetailService = mnRDetailService;
    }

    @QueryMapping
    public JsonNode mnRDetail(@Argument Long id, @Argument List<String> fields) {
        return mnRDetailService.getProjectedValue(id, fields);
    }

    @QueryMapping
    public List<MnRDetail> mnRDetails() {
        return mnRDetailService.findAll();
    }

    @MutationMapping
    public MnRDetail createMnRDetail(@Argument @Valid MnRDetailInput input) {
        return mnRDetailService.create(input);
    }

    @MutationMapping
    public MnRDetail updateMnRDetail(@Argument Long id, @Argument @Valid MnRDetailInput input) {
        return mnRDetailService.update(id, input);
    }

    @MutationMapping
    public Boolean deleteMnRDetail(@Argument Long id) {
        mnRDetailService.delete(id);
        return Boolean.TRUE;
    }
}
