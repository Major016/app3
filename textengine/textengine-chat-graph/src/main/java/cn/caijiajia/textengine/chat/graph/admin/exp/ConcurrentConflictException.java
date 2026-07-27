package cn.caijiajia.textengine.chat.graph.admin.exp;

import cn.caijiajia.framework.exceptions.CjjException;

/**
 * 并发冲突异常。
 * <p>
 * 当 CAS 操作失败（状态已变更或版本冲突）时抛出此异常。
 * 通常表示用户需要刷新数据后重试。
 * <p>
 * HTTP 状态码使用 409 Conflict，表示请求与资源当前状态冲突。
 *
 * @author wuyongle
 * @date 2026-05-20
 */
public class ConcurrentConflictException extends CjjException {

    /**
     * HTTP 状态码：409 Conflict。
     */
    private static final int HTTP_STATUS = 409;

    /**
     * 业务错误码。
     */
    private static final int BIZ_CODE = 409;

    /**
     * 默认错误消息。
     */
    private static final String DEFAULT_MESSAGE = "数据已变更，操作失败，请刷新后重试";

    /**
     * 构造并发冲突异常（使用默认消息）。
     */
    public ConcurrentConflictException() {
        super(HTTP_STATUS, BIZ_CODE, DEFAULT_MESSAGE);
    }

    /**
     * 构造并发冲突异常（自定义消息）。
     *
     * @param message 错误信息
     */
    public ConcurrentConflictException(String message) {
        super(HTTP_STATUS, BIZ_CODE, message);
    }
}
