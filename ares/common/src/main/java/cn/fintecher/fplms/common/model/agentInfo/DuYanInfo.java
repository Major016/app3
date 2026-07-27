package cn.fintecher.fplms.common.model.agentInfo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DuYanInfo {

    private String accountId;

    private String token;

    private Map<String, String> config;

}
