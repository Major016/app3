package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CaseImportManualRequest {
    @NotBlank(message = "bizNo不能为空")
    private String bizNo;

    /**
     * 场景
     */
    @NotBlank(message = "场景枚举不能为空")
    private String scene;

    @NotBlank(message = "uid不能为空")
    private String uid;

    @NotBlank(message = "bizSerial不能为空")
    private String bizSerial;
}
