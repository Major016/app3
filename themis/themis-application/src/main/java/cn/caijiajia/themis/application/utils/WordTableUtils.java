package cn.caijiajia.themis.application.utils;


import com.alibaba.fastjson.util.IOUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.xwpf.usermodel.*;

import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;

import java.io.*;
import java.math.BigInteger;
import java.util.*;

/**
 * The type Word table utils.
 */
public class WordTableUtils {

    /**
     * Create word.
     *
     * @param source     the source
     * @param traget     the traget
     * @param replaceMap the replace map
     * @param tableList  the table list
     * @throws Exception the exception
     */
    public static void createWord(String source,String traget,Map<String, String> replaceMap,List<String[]> tableList)throws Exception{

        // 加载Word模板
        FileInputStream fis = new FileInputStream(source);
        try{
            XWPFDocument doc = new XWPFDocument(fis);


            for (XWPFParagraph p : doc.getParagraphs()) {
                List<XWPFRun> runs = p.getRuns();
                if (runs != null) {
                    for (XWPFRun r : runs) {
                        String text = r.getText(0);
                        if (text != null ) {
                            for (Map.Entry<String, String> entry : replaceMap.entrySet()) {
                                String placeholder = entry.getKey();
                                if (text.contains(placeholder)) {
                                    // 替换占位符
                                    text = text.replaceAll("\\$\\{"+placeholder+"\\}", entry.getValue());
                                    r.setText(text, 0);
                                }
                            }
                        }
                    }
                }
            }


            List<XWPFTable> tables = doc.getTables();

            if (!tables.isEmpty()&& CollectionUtils.isNotEmpty(tableList)) {
                XWPFTable table = tables.get(0); // 获取第一个表格
                for (int rowNum = 0; rowNum < tableList.size(); rowNum++) {
                    XWPFTableRow row = table.getRow(rowNum+1); // 获取表格中的行（如果行不存在，需要创建）

                    if (row == null) {
                        row = table.createRow(); // 创建新行
                    }
                    String[] temp = tableList.get(rowNum);
                    // 假设每行有3个单元格
                    for (int cellNum = 0; cellNum < temp.length; cellNum++) {
                        XWPFTableCell cell = row.getCell(cellNum); // 获取单元格（如果单元格不存在，需要创建）
                        if (cell == null) {
                            cell = row.createCell(); // 创建新单元格
                        }
                        List<XWPFParagraph> paragraphs = cell.getParagraphs();
                        XWPFParagraph paragraph;
                        if(CollectionUtils.isNotEmpty(paragraphs)){
                            paragraph = paragraphs.get(0);
                        }else{
                            paragraph = cell.addParagraph();
                        }
                        XWPFRun run = paragraph.createRun();
                        run.setText(temp[cellNum]);
                        run.setFontSize(6);
                        // 设置单元格内容
                        paragraph.setAlignment(ParagraphAlignment.CENTER);
                        paragraph.setSpacingBefore(20);
                        paragraph.setSpacingAfter(20);
                        paragraph.setSpacingBetween(0.5);

                        paragraph.setSpacingLineRule(LineSpacingRule.EXACT);
                    }

                }


                CTTbl ctTbl = table.getCTTbl();
                CTTblPr tblPr = ctTbl.addNewTblPr();

                CTTblBorders borders = tblPr.addNewTblBorders();
                borders.addNewBottom().setVal(STBorder.THICK); // 下边框
                borders.addNewTop().setVal(STBorder.THICK); // 上边框
                borders.addNewLeft().setVal(STBorder.THICK); // 左边框
                borders.addNewRight().setVal(STBorder.THICK); // 右边框
                borders.addNewInsideH().setVal(STBorder.THICK); // 水平内部边框
                borders.addNewInsideV().setVal(STBorder.THICK); // 垂直内部边框

                borders.getBottom().setColor("000000");
                borders.getBottom().setSz(BigInteger.valueOf(4L));
                borders.getTop().setColor("000000");
                borders.getTop().setSz(BigInteger.valueOf(4L));
                borders.getLeft().setColor("000000");
                borders.getLeft().setSz(BigInteger.valueOf(4L));

                borders.getRight().setColor("000000");
                borders.getRight().setSz(BigInteger.valueOf(4L));

                borders.getInsideH().setColor("000000");
                borders.getInsideH().setSz(BigInteger.valueOf(4L));

                borders.getInsideV().setColor("000000");
                borders.getInsideV().setSz(BigInteger.valueOf(4L));




            }
            FileOutputStream out = new FileOutputStream(traget);
            doc.write(out);

        }finally {
            IOUtils.close(fis);
        }
    }

//    public static void main(String[] args) throws Exception{
//        Map<String, String> replaceMap = new HashMap<>();
//        replaceMap.put("1","2");
//        String source = "/Users/liuyafei/Documents/DEBT_FOR_DEBT_CONTRACT.docx";
//        String traget = "/Users/liuyafei/Documents/DEBT_FOR_DEBT_CONTRACT_13.docx";
//        List<String[]> list = new ArrayList<>();
//        for(int i=0;i<10;i++){
//            list.add(new String[]{"12","22","32","42","52","的鹅的鹅鹅鹅饿的鹅鹅鹅饿的鹅鹅鹅饿的鹅鹅鹅饿的鹅鹅鹅饿的鹅鹅鹅饿的鹅鹅鹅饿鹅鹅饿"});
//        }
//
//        WordTableUtils.createWord(source,traget,replaceMap,list);
//    }

}
