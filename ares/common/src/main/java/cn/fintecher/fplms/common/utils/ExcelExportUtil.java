package cn.fintecher.fplms.common.utils;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;


/**
 *  @author
 * Created by sunyanping on 2017/9/19.
 */
public class ExcelExportUtil<T> {

    private static final Logger logger = LoggerFactory.getLogger(ExcelExportUtil.class);

    @Autowired
    RestTemplate restTemplate;

    /**
     * 根据要导出的数据总量和每个sheet页最大行数计算总共需要的sheet页数量
     *
     * @param dataList 总数据
     * @param rowData  每个sheet页最大行数
     * @return
     */
    private static int getSheetNum(List<?> dataList, int rowData) {
        int a = dataList.size() / rowData;
        int b = dataList.size() % rowData;
        if (b == 0) {
            return a == 0 ? 1 : a;
        } else {
            return a == 0 ? 1 : a + 1;
        }
    }

    /**
     * 截取每个sheet要写入的数据
     *
     * @param dataList 总数据
     * @param rowData  每个sheet页的最大行数
     * @param i        第i个sheet页
     * @return
     */
    private static List<?> getSubList(List<?> dataList, int rowData, int i) {
        int a = dataList.size() % rowData;
        List<?> dataListSub = new ArrayList<>();
        if (a == 0) {
            dataListSub = dataList.subList(i * rowData, (i * rowData) + rowData);
            return dataListSub;
        } else {
            if (a == (dataList.size() - (i * rowData))) {
                dataListSub = dataList.subList(i * rowData, dataList.size());
                return dataListSub;
            } else {
                dataListSub = dataList.subList(i * rowData, (i * rowData) + rowData);
                return dataListSub;
            }
        }
    }

    /**
     * @return java.io.File
     * @Author fan.cheng
     * 功能描述: 导出多个sheet页的Excel
     * 方法名:<generateMoreExcel>
     * @Date 2019/12/9 17:22
     * @Param [genericMap, excelName]  Map<String, Generic> key是sheet页名字，value是sheet页的值
     **/
    public static File generateMoreExcel(Map<String, Generic> genericMap, final String excelName) {
        HSSFWorkbook workbook = new HSSFWorkbook();
        File file = null;
        ByteArrayOutputStream out = null;

        FileOutputStream fileOutputStream = null;
        int sheetNum = 0;
//        for (String sheetTitle : genericMap.keySet()) {
//            Generic generic = genericMap.get(sheetTitle);
//            try {
//                Map<String, String> headMap = ExcelExportUtil.getExcelHeaderMap(generic.getT().getClass(), null);
//                List<Map<String, Object>> dataList = new ExcelExportUtil<>().analysisExcelData(generic.gettList(), headMap);
//                HSSFSheet sheet = workbook.createSheet(excelName);
//                workbook.setSheetName(sheetNum, sheetTitle);
//                sheetNum++;
//                createExcel(workbook, sheet, headMap, dataList, 0, 0, sheetTitle);
//                out = new ByteArrayOutputStream();
//            } catch (Exception e) {
//                logger.info(e.toString());
//            }
//        }

        try {
            for (Map.Entry<String, Generic> sheetTitle : genericMap.entrySet()) {
                Map<String, String> headMap = ExcelExportUtil.getExcelHeaderMap(sheetTitle.getValue().getT().getClass(), null);
                List<Map<String, Object>> dataList = new ExcelExportUtil<>().analysisExcelData(sheetTitle.getValue().gettList(), headMap);
                HSSFSheet sheet = workbook.createSheet(excelName);
                workbook.setSheetName(sheetNum, sheetTitle.getKey());
                sheetNum++;
                createExcel(workbook, sheet, headMap, dataList, 0, 0, sheetTitle.getKey());
                out = new ByteArrayOutputStream();
            }

            workbook.write(out);
            String filePath = FileUtils.getTempDirectoryPath().concat(File.separator).concat(excelName.concat(".xls"));
            file = new File(filePath);
            fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(out.toByteArray());
        } catch (Exception e) {
            logger.info(e.toString());
        } finally {
            // 关闭流
            closeStream(workbook, out, fileOutputStream);
        }
        return file;
    }

