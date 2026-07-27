package cn.caijiajia.aresjob.util;

import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;

import java.io.OutputStream;
import java.util.List;

/**
 * EasyExcelUtils
 *
 * @author shijianpeng
 */
public class EasyExcelUtil {

    /**
     * Create csv.
     *
     * @param <T>          the type parameter
     * @param outputStream the output stream
     * @param head         the head
     * @param data         the data
     */
    public static <T> void createCsv(OutputStream outputStream, Class<T> head, List<T> data) {
        try {
            EasyExcel.write(outputStream)
                    .excelType(ExcelTypeEnum.CSV)
                    .autoCloseStream(true)
                    .inMemory(false)
                    .head(head)
                    .sheet(0)
                    .doWrite(data);
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "生成csv异常");
        }
    }

    /**
     * 创建CSV文件
     * 该方法用于将给定的数据列表转换并保存为CSV格式的文件
     *
     * @param pathName 文件路径及名称，用于指定CSV文件的存储位置和文件名
     * @param head     数据类，用于定义CSV文件的表头信息，应与数据列表中的对象属性对应
     * @param data     数据列表，包含要写入CSV文件的具体数据内容
     */
    public static void createCsvFile(String pathName, Class<?> head, List<?> data) {
        try {
            EasyExcel.write(pathName)
                    .excelType(ExcelTypeEnum.CSV)
                    .autoCloseStream(true)
                    .inMemory(false)
                    .head(head)
                    .sheet(0)
                    .doWrite(data);
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "生成csv异常" + e.getMessage());
        }
    }

}
