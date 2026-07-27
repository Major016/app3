package cn.caijiajia.collectionmeasure.application.validation;

import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 错误收集器，用于在业务校验中收集多个错误信息，并可在最后统一抛出异常。
 * 支持链式调用、去重、定制拼接符等。
 *
 * <p>典型用法：</p>
 * <pre>
 *     ErrorCollector ec = new ErrorCollector()
 *         .dedup(true)
 *         .joiner("；");
 *     ec.addIf(name == null, ResponseCode.BADGE_ARG_ERROR, "名称不能为空");
 *     ec.addIf(age < 0, ResponseCode.BADGE_ARG_ERROR, "年龄不能为负");
 *     ec.throwCombinedIfAny();
 * </pre>
 *
 * @author wukaiho
 * @since 2025/9/29
 */
public class ErrorCollector {
    private final List<ErrorDetail> list = new ArrayList<>();
    /** 是否启用错误信息去重（保持首次出现的顺序） */
    private boolean dedup = false;
    /** 错误信息拼接符；为空字符串则直接连接。 */
    private String joiner = "";

    // --- 配置方法 ---

    /**
     * 启用或关闭错误信息去重。
     *
     * @param d true 表示去重，false 表示保留全部
     * @return 当前 ErrorCollector 对象（支持链式调用）
     */
    public ErrorCollector dedup(boolean d) { this.dedup = d; return this; }

    /**
     * 设置错误信息拼接符。
     * <p>例如使用中文分号 {@code "；"} 或空格 {@code " "}。</p>
     * 若传入 null，则视为 ""。
     *
     * @param j 拼接符字符串
     * @return 当前 ErrorCollector 对象（支持链式调用）
     */
    public ErrorCollector joiner(String j) { this.joiner = (j == null) ? "" : j; return this; }

    // --- 添加错误方法 ---

    /**
     * 添加一个错误，使用 {@link ResponseCode} 默认提示信息。
     *
     * @param rc 响应码枚举（若为 null 则忽略）
     * @return 当前 ErrorCollector 对象
     */
    public ErrorCollector add(ResponseCode rc) {
        if (rc != null) list.add(new ErrorDetail(rc.getCode(), rc.getMsg()));
        return this;
    }

    /**
     * 添加一个错误，可指定自定义错误信息。
     * 若自定义信息为空，则使用枚举默认信息。
     *
     * @param rc 响应码枚举
     * @param overrideMsg 自定义错误信息（可为空）
     * @return 当前 ErrorCollector 对象
     */
    public ErrorCollector add(ResponseCode rc, String overrideMsg) {
        if (rc != null) list.add(new ErrorDetail(rc.getCode(), StringUtils.defaultString(overrideMsg, rc.getMsg())));
        return this;
    }

    /**
     * 添加一个原始错误记录。
     *
     * @param code 错误码
     * @param msg 错误信息（可为空）
     * @return 当前 ErrorCollector 对象
     */
    public ErrorCollector addRaw(int code, String msg) {
        list.add(new ErrorDetail(code, StringUtils.defaultString(msg, "")));
        return this;
    }

    /**
     * 置顶添加一条纯文案错误信息（错误码使用 BADGE_ARG_ERROR）。
     * 无论是否启用去重，都会在合并展示时排在第一位。
     *
     * @param msg 错误信息（为空则忽略）
     * @return 当前 ErrorCollector 对象
     */
    public ErrorCollector addFirstOnce(String msg) {
        if (StringUtils.isBlank(msg)) return this;
        if (!list.isEmpty() && StringUtils.equals(list.get(0).getMsg(), msg)) return this;
        // 若列表中已有同文案，且开启去重也会保留首条，这里可按需检测
        list.add(0, new ErrorDetail(ResponseCode.BADGE_ARG_ERROR.getCode(), msg));
        return this;
    }

    /**
     * 条件成立时添加一个错误（使用枚举默认信息）。
     *
     * @param cond 条件为 true 时添加
     * @param rc 响应码枚举
     * @return 当前 ErrorCollector 对象
     */
    public ErrorCollector addIf(boolean cond, ResponseCode rc) {
        if (cond) add(rc);
        return this;
    }

    /**
     * 条件成立时添加一个错误（可指定自定义信息）。
     *
     * @param cond 条件为 true 时添加
     * @param rc 响应码枚举
     * @param overrideMsg 自定义错误信息
     * @return 当前 ErrorCollector 对象
     */
    public ErrorCollector addIf(boolean cond, ResponseCode rc, String overrideMsg) {
        if (cond) add(rc, overrideMsg);
        return this;
    }

    /**
     * 判断是否存在已收集的错误。
     *
     * @return true 表示存在错误，false 表示无错误
     */
    public boolean hasErrors() { return !list.isEmpty(); }

    /**
     * 获取全部错误详情列表。
     * <p>注意：返回的是内部可变对象，修改会影响原集合。</p>
     *
     * @return 错误详情列表
     */
    public List<ErrorDetail> getAll() { return list; }

    /**
     * 若存在错误，则抛出 {@link MultiErrorClientException} 异常。
     * <p>错误信息会根据 {@code dedup} 与 {@code joiner} 配置合并。</p>
     * <p>顶层异常码固定为 {@link ResponseCode#BADGE_ARG_ERROR}。</p>
     *
     * @throws MultiErrorClientException 当存在错误时
     */
    public void throwCombinedIfAny() {
        if (list.isEmpty()) return;

        String combined = combineMessages(list, dedup, joiner);

        int topCode = ResponseCode.BADGE_ARG_ERROR.getCode();
        throw new MultiErrorClientException(topCode, combined, list);
    }

    /**
     * 若存在错误，则抛出 {@link MultiErrorClientException} 异常。
     * <p>错误信息会根据 {@code dedup} 与 {@code joiner} 配置合并。</p>
     * <p>顶层异常码固定为 {@link ResponseCode#BADGE_ARG_ERROR}。</p>
     *
     * @throws MultiErrorClientException 当存在错误时
     */
    public void throwCombinedIfAnyWithSaveError() {
        if (list.isEmpty()) return;

        String combined = combineMessages(list, dedup, joiner);
        String prefix = "保存失败！";
        if (StringUtils.isNotBlank(joiner)) {
            combined = prefix + joiner + combined;
        } else {
            combined = prefix + combined;
        }
        throw new MultiErrorClientException(ResponseCode.BADGE_ARG_ERROR.getCode(), combined, list);
    }

    // --- 内部工具方法 ---

    private static String combineMessages(List<ErrorDetail> errs, boolean dedup, String joiner) {
        if (!dedup) {
            StringBuilder sb = new StringBuilder();
            for (ErrorDetail e : errs) {
                if (StringUtils.isNotBlank(e.getMsg())) sb.append(e.getMsg());
                if (StringUtils.isNotBlank(joiner)) sb.append(joiner);
            }
            // 去掉末尾多余的拼接符
            if (StringUtils.isNotBlank(joiner) && sb.length() >= joiner.length()) {
                sb.setLength(sb.length() - joiner.length());
            }
            return sb.toString();
        } else {
            Set<String> seen = new LinkedHashSet<>();
            for (ErrorDetail e : errs) {
                if (StringUtils.isNotBlank(e.getMsg())) seen.add(e.getMsg());
            }
            return String.join(StringUtils.defaultString(joiner, ""), seen);
        }
    }
}