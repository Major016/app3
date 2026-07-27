package cn.caijiajia.themis.application.utils;

import cn.caijiajia.themis.domain.constant.Constants;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

/**
 * UniqueNoUtil
 *
 * @author shijianpeng
 */
public class UniqueNoUtil {
    /**
     * 获取当日批次号
     *
     * @return String 批次号
     */
    public static String getTodayBatchNo() {
        return NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(LocalDate.now()) + Constants.OO_1;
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
    public static Date getDsDateByBatchNo(String batchNo) {
        return NewDateUtil.localDate2Date(
                LocalDate.parse(batchNo.substring(0, batchNo.length() - 3), NewDateUtil.UUUUMMDD_FORMATTER_STRICT)
                        .minusDays(1)
        );
    }

    /**
     * 获取案件批次号
     *
     * @param companyShortName    公司简称
     * @param transferSubjectDesc 债权主体描述
     * @param dateFormat          生成批次日期
     * @return String
     */
    public static String getCaseBatchNo(String companyShortName, String transferSubjectDesc, String dateFormat) {
        // 公司简称+债权主体名称+生成批次日期
        return companyShortName + Constants.LINE + transferSubjectDesc + Constants.LINE + dateFormat;
    }

    /**
     * 获取当日批次号+1
     * @param oldBatchNo  老的批次号
     * @return String 新批次号
     */
    public static String getTodayNextBatchNo(String oldBatchNo) {
        if(StringUtils.isEmpty(oldBatchNo)){
            return NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(LocalDate.now()) + Constants.OO_1;
        }
        Long nextBatchNo = Long.parseLong(oldBatchNo) + 1L;
        return String.valueOf(nextBatchNo);
    }

    /**
     * 协议编号生成规则：协议模板编号+年月日时分秒yyyyMMddHHmmss+三位随机值，如：ZZDXHZ202311011434550a1
     *
     * @param prefix 固定前缀
     * @return the string
     */
    public static String generateContractNo(String prefix) {
        return prefix +
                OldDateUtil.convert2Str(new Date(), OldDateUtil.YMDHMS) +
                RandomStringUtils.randomAlphanumeric(3);
    }

    /**
     * uuid
     *
     * @return String
     */
    public static String uuid() {
        return UUID.randomUUID().toString();
    }

}
