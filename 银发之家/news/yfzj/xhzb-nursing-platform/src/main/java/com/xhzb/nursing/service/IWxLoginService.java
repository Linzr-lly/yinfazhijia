package com.xhzb.nursing.service;

import com.xhzb.nursing.domain.dto.WxLoginDto;
import com.xhzb.nursing.domain.vo.WxLoginVo;

/**
 * 微信小程序登录Service接口
 *
 * @author ruoyi
 * @date 2026-11-10
 */
public interface IWxLoginService
{
    /**
     * 微信小程序登录
     *
     * @param dto 登录请求参数
     * @return 登录结果（令牌 + 用户信息）
     */
    public WxLoginVo login(WxLoginDto dto);
}
