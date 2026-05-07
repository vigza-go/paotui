package com.campus.runner.common.wechat;

import cn.hutool.json.JSONUtil;
import cn.hutool.http.HttpUtil;
import com.campus.runner.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信OAuth2登录服务
 *
 * 文档: https://developers.weixin.qq.com/doc/offiaccount/OA_Web_Apps/Wechat_webpage_Authorization.html
 */
@Service
public class WechatService {

    @Value("${wechat.app-id:}")
    private String appId;

    @Value("${wechat.app-secret:}")
    private String appSecret;

    @Value("${wechat.enabled:false}")
    private boolean enabled;

    private static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/sns/oauth2/access_token";
    private static final String USER_INFO_URL = "https://api.weixin.qq.com/sns/userinfo";

    /**
     * 微信登录结果
     */
    public static class WechatLoginResult {
        private String openid;
        private String unionid;
        private String nickname;
        private String avatar;
        private Integer gender;  // 1=男, 2=女, 0=未知
        private String province;
        private String city;

        // getters and setters
        public String getOpenid() { return openid; }
        public void setOpenid(String openid) { this.openid = openid; }
        public String getUnionid() { return unionid; }
        public void setUnionid(String unionid) { this.unionid = unionid; }
        public String getNickname() { return nickname; }
        public void setNickname(String nickname) { this.nickname = nickname; }
        public String getAvatar() { return avatar; }
        public void setAvatar(String avatar) { this.avatar = avatar; }
        public Integer getGender() { return gender; }
        public void setGender(Integer gender) { this.gender = gender; }
        public String getProvince() { return province; }
        public void setProvince(String province) { this.province = province; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
    }

    /**
     * 使用授权码获取访问令牌和用户信息
     *
     * @param code 微信授权码
     * @return 微信登录结果
     */
    public WechatLoginResult loginByCode(String code) {
        if (!enabled) {
            throw new BusinessException("微信登录功能暂未开放");
        }

        if (code == null || code.isBlank()) {
            throw new BusinessException("无效的授权码");
        }

        // 1. 用code换取access_token
        Map<String, Object> tokenParams = new HashMap<>();
        tokenParams.put("appid", appId);
        tokenParams.put("secret", appSecret);
        tokenParams.put("code", code);
        tokenParams.put("grant_type", "authorization_code");

        String tokenResponse;
        try {
            tokenResponse = HttpUtil.get(ACCESS_TOKEN_URL, tokenParams);
        } catch (Exception e) {
            throw new BusinessException("微信服务连接失败");
        }

        cn.hutool.json.JSONObject tokenJson = JSONUtil.parseObj(tokenResponse);
        if (tokenJson.containsKey("errcode")) {
            int errcode = tokenJson.getInt("errcode");
            String errmsg = tokenJson.getStr("errmsg");
            throw new BusinessException("微信授权失败: " + errmsg + " (" + errcode + ")");
        }

        String accessToken = tokenJson.getStr("access_token");
        String openid = tokenJson.getStr("openid");
        String unionid = tokenJson.getStr("unionid");

        // 2. 获取用户信息
        Map<String, Object> userParams = new HashMap<>();
        userParams.put("access_token", accessToken);
        userParams.put("openid", openid);

        String userResponse;
        try {
            userResponse = HttpUtil.get(USER_INFO_URL, userParams);
        } catch (Exception e) {
            throw new BusinessException("获取微信用户信息失败");
        }

        cn.hutool.json.JSONObject userJson = JSONUtil.parseObj(userResponse);
        if (userJson.containsKey("errcode")) {
            int errcode = userJson.getInt("errcode");
            String errmsg = userJson.getStr("errmsg");
            throw new BusinessException("微信用户信息获取失败: " + errmsg + " (" + errcode + ")");
        }

        // 3. 构建结果
        WechatLoginResult result = new WechatLoginResult();
        result.setOpenid(openid);
        result.setUnionid(unionid);
        result.setNickname(userJson.getStr("nickname"));
        result.setAvatar(userJson.getStr("headimgurl"));
        result.setGender(userJson.getInt("sex"));
        result.setProvince(userJson.getStr("province"));
        result.setCity(userJson.getStr("city"));

        return result;
    }

    /**
     * 获取微信授权URL（用于生成二维码）
     *
     * @param redirectUri 回调地址
     * @param state 状态参数
     * @return 授权URL
     */
    public String getAuthorizationUrl(String redirectUri, String state) {
        if (!enabled) {
            return null;
        }

        String encodedRedirectUri = java.net.URLEncoder.encode(redirectUri, java.nio.charset.StandardCharsets.UTF_8);
        return String.format(
            "https://open.weixin.qq.com/connect/qrconnect?appid=%s&redirect_uri=%s&response_type=code&scope=snsapi_login&state=%s#wechat_redirect",
            appId, encodedRedirectUri, state
        );
    }

    public boolean isEnabled() {
        return enabled;
    }
}
