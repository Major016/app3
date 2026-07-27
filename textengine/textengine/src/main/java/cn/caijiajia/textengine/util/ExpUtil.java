package cn.caijiajia.textengine.util;

import cn.caijiajia.framework.exceptions.CjjException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;


/**
 * 异常工具类
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExpUtil {

    /**
     * 异常code
     */
    private int code;

    /**
     * 异常信息
     */
    private String msg;


    /**
     * http状态码
     */
    private int status;


    /**
     * code & msg构造方法
     *
     * @param code code
     * @param msg  msg
     */
    private ExpUtil(int code, String msg) {
        this.status = HttpStatus.OK.value();
        this.code = code;
        this.msg = msg;
    }


    /**
     * 创建异常工具类
     *
     * @param code code
     * @param msg  msg
     * @return ExpUtil
     */
    public static ExpUtil of(int code, String msg) {
        return new ExpUtil(code, msg);
    }

    /**
     * 创建异常工具类
     *
     * @param code   code
     * @param msg    msg
     * @param status status
     * @return ExpUtil
     */
    public static ExpUtil of(int code, String msg, int status) {
        return new ExpUtil(code, msg, status);
    }


    /**
     * 创建异常实例
     *
     * @return CjjException
     */
    public CjjException unchecked() {
        return new CjjException(this.status, this.code, this.msg);
    }

    /**
     * 直接抛出异常
     */
    public void fire() {
        throw new CjjException(this.status, this.code, this.msg);
    }

}
