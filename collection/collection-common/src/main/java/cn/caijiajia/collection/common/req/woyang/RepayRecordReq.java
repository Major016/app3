package cn.caijiajia.collection.common.req.woyang;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.security.MessageDigest;
import java.util.Map;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 上午10:24
 * @Description: 沃央还款接口请求结构体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RepayRecordReq {

    private String requestCode; //	甲方代码	String（10）
    private String custNo; //	客户号	String（30）
    private String orderNo; //	订单号	String（30）
    private String repayAmt; //	还款金额	String（20）
    private String flag; //	是否结清	String（1） 1-是，0-否
    private String key; //	key	String(32)

    public String getMd5Key(String code) {
        Map<String, String> res = Maps.newLinkedHashMap();

        res.put("custNo", this.custNo);
        res.put("flag", this.flag);
        res.put("orderNo", this.orderNo);
        res.put("repayAmt", ""+this.repayAmt);
        res.put("requestCode", this.requestCode);

        return stringToMD5(JSONObject.toJSONString(res)+code+this.orderNo);
    }

    public static String stringToMD5(String plainText) {
        try {
            MessageDigest m = MessageDigest.getInstance("MD5");
            m.update(plainText.getBytes("UTF8"));
            byte s[] = m.digest();
            String result = "";
            for (int i = 0; i < s.length; i++) {
                result += Integer.toHexString((0x000000FF & s[i]) | 0xFFFFFF00).substring(6);
            }
            return result;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        RepayRecordReq re =
                RepayRecordReq.builder()
                        .custNo("110002")
                        .flag("1")
                        .orderNo("201910002")
                        .repayAmt("15003408")
                        .requestCode("huanbei")
                        .build();
        System.out.println(re.getMd5Key("992020001"));
    }

}
