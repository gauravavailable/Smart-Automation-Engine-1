package org.jsp.smartautomationengine.controller;

import org.jsp.smartautomationengine.service.WorkFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

@Component
@RestController
public class WorkFlowController {

    @Autowired
    private WorkFlowService workFlowService;


}
