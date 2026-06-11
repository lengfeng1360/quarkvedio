package com.somebody.quarkvedio.data.api

import com.somebody.quarkvedio.data.model.response.ApiResponse
import com.somebody.quarkvedio.data.model.response.PublicConfigData
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * 认证 API 服务
 * 登录/注册/退出/公共配置
 */
interface AuthApiService {
    
    /**
     * 用户登录
     * 使用表单提交，成功后返回 302 重定向并设置 Cookie
     * 
     * @param username 用户名
     * @param password 密码
     * @return Response<Unit> 通过检查响应头判断是否成功
     */
    @FormUrlEncoded
    @POST("/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<Unit>
    
    /**
     * 用户注册
     * 使用表单提交，成功后返回 302 重定向到登录页
     * 
     * @param username 用户名
     * @param password 密码
     * @param confirmPassword 确认密码
     * @param inviteCode 邀请码
     * @return Response<Unit> 通过检查响应头判断是否成功
     */
    @FormUrlEncoded
    @POST("/register")
    suspend fun register(
        @Field("username") username: String,
        @Field("password") password: String,
        @Field("confirm_password") confirmPassword: String,
        @Field("invite_code") inviteCode: String
    ): Response<Unit>
    
    /**
     * 退出登录
     * 清除 Session，重定向到登录页
     */
    @GET("/logout")
    suspend fun logout(): Response<Unit>
    
    /**
     * 获取公共配置
     * 获取前端页面所需的基础配置信息
     */
    @GET("/api/public_config")
    suspend fun getPublicConfig(): ApiResponse<PublicConfigData>
}