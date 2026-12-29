package com.zl.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 刷新令牌入参
 *
 * @Author GuihaoLv
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RefreshTokenDto {

    @NotBlank(message = "刷新令牌不能为空")
    private String refreshToken;
}