    /**
     * @return void
     * @Author fan.cheng
     * 功能描述: 关闭流
     * 方法名:<closeStream>
     * @Date 2019/12/9 17:09
     * @Param [workbook, out, fileOutputStream]
     **/
    private static void closeStream(HSSFWorkbook workbook, ByteArrayOutputStream out, FileOutputStream fileOutputStream) {
        if (workbook != null) {
            try {
                workbook.close();
            } catch (IOException e) {
                logger.error(e.getMessage());
            }
        }
        if (out != null) {
            try {
                out.close();
            } catch (IOException e) {
                logger.error(e.getMessage());
            }
        }
        if (fileOutputStream != null) {
            try {
                fileOutputStream.close();
            } catch (IOException e) {
                logger.error(e.getMessage());
            }
        }
    }

    /**
     * 生成Excel数据 根据 从数据库查询的数据
     *
     * @param generic   数据
     * @param excelName 要生成的Excel名字
     * @return
     */
    public static File generateExcel(Generic generic, final String excelName) {
        HSSFWorkbook workbook = null;
        File file = null;
        ByteArrayOutputStream out = null;
        FileOutputStream fileOutputStream = null;
        try {
            Map<String, String> headMap = ExcelExportUtil.getExcelHeaderMap(generic.getT().getClass(), null);
            List<Map<String, Object>> dataList = new ExcelExportUtil<>().analysisExcelData(generic.gettList(), headMap);
            workbook = new HSSFWorkbook();
            HSSFSheet sheet = workbook.createSheet(excelName);
            createExcel(workbook, sheet, headMap, dataList, 0, 0, "");
            out = new ByteArrayOutputStream();
            workbook.write(out);
            String filePath = FileUtils.getTempDirectoryPath().concat(File.separator).concat(excelName.concat(".xls"));
            file = new File(filePath);
            fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(out.toByteArray());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return null;
        } finally {
            // 关闭流
            closeStream(workbook, out, fileOutputStream);
        }
        return file;
    }

    /**
     * 根据指定一个类获取类的字段和名称
     *
     * @param tClass
     * @return
     */
    public static HashMap<String, String> getExcelHeaderMap(Class<?> tClass, String reportName) {
        HashMap<String, String> headMap = new LinkedHashMap<>();
        Field[] declaredFields = tClass.getDeclaredFields();
        for (Field field : declaredFields) {
            if (field.isAnnotationPresent(ExcelAnno.class)) {
                if (StringUtils.isBlank(field.getAnnotation(ExcelAnno.class).reportType())) {
                    headMap.put(field.getName(), field.getAnnotation(ExcelAnno.class).cellName().trim());
                } else {
                    if (StringUtils.isNotBlank(reportName) && field.getAnnotation(ExcelAnno.class).reportType().equals(reportName)) {
                        headMap.put(field.getName(), field.getAnnotation(ExcelAnno.class).cellName().trim());
                    }
                }
            }
        }
        return headMap;
    }

