package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: changyong
 * @Date: 2018/8/16 17:57
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentInfoBo {

     private String mobile;
     private String identificationNo;
     private String repaymentBegin;
     private String repaymentEnd;

}
