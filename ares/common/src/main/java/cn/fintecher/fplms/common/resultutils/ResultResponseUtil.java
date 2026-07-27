package cn.fintecher.fplms.common.resultutils;


/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/23 18:04
 */
public class ResultResponseUtil {
    public static ResultResponse success(Object object) {
        return ResultResponse.builder()
                .code(200)
                .message("返回成功")
                .data(object).build();
    }

    public static ResultResponse success() {
        return success(null);
    }

    public static ResultResponse error(Integer code, String message) {
        return ResultResponse.builder()
                .code(code)
                .message(message)
                .build();
    }

}
