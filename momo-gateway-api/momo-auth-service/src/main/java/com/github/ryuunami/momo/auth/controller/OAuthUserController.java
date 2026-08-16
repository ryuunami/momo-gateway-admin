package com.github.ryuunami.momo.auth.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;


/**
 * 用户控制
 *
 * @author ryuunami
 */
@Controller
@SuppressWarnings("unchecked")
public class OAuthUserController {


    @Value("${auth.login-title:基础平台身份认证系统}")
    private String loginTitle;

    @Value("${auth.login-tab-title:基础平台身份认证系统}")
    private String loginTabTitle;

    @Value("${auth.record-number:网站备案号：XXXXXXXXXXX}")
    private String recordNumber;

    /**
     * 授权码模式自定义页面
     * 附带一些标题配置，在配置文件中读取
     * 用于不同环境下，标题不同的需求
     *
     * @author LIU
     * @date 2023/3/13 21:05
     * @return org.springframework.web.servlet.ModelAndView
     */
    @GetMapping("/login")
    public ModelAndView loginPage() {
        Map<String, String> map = new HashMap();
        map.put("title", loginTitle);
        map.put("tabTitle", loginTabTitle);
        map.put("recordNumber", recordNumber);
        return new ModelAndView("login", map);

    }

    @RequestMapping("/exit")
    public String exit(HttpServletRequest request, HttpServletResponse response) {
        // token can be revoked here if needed
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {//清除认证
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }
        return "redirect:/logout?" + request.getQueryString();
    }


}
