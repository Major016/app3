package cn.caijiajia.collection.form;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

/**
 * 
 * @author xun.wang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CommonResp<T> {
    private String code;
    private String message;

    private T data;

    public static <T> CommonResp<T>  build(String code,String msg){
        return  build(code,msg,null);
    }
    public static <T> CommonResp<T>  build(String code,String message, T data){
       return  new CommonResp<T>()
                .setCode(code)
                .setMessage(message)
                .setData(data);
    }
    public static  <T> CommonResp<T>  success(){
        return success(null);
    }
    public static <T> CommonResp<T>  success(T data){
        return build("200","成功",data);
    }
    public static  <T> CommonResp<T>  failure(){
        return build("500","服务异常");
    }
    public static  <T> CommonResp<T>  failure(String msg){
        return build("500",msg);
    }


    public static boolean isSuccess(CommonResp commonResp){
        return null!=commonResp && StringUtils.equals("000",commonResp.getCode());
    }
}
