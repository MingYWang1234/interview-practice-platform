package com.wmy.mianshipingtai.satoken;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.Header;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.wmy.mianshipingtai.common.ErrorCode;
import com.wmy.mianshipingtai.exception.ThrowUtils;

import javax.servlet.http.HttpServletRequest;

//设备工具类
public class DeviceUtil {

    public static String getRequestDevice(HttpServletRequest request){
        String userAgent = request.getHeader(Header.USER_AGENT.toString());
        //使用hutool解析userAgent
        UserAgent ua = UserAgentUtil.parse(userAgent);
        ThrowUtils.throwIf(ua == null, ErrorCode.OPERATION_ERROR);
        String defaultDevice="pc";
        //是否小程序
        if (isMiniProgram(userAgent)){
            defaultDevice="miniProgram";
        }else if (isPad(userAgent)){
            //是否PAD
            defaultDevice="pad";
        }else if (ua.isMobile()){
            //是否手机
            defaultDevice="mobile";
        }else{
            defaultDevice="pc";
        }
        return defaultDevice;
    }


//    * 一般通过 User-Agent 字符串中的 "MicroMessenger" 来判断是否是微信小程序
// **/
//
    private static boolean isMiniProgram(String userAgentStr) {
        // 判断 User-Agent 是否包含 "MicroMessenger" 表示是微信环境
        return StrUtil.containsIgnoreCase(userAgentStr, "MicroMessenger")
                && StrUtil.containsIgnoreCase(userAgentStr, "MiniProgram");
    }

    /**
     * 判断是否为平板设备
     * 支持 iOS（如 iPad）和 Android 平板的检测
     **/

    private static boolean isPad(String userAgentStr) {
        // 检查 iPad 的 User-Agent 标志
        boolean isIpad = StrUtil.containsIgnoreCase(userAgentStr, "iPad");

        // 检查 Android 平板（包含 "Android" 且不包含 "Mobile"）
        boolean isAndroidTablet = StrUtil.containsIgnoreCase(userAgentStr, "Android")
                && !StrUtil.containsIgnoreCase(userAgentStr, "Mobile");

        // 如果是 iPad 或 Android 平板，则返回 true
        return isIpad || isAndroidTablet;
    }
}
