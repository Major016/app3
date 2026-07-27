package cn.fintecher.fplms.service.utils;

import java.util.Date;

public class BatchUtil {

    //批次号
    public static String getBatchNo(){
        Date date = new Date();
        String str = DateUtils.convert2Str(date, DateUtils.YMD);
        return str + "001";
    }

}
