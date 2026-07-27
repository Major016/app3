package cn.fintecher.fplms.common.utils;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Auther: xiaqun
 * @Description: 导出excel工具类
 * @Date: 2:20 下午 2020/12/3
 */

public final class ExportUtil {
    private static final int ROW_MEMORY = 1000;

    /**
     * 导出excel
     *
     * @param filePath  文件路径
     * @param titleName 标题
     * @param startCol  内容开始列
     * @param startRow  内容开始行
     * @param dataList  数据集合
     */
    public static <T> void export(String filePath, String titleName, int startCol, int startRow, List<T> dataList, Class<T> clazz) {
        FileOutputStream fos = null;
        SXSSFWorkbook wb = null;
        try {
            fos = new FileOutputStream(filePath);
            wb = new SXSSFWorkbook(ROW_MEMORY);
            CellStyle headStyle = headCellType(wb);
            headStyle.setAlignment(HorizontalAlignment.CENTER);
            headStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            Font f = wb.createFont();
            f.setFontHeightInPoints((short) 12);
            f.setBold(true);
//            f.setColor(new HSSFColor.ge);
            headStyle.setFont(f);
//            headStyle.setFillForegroundColor(new HSSFColor..ROYAL_BLUE().getIndex());
            headStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            CellStyle dataStyle = dataCellType(wb);
            dataStyle.setAlignment(HorizontalAlignment.CENTER);
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            Sheet sheet = wb.createSheet(titleName);
            int endCol = startCol;
            Field[] fields = clazz.getDeclaredFields();
            List<Field> fieldList = new ArrayList<>();
            for (Field field : fields) {
                if (Objects.nonNull(field.getAnnotation(ReportAnno.class))) {
                    fieldList.add(field);
                    endCol++;
                }
            }
            //创建表名
            if (startRow != -1) {
                Row titleNameRow = sheet.createRow(startRow);
                Cell titleNameCell = titleNameRow.createCell(startCol);
                titleNameCell.setCellValue(titleName);
                titleNameCell.setCellStyle(headStyle);
                //合并表名
                CellRangeAddress titleRegion = new CellRangeAddress(startRow, startRow, startCol, endCol - 1);
                sheet.addMergedRegion(titleRegion);
            }
            //创建表头
            List<Integer> merge = new ArrayList<>();
            Row titleRow = sheet.createRow(startRow + 1);
            for (Field field : fieldList) {
                int sort = field.getAnnotation(ReportAnno.class).sort();
                String name = field.getAnnotation(ReportAnno.class).name();
                boolean isMerge = field.getAnnotation(ReportAnno.class).isMerge();
                if (isMerge) {
                    merge.add(sort - 1);
                }
                Cell titleCell = titleRow.createCell(startCol + sort - 1);
                titleCell.setCellType(CellType.STRING);
                titleCell.setCellStyle(headStyle);
                titleCell.setCellValue(name);
            }
            //写入数据
            int rowNumber = startRow + 2;
            for (T t : dataList) {
                Row dataRow = sheet.createRow(rowNumber);
                for (Field field : fieldList) {
                    field.setAccessible(true);
                    int sort = field.getAnnotation(ReportAnno.class).sort();
                    String value = "";
                    if (field.getType().equals(Date.class)) {
                        String patten = field.getAnnotation(ReportAnno.class).patten();
                        value = ZwDateUtil.fomratterDate((Date) field.get(t), patten);
                    } else if (field.getType().equals(Double.class) || field.getType().equals(double.class)) {
                        int scale = field.getAnnotation(ReportAnno.class).scale();
                        boolean isRate = field.getAnnotation(ReportAnno.class).isRate();
                        double d = (double) field.get(t);
                        BigDecimal bd = BigDecimal.valueOf(d).setScale(scale, BigDecimal.ROUND_HALF_UP);
                        if (isRate) {
                            value = bd.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP).toString() + "%";
                        } else {
                            value = bd.toString();
                        }

                    } else if (field.getType().equals(Float.class) || field.getType().equals(float.class)) {
                        boolean isRate = field.getAnnotation(ReportAnno.class).isRate();
                        float aFloat = (float) field.get(t);
                        if (isRate) {
                            if (aFloat == 0f) {
                                value = aFloat * 100 + "%";
                            } else {
                                BigDecimal bigDecimal = BigDecimal.valueOf((double) aFloat).setScale(4, BigDecimal.ROUND_HALF_UP);
                                value = bigDecimal.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP).toString() + "%";
                            }
                        } else {
                            value = Float.toString(aFloat);
                        }
                    } else if (field.getType().isEnum()) {
                        if (Objects.nonNull(field.get(t))) {
                            value = EnumUtil.getEnumValueByString(field.getType().getSimpleName(), field.get(t).toString());
                        }
                    } else {
                        if (Objects.nonNull(field.get(t))) {
                            value = field.get(t).toString();
                        }
                    }
                    Cell dataCell = dataRow.createCell(startCol + sort - 1);
                    dataCell.setCellType(CellType.STRING);
                    dataCell.setCellValue(value);
                    dataCell.setCellStyle(dataStyle);
                }
                rowNumber++;
            }
            //合并数据
            if (!merge.isEmpty()) {
                for (Integer integer : merge) {
                    String value = "";
                    int mergeStartRow = startRow + 2;
                    int endRow = sheet.getLastRowNum();
                    for (int i = startRow + 2; i <= endRow; i++) {
                        Row row = sheet.getRow(i);
                        String cellValue = row.getCell(integer).getStringCellValue();
                        if (i > startRow + 2 && i < endRow) {
                            if (!value.equals(cellValue)) {
                                if (mergeStartRow < (i - 1)) {
                                    CellRangeAddress dataRegion = new CellRangeAddress(mergeStartRow, i - 1, integer, integer);
                                    sheet.addMergedRegion(dataRegion);
                                }
                                mergeStartRow = i;
                            }
                        } else if (i == endRow) {
                            if (value.equals(cellValue)) {
                                CellRangeAddress dataRegion = new CellRangeAddress(mergeStartRow, i, integer, integer);
                                sheet.addMergedRegion(dataRegion);
                            }
                        }
                        value = cellValue;
                    }
                }
            }
            wb.write(fos);
            fos.flush();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (Objects.nonNull(fos)) {
                    fos.close();
                }
                if (Objects.nonNull(wb)) {
                    wb.close();
                }
                dataList.clear();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 设置标题
     */
    private static CellStyle headCellType(SXSSFWorkbook wb) {
        CellStyle cellHeadStyle = wb.createCellStyle();
        DataFormat format = wb.createDataFormat();
        cellHeadStyle.setDataFormat(format.getFormat("@"));
        //边框
        cellHeadStyle.setBorderBottom(BorderStyle.THIN);
        cellHeadStyle.setBorderLeft(BorderStyle.THIN);
        cellHeadStyle.setBorderRight(BorderStyle.THIN);
        cellHeadStyle.setBorderTop(BorderStyle.THIN);
        cellHeadStyle.setAlignment(HorizontalAlignment.CENTER);
        //自动换行
        cellHeadStyle.setWrapText(false);
        //字体设置
        Font f = wb.createFont();
        f.setFontHeightInPoints((short) 12);
        f.setBold(true);
        cellHeadStyle.setFont(f);
        return cellHeadStyle;
    }

    /**
     * 设置数据行
     */
    private static CellStyle dataCellType(SXSSFWorkbook wb) {
        CellStyle dataCellType = wb.createCellStyle();
        DataFormat format = wb.createDataFormat();
        dataCellType.setDataFormat(format.getFormat("@"));
        //边框
        dataCellType.setBorderBottom(BorderStyle.THIN);
        dataCellType.setBorderLeft(BorderStyle.THIN);
        dataCellType.setBorderRight(BorderStyle.THIN);
        dataCellType.setBorderTop(BorderStyle.THIN);
        dataCellType.setAlignment(HorizontalAlignment.CENTER);
        //自动换行
        dataCellType.setWrapText(true);
        //字体设置
        Font f = wb.createFont();
        f.setFontHeightInPoints((short) 9);
        f.setBold(false);
        dataCellType.setFont(f);
        return dataCellType;
    }
}
