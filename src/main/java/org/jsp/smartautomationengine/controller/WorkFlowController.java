package org.jsp.smartautomationengine.controller;

import org.jsp.smartautomationengine.dto.AppResponseDto;
import org.jsp.smartautomationengine.dto.WorkFlowDto;
import org.jsp.smartautomationengine.service.WorkFlowServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
public class WorkFlowController {



        @Autowired
        WorkFlowServiceImpl service;

        @PostMapping(value = "/saveUpload")
        public AppResponseDto saveUpload(@RequestBody List<WorkFlowDto> dto) {
            return service.processSaveUpload(dto);
        }



}
