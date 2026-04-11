package com.zljin.flashbuy.service;

import com.alibaba.excel.EasyExcel;
import com.zljin.flashbuy.domain.Item;
import com.zljin.flashbuy.mapper.ItemMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class ExportService {

    @Resource
    private ItemMapper itemMapper;


    public void exportItemData2Excel(HttpServletResponse response){
        // 1. 查询所有数据
        List<Item> items = itemMapper.selectList(null);

        // 2. 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-disposition", "attachment;filename=phone.xlsx");

        try {
            EasyExcel.write(response.getOutputStream(), Item.class)
                    .sheet("手机清单表")
                    .doWrite(items);
        } catch (IOException e) {
            throw new RuntimeException("Excel 导出失败", e);
        }
    }


}
