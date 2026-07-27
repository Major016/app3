package cn.caijiajia.collectionmeasure.application.utils;

import cn.caijiajia.collectionmeasure.application.utils.easyExcel.CellStyleModel;
import cn.caijiajia.collectionmeasure.application.utils.easyExcel.CustomCellStyleHandler;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.util.List;

/**
 * EasyExcelUtils
 *
 * @author shijianpeng
 */
public class EasyExcelUtil {

    /**
     * 下载Csv
     *
     * @param response response
     * @param fileName fileName
     * @param head     head
     * @param data     data
     */
    public static void downloadCsv(HttpServletResponse response, String fileName, List<List<String>> head, List<List<String>> data) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + URLEncoder.encode(fileName, "UTF-8"));
            EasyExcel.write(response.getOutputStream())
                    .excelType(ExcelTypeEnum.CSV)
                    .autoCloseStream(true)
                    .inMemory(false)
                    .head(head)
                    .sheet(0)
                    .doWrite(data);
        } catch (Exception e) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "系统异常，文件下载异常！");
        }
    }


    /**
     * 构建Csv文件内容
     *
     * @param head     head
     * @param data     data
     */
    public static byte[] buildCsvContent(List<List<String>> head, List<List<String>> data) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            EasyExcel.write(outputStream)
                    .excelType(ExcelTypeEnum.CSV)
                    .autoCloseStream(true)
                    .inMemory(false)
                    .head(head)
                    .sheet(0)
                    .doWrite(data);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "系统异常，文件下载异常！");
        }
    }

    /**
     * 下载Csv(设置单元格样式)
     *
     * @param response response
     * @param fileName fileName
     * @param head     head
     * @param data     data
     */
    public static void downloadXlsxByStyle(HttpServletResponse response, String fileName, List<List<String>> head, List<List<String>> data, List<CellStyleModel> cellStyleList) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + URLEncoder.encode(fileName, "UTF-8"));
            EasyExcel.write(response.getOutputStream())
                    .excelType(ExcelTypeEnum.XLSX)
                    .autoCloseStream(true)
                    .inMemory(false)
                    .head(head)
                    .sheet(0, Constants.SHEET_NAME)
                    .registerWriteHandler(new CustomCellStyleHandler(cellStyleList))
                    .doWrite(data);
        } catch (Exception e) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "系统异常，文件下载异常！");
        }
    }


    /**
     * 构建Csv文件内容(置单元格样式)
     *
     * @param head     head
     * @param data     data
     */
    public static byte[] buildXlsxContentByStyle(List<List<String>> head, List<List<String>> data, List<CellStyleModel> cellStyleList) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            EasyExcel.write(outputStream)
                    .excelType(ExcelTypeEnum.XLSX)
                    .autoCloseStream(true)
                    .inMemory(false)
                    .head(head)
                    .sheet(0, Constants.SHEET_NAME)
                    .registerWriteHandler(new CustomCellStyleHandler(cellStyleList))
                    .doWrite(data);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "系统异常，文件下载异常！");
        }
    }
}
