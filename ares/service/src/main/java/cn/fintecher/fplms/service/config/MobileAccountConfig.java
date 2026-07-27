package cn.fintecher.fplms.service.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/22 14:28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MobileAccountConfig {

    List<MobileSupplier> mobileSuppliers;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MobileSupplier {
        String code;
        String name;
    }

}
