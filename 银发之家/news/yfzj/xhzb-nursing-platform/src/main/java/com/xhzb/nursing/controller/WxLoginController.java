package com.xhzb.nursing.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.xhzb.common.annotation.Anonymous;
import com.xhzb.common.core.controller.BaseController;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.nursing.domain.dto.WxLoginDto;
import com.xhzb.nursing.service.IWxLoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 微信小程序登录Controller
 *
 * @author ruoyi
 * @date 2026-11-10
 */
@RestController
@RequestMapping("/member/user")
@Tag(name = "微信小程序登录相关接口")
public class WxLoginController extends BaseController
{
    @Autowired
    private IWxLoginService wxLoginService;

    /**
     * 微信小程序登录
     */
    @Anonymous
    @PostMapping("/login")
    @Operation(summary = "微信小程序登录")
    public AjaxResult login(@RequestBody WxLoginDto dto)
    {
        return success(wxLoginService.login(dto));
    }
}
