package cn.caijiajia.collectionmeasure.application.utils;

import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import org.apache.commons.lang.RandomStringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * BatchNoUtil
 *
 * @author shijianpeng
 */
public class BatchNoUtil {

    /**
     * 获取当日批次号
     *
     * @return String 批次号
     */
    public static String getTodayBatchNo() {
        return NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(LocalDate.now()) + Constants.OO_1;
    }

    /**
     * 获取当日批次号
     *
     * @return String 批次号
     */
    public static String getTodayMinBatchNo() {
        return  NewDateUtil.UUUUMMDDHHMMSS_FORMATTER_STRICT.format(LocalDateTime.now());
    }

    /**
     * 根据批次号获取DP分区
     *
     * @param batchNo 批次号
     * @return String ds
     */
    public static String getDsByBatchNo(String batchNo) {
        return NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(
                LocalDate.parse(batchNo.substring(0, batchNo.length() - 3), NewDateUtil.UUUUMMDD_FORMATTER_STRICT)
                        .minusDays(1)
        );
    }

    /**
     * 根据批次号获取DP分区
     *
     * @param batchNo 批次号
     * @return String ds
     */
    public static String getDsByBatchNoNew(String batchNo) {
        return NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(
                LocalDate.parse(batchNo.substring(0, batchNo.length() - 3), NewDateUtil.UUUUMMDD_FORMATTER_STRICT)
                        .minusDays(1)
        );
    }

    /**
     * 根据批次号获取DP分区
     *
     * @param batchNo 批次号
     * @return String ds
     */
    public static Date getDsDateByBatchNo(String batchNo) {
        return NewDateUtil.localDate2Date(
                LocalDate.parse(batchNo.substring(0, batchNo.length() - 3), NewDateUtil.UUUUMMDD_FORMATTER_STRICT)
                        .minusDays(1)
        );
    }

    /**
     * 账单编号生成
     * @return String ds
     */
    public static String getCheckCode(){
        String today = DateUtils.convert2Str(new Date(), DateUtils.YMDHMS);
        String randomAlphabetic = RandomStringUtils.randomNumeric(6);
        return today+randomAlphabetic;
    }
}
