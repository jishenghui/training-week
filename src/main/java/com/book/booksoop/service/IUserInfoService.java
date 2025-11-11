package com.book.booksoop.service;

import com.book.booksoop.vo.InfoVo;

/**
 * <p>
 * 用户全量信息服务类
 * </p>
 *
 * @author 
 * @since 2025-11-11
 */
public interface IUserInfoService {

    /**
     * 根据用户ID获取用户的完整信息（包括用户信息、地址列表、订单列表）
     * @param userId 用户ID
     * @return 用户完整信息
     */
    InfoVo getUserInfoById(Integer userId);
}