package cn.caijiajia.collection.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by heshuyuan on 16/9/21.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeductForm {
    private String customerNo;

    private String calType;

    private List<String> stagePlanNoList;

    private String orderNo;

    private Integer deductAmount;

    private String operator;

    private String deductCardId;

    public Integer getDeductAmount() {
        return deductAmount;
    }

    public List<String> getStagePlanNoList() {
        return stagePlanNoList;
    }

    public String getOrderNo() {
        return orderNo;
    }

}
