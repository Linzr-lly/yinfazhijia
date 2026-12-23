package com.xhzb.nursing.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 微信小程序登录结果
 *
 * @author ruoyi
 * @date 2026-11-10
 */
@Schema(description = "微信小程序登录结果")
@Data
public class WxLoginVo
{
    /** 登录令牌 */
    @Schema(title = "登录令牌")
    private String token;

    /** 微信昵称 */
    @Schema(title = "微信昵称")
    private String nickName;
}
