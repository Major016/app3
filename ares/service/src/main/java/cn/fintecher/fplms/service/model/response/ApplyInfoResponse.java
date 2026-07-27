package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.List;

@Data
public class ApplyInfoResponse {

    private List<ApplyInfoQueryResponse> list;

    private Integer totalNum;

    private List<ApplyInfoQueryResponse> content;

    private Integer totalElements;

    private Integer totalPages;

}
