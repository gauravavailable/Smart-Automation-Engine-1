package org.jsp.smartautomationengine.controller;

import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.UpdateStatusDto;
import org.jsp.smartautomationengine.dto.WorkFlowDto;
import org.jsp.smartautomationengine.service.WorkFlowServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
public class WorkFlowController {

    public static final Logger LOGGER = LoggerFactory.getLogger(WorkFlowController.class);
    @Autowired
    WorkFlowServiceImpl service;

    @PostMapping(value = "/saveUpload")
    public AppResponseDto saveUpload(@RequestBody List<WorkFlowDto> dto) {
        return service.processSaveUpload(dto);
    }

    @PostMapping(value = "/uploadStatus")
    public AppResponseDto updateStatus(@RequestBody List<UpdateStatusDto> dto) {
        return service.processupdateStatus((UpdateStatusDto) dto);
    }

}