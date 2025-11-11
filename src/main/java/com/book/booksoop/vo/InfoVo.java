package com.book.booksoop.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Title: InfoVo
 * @Author 纪圣辉
 * @Package com.book.booksoop.vo
 * @Date 2025/11/11 19:59
 * @description: 用户全量信息vo
 */
@Data
public class InfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户信息
     */
    private UserVO user;

    /**
     * 用户地址列表
     */
    private List<AddressVO> addressList;

    /**
     * 用户订单列表
     */
    private List<OrderVO> orderList;

}
