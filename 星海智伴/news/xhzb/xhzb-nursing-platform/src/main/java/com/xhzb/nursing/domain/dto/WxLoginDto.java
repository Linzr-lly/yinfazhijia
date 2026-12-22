package com.xhzb.nursing.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 微信小程序登录请求参数
 *
 * @author ruoyi
 * @date 2026-11-10
 */
@Schema(description = "微信小程序登录请求参数")
@Data
public class WxLoginDto
{
    /** 微信登录凭证（wx.login 返回的 code） */
    @Schema(title = "微信登录凭证")
    private String code;

    /** 微信用户昵称 */
    @Schema(title = "微信用户昵称")
    private String nickName;

    /** 手机号获取凭证（getPhoneNumber 按钮返回的 code） */
    @Schema(title = "手机号获取凭证")
    private String phoneCode;
}
