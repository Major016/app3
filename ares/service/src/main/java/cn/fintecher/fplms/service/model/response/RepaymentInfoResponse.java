package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.List;

@Data
public class RepaymentInfoResponse {

    private List<RepaymentInfoQueryResponse> list;

    private Integer totalNum;

    private List<RepaymentInfoQueryResponse> content;

    private Integer totalElements;

    private Integer totalPages;
}
