package cn.caijiajia.aresplus.dto.req.personmgm;

import lombok.Data;

import java.util.List;

@Data
public class UserListReq {
    List<String> primaryUserIds;

    List<String> replaceUserIds;
}
