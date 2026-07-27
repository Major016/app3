package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import java.util.List;

@Data
public class CustomerContactFeignRequest {
    private List<String> uids;
    private String querySystem;
    private String useScene;
}
