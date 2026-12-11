package com.wmy.mianshipingtai.constant;

public interface RedisssionConstant {

    String USER_SIGN_IN_REDIS_KEY_PREFIX="user_signins:";

//获取用户签到记录的redis key
    static String getUserSignInRedisKey(int year,long userId){
        return String.format("%s:%s:%s",USER_SIGN_IN_REDIS_KEY_PREFIX,year,userId);
    }
}
