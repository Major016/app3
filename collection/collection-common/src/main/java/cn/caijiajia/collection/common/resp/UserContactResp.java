package cn.caijiajia.collection.common.resp;

import cn.caijiajia.collection.common.bo.UserContactBO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserContactResp {
    private List<UserContactBO> userContactBOList;

}
