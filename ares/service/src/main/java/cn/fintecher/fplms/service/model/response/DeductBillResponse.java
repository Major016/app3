package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.List;

@Data
public class DeductBillResponse {

    private List<DeductBillQueryResponse> list;

    private Integer totalNum;

    private List<DeductBillQueryResponse> content;

    private Integer totalElements;

    private Integer totalPages;
}