    /**
     * 根据属性名获取属性值
     *
     * @param fieldName
     * @param object    为对象的名称
     * @return
     */
    public static Object getFieldValueByFieldName(String fieldName, Object object) {
        try {
            Field field = object.getClass().getDeclaredField(fieldName);
            //设置对象的访问权限，保证对private的属性的访问
            field.setAccessible(true);
            field.getDeclaredAnnotation(ExcelAnno.class).fieldType();
            switch (field.getType().toString()) {
                case "class java.util.Date":
                    if (Objects.equals(field.getDeclaredAnnotation(ExcelAnno.class).fieldDataType(), ExcelAnno.FieldDataType.DATE)) {
                        return ZwDateUtil.fomratterDate((Date) field.get(object), "yyyy-MM-dd");
                    } else {
                        return ZwDateUtil.fomratterDate((Date) field.get(object), Constants.DATE_TIME_PATTERN);
                    }
                case "class java.lang.Integer":
                    return Integer.parseInt(field.get(object).toString());
                case "class java.math.BigDecimal":
                    if (Objects.equals(field.getDeclaredAnnotation(ExcelAnno.class).fieldDataType(), ExcelAnno.FieldDataType.PERCENT)) {
                        BigDecimal tempValue = new BigDecimal(field.get(object).toString()).setScale(4, BigDecimal.ROUND_HALF_UP);
                        return tempValue.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP).toString().concat("%");
                    } else if (Objects.nonNull(field.get(object))) {
                        return new BigDecimal(field.get(object).toString()).setScale(2, BigDecimal.ROUND_HALF_UP);
                    }
                case "class java.lang.String":
                    return Objects.isNull(field.get(object)) ? "" : field.get(object).toString();
                default:
                    break;
            }
            Class<?> fieldType = field.getType();
            if (fieldType.isEnum()) {
                if (Objects.isNull(field.get(object))) {
                    return null;
                }
                return EnumUtil.getEnumValueByString(fieldType.getSimpleName(), field.get(object).toString());
            }
            return null;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return null;
        }
    }

    /**
     * 将字母转化为数字
     *
     * @param column
     * @return
     */
    public static int excelColStrToNum(String column) {
        int num = 0;
        int result = 0;
        int length = column.length();
        for (int i = 0; i < length; i++) {
            char ch = column.charAt(length - i - 1);
            num = ch - 'A' + 1;
            num *= Math.pow(26, i);
            result += num;
        }
        return result;
    }

    /**
     * 导出Excel工具
     *
     * @param workbook workbook
     * @param sheet    sheet
     * @param headMap  表头（map的key为对应的字段，value为对应的名字）
     * @param dataList 数据集合（每条数据以map形式存放，key为字段名，value为对应的数据）
     * @param startRow sheet页的开始
     * @param startCol
     * @throws Exception
     */
    public static void createExcel(Workbook workbook, Sheet sheet, Map<String, String> headMap, List<Map<String, Object>> dataList, int startRow, int startCol, String sheetTitle) throws Exception {
        CellStyle headStyle = workbook.createCellStyle();
        CellStyle bodyStyle = workbook.createCellStyle();
        // 居中
        headStyle.setAlignment(HorizontalAlignment.CENTER);
        //居中
        bodyStyle.setAlignment(HorizontalAlignment.CENTER);
        //设置头文件字体
        Font fontTitle = workbook.createFont();
        fontTitle.setFontName("黑体");
        //设置字体大小
        fontTitle.setFontHeightInPoints((short) 12);
        headStyle.setFont(fontTitle);

        Font fontBody = workbook.createFont();
        fontBody.setFontName("宋体");
        fontBody.setFontHeightInPoints((short) 11);
        bodyStyle.setFont(fontBody);

        // 写入表头
        int headStartCol = startCol;
        if (!headMap.isEmpty()) {
            // 创建行
            Row row = sheet.createRow(startRow);
            Cell cell = row.createCell(headStartCol++);
            cell.setCellValue("序号");
            sheet.autoSizeColumn(headStartCol, true);
            sheet.setColumnWidth(headStartCol, sheet.getColumnWidth(headStartCol) * 17 / 10);
            cell.setCellStyle(headStyle);
            Iterator<Map.Entry<String, String>> iterator = headMap.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, String> next = iterator.next();
                Cell headCell = row.createCell(headStartCol++);
                headCell.setCellValue(next.getValue());
                sheet.autoSizeColumn(headStartCol, true);
                // 根据列值设置自适应宽度，对英文数字不太理想
                //sheet.setColumnWidth(headStartCol, next.getValue().getBytes().length*2*256);
                sheet.setColumnWidth(headStartCol, sheet.getColumnWidth(headStartCol) * 2);
                headCell.setCellStyle(headStyle);
            }
        }

        // 写入数据
        if (!dataList.isEmpty()) {
            Iterator<Map.Entry<String, String>> entries = headMap.entrySet().iterator();
            // 获取到headMap中所有的key
            List<String> headKey = new ArrayList<>();
            while (entries.hasNext()) {
                Map.Entry<String, String> entry = entries.next();
                headKey.add(entry.getKey());
            }
            //序号从1开始
            int k = 1;
            for (Map<String, Object> dataMap : dataList) {
                Row dataRow = sheet.createRow(++startRow);
                int dataStartCol = startCol;
                Cell indexCell = dataRow.createCell(dataStartCol++);
                indexCell.setCellValue(k++);
                indexCell.setCellStyle(bodyStyle);
                Iterator<Map.Entry<String, Object>> iterator = dataMap.entrySet().iterator();
                // 数据所有的key
                List<String> dataKey = new ArrayList<>();
                while (iterator.hasNext()) {
                    Map.Entry<String, Object> next = iterator.next();
                    dataKey.add(next.getKey());
                }
                // 遍历head
                for (String hk : headKey) {
                    Cell cell = dataRow.createCell(dataStartCol++);
                    // 遍历dataMap的key
                    for (String dk : dataKey) {
                        if (Objects.equals(dk, hk)) {
                            if (Objects.equals(dataMap.get(dk), "") || Objects.isNull(dataMap.get(dk))) {
                                cell.setCellValue("");
                                cell.setCellStyle(bodyStyle);
                            } else {
                                Object value = dataMap.get(dk);
                                if (value instanceof Date) {
                                    cell.setCellValue(ZwDateUtil.fomratterDate((Date) value, "yyyy-MM-dd"));
                                } else {
                                    cell.setCellValue(String.valueOf(value));
                                }
                                cell.setCellStyle(bodyStyle);
                            }
                            break;
                        }
                    }
                }
            }
            logger.info( "{}导出{}条数据", sheetTitle, dataList.size());
        }
    }

    /**
     * 解析数据 把数据库返回的数据放到 dataList 中
     *
     * @param ts
     * @param headMap
     * @return
     */
    public List<Map<String, Object>> analysisExcelData(List<T> ts, Map<String, String> headMap) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        Map<String, Object> map;
        for (T t : ts) {
            map = new LinkedHashMap<>();
            for (Map.Entry<String, String> stringEntry : headMap.entrySet()) {
                map.put(stringEntry.getKey(), ExcelExportUtil.getFieldValueByFieldName(stringEntry.getKey(), t));
            }
            dataList.add(map);
        }
        return dataList;
    }

    /**
     * 生成Excel数据 根据 从数据库查询的数据(报表使用)
     *
     * @param generic   数据
     * @param excelName 要生成的Excel名字
     * @return
     */
    public static File generateExcelReport(Generic generic, final String excelName, String reportName) {
        HSSFWorkbook workbook = null;
        File file = null;
        ByteArrayOutputStream out = null;
        FileOutputStream fileOutputStream = null;
        try {
            Map<String, String> headMap = ExcelExportUtil.getExcelHeaderMap(generic.getT().getClass(), reportName);
            List<Map<String, Object>> dataList = new ExcelExportUtil<>().analysisExcelData(generic.gettList(), headMap);
            workbook = new HSSFWorkbook();
            HSSFSheet sheet = workbook.createSheet(excelName);
            createExcel(workbook, sheet, headMap, dataList, 0, 0, "");
            out = new ByteArrayOutputStream();
            workbook.write(out);
            String filePath = FileUtils.getTempDirectoryPath().concat(File.separator).concat(excelName.concat(".xls"));
            file = new File(filePath);
            fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(out.toByteArray());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return null;
        } finally {
            // 关闭流
            closeStream(workbook, out, fileOutputStream);
        }
        return file;
    }
}
