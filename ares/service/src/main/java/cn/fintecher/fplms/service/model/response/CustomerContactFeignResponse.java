package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.List;

/**
 * 数禾用户号码平台联系人出参
 */
@Data
public class CustomerContactFeignResponse {
    private String uid;
    private List<CustomerContactInfoVO> list;
}
