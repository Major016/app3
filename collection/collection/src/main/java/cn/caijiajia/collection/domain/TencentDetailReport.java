package cn.caijiajia.collection.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TencentDetailReport  {

    @ExcelProperty(index = 0)
    private String recordType;

    @ExcelProperty(index = 1)
    private String serviceType;

    @ExcelProperty(index = 2)
    private String acctUid;

    @ExcelProperty(index = 3)
    private String cardBankId;

    @ExcelProperty(index = 4)
    private String contactMethod;

    @ExcelProperty(index = 5)
    private String phoneType;

    @ExcelProperty(index = 6)
    private String contactTime;

    @ExcelProperty(index = 7)
    private String callerPhoneNo;

    @ExcelProperty(index = 8)
    private String startTime;

    @ExcelProperty(index = 9)
    private String duration;

    @ExcelProperty(index = 10)
    private String endTime;

    @ExcelProperty(index = 11)
    private String direction;

    @ExcelProperty(index = 12)
    private String attemptCount;

    @ExcelProperty(index = 13)
    private String interactCode;

    @ExcelProperty(index = 14)
    private String interactCodeDescription;

    @ExcelProperty(index = 15)
    private String resultCode;

    @ExcelProperty(index = 16)
    private String smsType;

    @ExcelProperty(index = 17)
    private String ptpAmt;

    @ExcelProperty(index = 18)
    private String ptpDate;

    @ExcelProperty(index = 19)
    private String riskLevel;

    @ExcelProperty(index = 20)
    private String riskDesc;

    @ExcelProperty(index = 21)
    private String riskCode;

    @ExcelProperty(index = 22)
    private String riskAdv;

    @ExcelProperty(index = 23)
    private String riskCodeList;

    @ExcelProperty(index = 24)
    private String repairKey;


}
