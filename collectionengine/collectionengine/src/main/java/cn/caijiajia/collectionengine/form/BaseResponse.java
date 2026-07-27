package cn.caijiajia.collectionengine.form;

import lombok.Data;

import java.util.Objects;

@Data
public class BaseResponse<T> {
    /**
     * 消息
     */
    private String message;

    private Integer code;

    private T data;

    public BaseResponse(Integer code, String message, T data) {
        this.message = message;
        this.code = code;
        this.data = data;
    }

    public BaseResponse(Integer code, String message) {
        this.message = message;
        this.code = code;
    }

    public static BaseResponse<Object> success(Object obj) {
        BaseResponse<Object> response;
        if (Objects.nonNull(obj)) {
            response = success();
            response.setData(obj);
        } else {
            response = success();
        }
        return response;
    }

    public static BaseResponse<Object> success() {
        return new BaseResponse<>(200, "成功", null);
    }

    public static BaseResponse<Object> error(int code, String msg) {
        return new BaseResponse<>(code, msg, null);
    }

}
