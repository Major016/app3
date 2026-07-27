package cn.caijiajia.collection.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OutsourceCompanyReq {
    private Long id;

    private String email;

    public boolean isValidEmailList() {
        if (StringUtils.isBlank(email)) {
            return false;
        }
        return email.matches("^[^\\s@]+@[^\\s@]+(\\n[^\\s@]+@[^\\s@]+)*$");
    }
}
