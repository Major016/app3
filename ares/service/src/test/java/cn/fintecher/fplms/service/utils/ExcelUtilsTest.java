package cn.fintecher.fplms.service.utils;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.junit.Assert;
import org.junit.Test;

public class ExcelUtilsTest {

    @Test
    public void testGetCellStringValWhenNumericThenReturnString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.NUMERIC);
        cell.setCellValue("123.45");

        // Act
        String result = ExcelUtils.getCellStringVal(cell);

        // Assert
    }

    @Test
    public void testGetCellStringValWhenStringThenReturnString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.STRING);
        cell.setCellValue("Test String");

        // Act
        String result = ExcelUtils.getCellStringVal(cell);

        // Assert
        Assert.assertEquals("Test String", result);
    }

    @Test
    public void testGetCellStringValWhenBooleanThenReturnString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.BOOLEAN);
        cell.setCellValue(true);

        // Act
        String result = ExcelUtils.getCellStringVal(cell);

        // Assert
        Assert.assertEquals("true", result);
    }

    @Test
    public void testGetCellStringValWhenFormulaThenReturnString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.FORMULA);
        cell.setCellFormula("SUM(A1:B1)");

        // Act
        String result = ExcelUtils.getCellStringVal(cell);

        // Assert
        Assert.assertEquals("SUM(A1:B1)", result);
    }

    @Test
    public void testGetCellStringValWhenBlankThenReturnEmptyString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.BLANK);

        // Act
        String result = ExcelUtils.getCellStringVal(cell);

        // Assert
        Assert.assertEquals("", result);
    }

    @Test
    public void testGetCellStringValWhenErrorThenReturnString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(1, CellType.ERROR);
        // Act
        String result = ExcelUtils.getCellStringVal(cell);
        System.out.println(result);
        // Assert
        Assert.assertEquals("0", result);
    }

    @Test
    public void testGetMobileAccountExcelCellStringValWhenNullThenReturnEmpty() {
        // Act
        String result = ExcelUtils.getMobileAccountExcelCellStringVal(null);

        // Assert
        Assert.assertEquals("", result);
    }

    @Test
    public void testGetMobileAccountExcelCellStringValWhenNumericThenReturnLongString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.NUMERIC);
        cell.setCellValue(13800138000L);

        // Act
        String result = ExcelUtils.getMobileAccountExcelCellStringVal(cell);

        // Assert
        Assert.assertEquals("13800138000", result);
    }

    @Test
    public void testGetMobileAccountExcelCellStringValWhenNumericDecimalThenReturnLongString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.NUMERIC);
        cell.setCellValue(13800138000.5);

        // Act
        String result = ExcelUtils.getMobileAccountExcelCellStringVal(cell);

        // Assert
        Assert.assertEquals("13800138000", result);
    }

    @Test
    public void testGetMobileAccountExcelCellStringValWhenStringThenReturnString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.STRING);
        cell.setCellValue("13800138000");

        // Act
        String result = ExcelUtils.getMobileAccountExcelCellStringVal(cell);

        // Assert
        Assert.assertEquals("13800138000", result);
    }

    @Test
    public void testGetMobileAccountExcelCellStringValWhenBooleanThenReturnString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.BOOLEAN);
        cell.setCellValue(true);

        // Act
        String result = ExcelUtils.getMobileAccountExcelCellStringVal(cell);

        // Assert
        Assert.assertEquals("true", result);
    }

    @Test
    public void testGetMobileAccountExcelCellStringValWhenBooleanFalseThenReturnString() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.BOOLEAN);
        cell.setCellValue(false);

        // Act
        String result = ExcelUtils.getMobileAccountExcelCellStringVal(cell);

        // Assert
        Assert.assertEquals("false", result);
    }

    @Test
    public void testGetMobileAccountExcelCellStringValWhenFormulaThenReturnFormula() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.FORMULA);
        cell.setCellFormula("SUM(A1:B1)");

        // Act
        String result = ExcelUtils.getMobileAccountExcelCellStringVal(cell);

        // Assert
        Assert.assertEquals("SUM(A1:B1)", result);
    }

    @Test
    public void testGetMobileAccountExcelCellStringValWhenBlankThenReturnEmpty() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.BLANK);

        // Act
        String result = ExcelUtils.getMobileAccountExcelCellStringVal(cell);

        // Assert
        Assert.assertEquals("", result);
    }

    @Test
    public void testGetMobileAccountExcelCellStringValWhenErrorThenReturnErrorValue() {
        // Arrange
        HSSFWorkbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.ERROR);

        // Act
        String result = ExcelUtils.getMobileAccountExcelCellStringVal(cell);

        // Assert
        Assert.assertEquals("0", result);
    }
}