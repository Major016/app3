package cn.caijiajia.themis.application.utils;

import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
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
     * @param head head
     * @param data data
     * @return the byte [ ]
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
     * 导出csv
     *
     * @param <T>      the type parameter
     * @param response the response
     * @param fileName the file name
     * @param head     the head
     * @param data     the data
     */
    public static <T> void exportCsv(HttpServletResponse response, String fileName, Class<T> head, List<T> data) {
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
            throw new CjjClientException(ResponseCode.CASE_EXPORT_ERROR.getCode(), ResponseCode.CASE_EXPORT_ERROR.getMsg());
        }
    }


    /**
     * Create csv.
     *
     * @param <T>          the type parameter
     * @param outputStream the output stream
     * @param head         the head
     * @param data         the data
     */
    public static <T> void createCsv(OutputStream outputStream,Class<T> head, List<T> data) {
        try {
            EasyExcel.write(outputStream)
                    .excelType(ExcelTypeEnum.CSV)
                    .autoCloseStream(true)
                    .inMemory(false)
                    .head(head)
                    .sheet(0)
                    .doWrite(data);
        } catch (Exception e) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "生成csv异常");
        }
    }


    /**
     * 创建CSV文件
     * 该方法用于将给定的数据列表转换并保存为CSV格式的文件
     *
     * @param pathName 文件路径及名称，用于指定CSV文件的存储位置和文件名
     * @param head 数据类，用于定义CSV文件的表头信息，应与数据列表中的对象属性对应
     * @param data 数据列表，包含要写入CSV文件的具体数据内容
     */
    public static  void createCsvFile(String pathName,Class<?> head, List<?> data) {
        try {
            EasyExcel.write(pathName)
                    .excelType(ExcelTypeEnum.CSV)
                    .autoCloseStream(true)
                    .inMemory(false)
                    .head(head)
                    .sheet(0)
                    .doWrite(data);
        } catch (Exception e) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "生成csv异常"+e.getMessage());
        }
    }

}
