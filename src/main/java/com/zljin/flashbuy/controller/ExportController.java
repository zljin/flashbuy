package com.zljin.flashbuy.controller;

import com.zljin.flashbuy.service.ExportService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/export")
public class ExportController {

    @Resource
    private ExportService exportService;

    @PostMapping("/items/excel")
    public void exportItemData2Excel(HttpServletResponse response) {
        exportService.exportItemData2Excel(response);
    }


}
