package cn.fintecher.fplms.service.model.response;

/**
 * Created by xuhualong on 2017/2/8.
 */
public class CommonResult {
    /**
     * 是否成功
     * 成功 - true; 失败 - false
     */
    private boolean success;
    /**
     * 消息
     */
    private String msg;

    private Integer code;

    private String state;

    private String message;

    private Object data;

    public CommonResult(boolean success, int code, Object data) {
        this.success = success;
        this.code = code;
        this.data = data;
    }

    public CommonResult(boolean success, int code) {
        this.success = success;
        this.code = code;
    }


    public CommonResult(boolean success, int code, String msg) {
        this.success = success;
        this.code = code;
        this.msg = msg;
    }

    public CommonResult(String state, String message) {
        this.state = state;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public CommonResult() {
    }

    public CommonResult(boolean b) {
        this.setSuccess(b);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
