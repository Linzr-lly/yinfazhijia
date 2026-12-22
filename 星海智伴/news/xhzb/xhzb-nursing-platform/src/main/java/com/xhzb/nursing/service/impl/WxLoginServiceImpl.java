package com.xhzb.nursing.service.impl;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.StringUtils;
import com.xhzb.framework.web.service.TokenService;
import com.xhzb.nursing.domain.FamilyMember;
import com.xhzb.nursing.domain.dto.WxLoginDto;
import com.xhzb.nursing.domain.vo.WxLoginVo;
import com.xhzb.nursing.service.IFamilyMemberService;
import com.xhzb.nursing.service.IWxLoginService;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 微信小程序登录Service业务层处理
 *
 * @author ruoyi
 * @date 2026-11-10
 */
@Service
public class WxLoginServiceImpl implements IWxLoginService
{
    /** 微信小程序 appid */
    @Value("${wechat.appid}")
    private String appid;

    /** 微信小程序 secret */
    @Value("${wechat.secret}")
    private String secret;

    /** 登录凭证校验接口（code2Session），用 code 换取 openid、session_key */
    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /** 获取接口调用凭证接口，用 appid + secret 换取 access_token */
    private static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";

    /** 获取手机号接口，用手机号凭证换取用户手机号 */
    private static final String GET_PHONE_NUMBER_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber";

    @Autowired
    private IFamilyMemberService familyMemberService;

    @Autowired
    private TokenService tokenService;

    /**
     * 微信小程序登录
     *
     * @param dto 登录请求参数
     * @return 登录结果（令牌 + 用户信息）
     */
    @Override
    public WxLoginVo login(WxLoginDto dto)
    {
        // 1. 根据前端传入的 code，结合 appid 和 secret 调用微信 code2Session 接口，返回 openid
        String openid = this.getOpenid(dto.getCode());

        // 2. 根据 openid 查询家属信息
        FamilyMember familyMember = familyMemberService.lambdaQuery()
                .eq(FamilyMember::getOpenId, openid)
                .one();

        // 3. 调用微信 getPhoneNumber 接口，用手机号凭证换取手机号
        String phone = this.getPhoneNumber(dto.getPhoneCode());

        // 4. 家属为空，直接新增家属，赋值 openid、手机号、微信昵称
        if (familyMember == null)
        {
            familyMember = new FamilyMember();
            familyMember.setOpenId(openid);
            familyMember.setPhone(phone);
            familyMember.setName(this.generateNickName(phone));
            familyMemberService.save(familyMember);
        }
        else
        {
            // 5. 家属不为空，判断手机号是否与之前一致，不一致则更新手机号
            if (StringUtils.isNotEmpty(phone) && !phone.equals(familyMember.getPhone()))
            {
                FamilyMember updateMember = new FamilyMember();
                updateMember.setId(familyMember.getId());
                updateMember.setPhone(phone);
                familyMemberService.updateById(updateMember);
                familyMember.setPhone(phone);
            }
        }

        // 6. 根据家属的 id 和昵称，使用 TokenService 生成 token 字符串
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("userId", familyMember.getId());
        paramMap.put("nickName", familyMember.getName());
        String token = tokenService.createToken(paramMap);

        // 组装登录结果
        WxLoginVo vo = new WxLoginVo();
        vo.setToken(token);
        vo.setNickName(familyMember.getName());
        return vo;
    }

    /**
     * 调用微信 code2Session 接口，用 code 换取 openid
     *
     * @param code 前端 wx.login 返回的登录凭证
     * @return openid 用户唯一标识
     */
    private String getOpenid(String code)
    {
        if (StringUtils.isEmpty(code))
        {
            throw new ServiceException("登录凭证 code 不能为空");
        }

        HttpResponse response = HttpUtil.createGet(CODE2SESSION_URL)
                .form(Map.of(
                        "appid", appid,
                        "secret", secret,
                        "js_code", code,
                        "grant_type", "authorization_code"))
                .execute();

        JSONObject result = JSONUtil.parseObj(response.body());
        // 调用成功时返回 openid，失败时返回 errcode / errmsg
        if (result.containsKey("openid"))
        {
            return result.getStr("openid");
        }
        throw new ServiceException("微信登录失败：" + result.getStr("errmsg"));
    }

    /**
     * 调用微信 getPhoneNumber 接口，用手机号凭证换取手机号
     *
     * @param phoneCode 前端 getPhoneNumber 按钮返回的凭证
     * @return 手机号
     */
    private String getPhoneNumber(String phoneCode)
    {
        if (StringUtils.isEmpty(phoneCode))
        {
            throw new ServiceException("手机号凭证 phoneCode 不能为空");
        }

        // getPhoneNumber 接口需要 access_token，先获取接口调用凭证
        String accessToken = this.getAccessToken();

        HttpResponse response = HttpUtil.createPost(GET_PHONE_NUMBER_URL + "?access_token=" + accessToken)
                .body(JSONUtil.toJsonStr(Map.of("code", phoneCode)))
                .execute();

        JSONObject result = JSONUtil.parseObj(response.body());
        Integer errcode = result.getInt("errcode");
        if (errcode == null || errcode != 0)
        {
            throw new ServiceException("获取手机号失败：" + result.getStr("errmsg"));
        }
        // 手机号在 phone_info.phoneNumber 字段中
        return result.getJSONObject("phone_info").getStr("phoneNumber");
    }

    /**
     * 调用微信 token 接口，获取接口调用凭证 access_token
     *
     * @return access_token
     */
    private String getAccessToken()
    {
        HttpResponse response = HttpUtil.createGet(ACCESS_TOKEN_URL)
                .form(Map.of(
                        "grant_type", "client_credential",
                        "appid", appid,
                        "secret", secret))
                .execute();

        JSONObject result = JSONUtil.parseObj(response.body());
        String accessToken = result.getStr("access_token");
        if (StringUtils.isEmpty(accessToken))
        {
            throw new ServiceException("获取 access_token 失败：" + result.getStr("errmsg"));
        }
        return accessToken;
    }

    /**
     * 随机生成微信昵称：4 字前缀 + 手机号后四位
     *
     * @param phone 手机号
     * @return 微信昵称
     */
    private String generateNickName(String phone)
    {
        // 用户昵称前缀集合
        List<String> nickNameList = Arrays.asList("大吉大利", "今晚吃鸡", "福星高照", "好事发生", "匆匆忙忙", "连滚带爬", "从从容容", "游刃有余");
        // 打乱集合中全部元素的顺序
        Collections.shuffle(nickNameList);
        String prefix = nickNameList.get(0);
        // 手机号后四位作为后缀
        String postfix = (StringUtils.isNotEmpty(phone) && phone.length() >= 4) ? phone.substring(phone.length() - 4) : RandomStringUtils.randomNumeric(4);
        return prefix + postfix;
    }
}
