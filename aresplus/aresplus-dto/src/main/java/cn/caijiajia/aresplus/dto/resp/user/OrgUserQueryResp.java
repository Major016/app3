package cn.caijiajia.aresplus.dto.resp.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrgUserQueryResp {
    private List<String> userNames; // 机构及其子机构的“员工用户名”集合（去重、可不含本人）
}
