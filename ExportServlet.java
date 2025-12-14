package com.canteen.servlet;

import org.apache.poi.hssf.usermodel.*;
import com.canteen.dao.StatsDAO;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 导出营收报表 Servlet
 * 优化点：资源自动关闭、文件名默认值处理、异常捕获
 */
@WebServlet("/admin/ExportServlet")
public class ExportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 1. 获取参数并处理默认值
        String date = req.getParameter("date");
        if (date == null || date.trim().isEmpty()) {
            // 如果前端未传日期，默认使用当天日期作为文件名的一部分
            date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        }

        // 2. 准备数据
        // 注意：这里假设 DAO 逻辑是固定的 "最近7天"，不依赖 date 参数进行查询
        // 如果未来需要根据 date 查询特定日期范围，需修改 DAO 方法接受参数
        List<Map<String, Object>> list = StatsDAO.getDailyRevenueLast7Days();

        // 3. 创建 Excel 工作簿 (使用 try-with-resources 自动关闭资源)
        try (HSSFWorkbook wb = new HSSFWorkbook()) {
            // 3.1 创建 Sheet 和 标题行
            HSSFSheet sheet = wb.createSheet("营收报表");

            // 设置列宽 (可选优化，让表格更好看)
            sheet.setColumnWidth(0, 5000); // 日期列
            sheet.setColumnWidth(1, 4000); // 金额列

            // 创建表头
            HSSFRow headRow = sheet.createRow(0);

            // 创建单元格样式 (居中加粗)
            HSSFCellStyle headerStyle = wb.createCellStyle();
            HSSFFont font = wb.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            HSSFCell cell0 = headRow.createCell(0);
            cell0.setCellValue("日期");
            cell0.setCellStyle(headerStyle);

            HSSFCell cell1 = headRow.createCell(1);
            cell1.setCellValue("营收（元）");
            cell1.setCellStyle(headerStyle);

            // 3.2 填充数据
            int rowIndex = 1;
            if (list != null) {
                for (Map<String, Object> m : list) {
                    HSSFRow row = sheet.createRow(rowIndex++);

                    // 容错处理：防止 map 中取出的值为 null
                    String dateVal = m.get("dd") != null ? m.get("dd").toString() : "";
                    double moneyVal = 0.0;
                    if (m.get("money") != null) {
                        try {
                            moneyVal = Double.parseDouble(m.get("money").toString());
                        } catch (NumberFormatException e) {
                            // 忽略转换错误，保持 0.0
                        }
                    }

                    row.createCell(0).setCellValue(dateVal);
                    row.createCell(1).setCellValue(moneyVal);
                }
            }

            // 4. 设置响应头，触发浏览器下载
            // 文件名编码，防止中文乱码 (虽然这里日期通常是数字，但为了规范)
            String fileName = "report_" + date + ".xls";
            String encodedFileName = URLEncoder.encode(fileName, "UTF-8");

            resp.setContentType("application/vnd.ms-excel;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment; filename=" + encodedFileName);

            // 5. 写入输出流
            try (ServletOutputStream out = resp.getOutputStream()) {
                wb.write(out);
                out.flush();
            }

        } catch (Exception e) {
            e.printStackTrace();
            // 如果尚未提交响应，可以返回错误页面或 JSON
            if (!resp.isCommitted()) {
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "导出失败: " + e.getMessage());
            }
        }
    }
}