package cn.caijiajia.aresplus.dto.resp;

public class CommonResultUtil {

    public static <T> CommonResult<T> success(T data){
        CommonResult<T> commonResult = new CommonResult<>();
        commonResult.setSuccess(true);
        commonResult.setCode(200);
        commonResult.setData(data);
        return commonResult;
    }

    public static <T> CommonResult<T> success(){
        CommonResult<T> commonResult = new CommonResult<>();
        commonResult.setCode(200);
        commonResult.setSuccess(true);
        return commonResult;
    }

    public static <T> CommonResult<T> success(String msg) {
        CommonResult<T> commonResult = new CommonResult<>();
        commonResult.setCode(200);
        commonResult.setSuccess(true);
        commonResult.setMsg(msg);
        return commonResult;
    }

    public static <T> CommonResult<T> fail(Integer code, String msg) {
        CommonResult<T> commonResult = new CommonResult<>();
        commonResult.setCode(code);
        commonResult.setSuccess(false);
        commonResult.setMsg(msg);
        return commonResult;
    }
}
