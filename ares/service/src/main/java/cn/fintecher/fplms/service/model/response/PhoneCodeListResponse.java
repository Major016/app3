package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.PhoneCodeModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhoneCodeListResponse {

    @ApiModelProperty("电话码")
    private List<PhoneCodeListDTO> phoneCodeListDTO;

    @ApiModelProperty("是否分案")
    private boolean distribute = false;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PhoneCodeListDTO {

        @ApiModelProperty("标题")
        private String title;

        @ApiModelProperty("数据")
        private List<PhoneCodeModel> data;

    }
}
