package cn.fintecher.fplms.service.utils;

import cn.fintecher.fplms.entity.managentment.MobileAccount;
import org.apache.commons.lang3.StringUtils;

/**
 * 工作手机双卡双待工具类
 * <p>提供双卡卡槽解析、手机号获取等工具方法</p>
 *
 * @author huchenxi
 * @since 2026-02-25
 */
public final class WorkPhoneUtils {

    private WorkPhoneUtils() {
    }

    /**
     * 解析当前卡槽，确保返回值在有效范围内
     * <p>如果传入的卡槽为 null 或不在 [1,2] 范围内，默认返回卡槽1</p>
     *
     * @param currentSimSlot 当前卡槽值
     * @return 有效的卡槽值(1或2)，默认为1
     */
    public static int resolveCurrentSimSlot(Integer currentSimSlot) {
        return (currentSimSlot != null && (currentSimSlot == 1 || currentSimSlot == 2)) ? currentSimSlot : 1;
    }

    /**
     * 根据卡槽编号获取对应的手机号
     * <p>卡槽1返回 mobileNumber，卡槽2返回 mobileNumber2</p>
     *
     * @param mobileAccount 工作手机账号对象
     * @param simSlot 卡槽编号(1或2)
     * @return 手机号字符串，如果账号为空或手机号不存在则返回空字符串
     */
    public static String getSimPhoneBySlot(MobileAccount mobileAccount, int simSlot) {
        if (mobileAccount == null) {
            return "";
        }
        if (simSlot == 2) {
            return StringUtils.defaultString(mobileAccount.getMobileNumber2());
        }
        return StringUtils.defaultString(mobileAccount.getMobileNumber());
    }

    /**
     * 获取当前激活卡槽的手机号
     * <p>自动解析当前卡槽并返回对应的手机号</p>
     *
     * @param mobileAccount 工作手机账号对象
     * @return 当前卡槽的手机号，如果账号为空或手机号不存在则返回空字符串
     */
    public static String getCurrentSimPhone(MobileAccount mobileAccount) {
        if (mobileAccount == null) {
            return "";
        }
        int simSlot = resolveCurrentSimSlot(mobileAccount.getCurrentSimSlot());
        return getSimPhoneBySlot(mobileAccount, simSlot);
    }
}
