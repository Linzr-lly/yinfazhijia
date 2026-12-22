package com.xhzb.nursing.service;

import java.util.List;

import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.nursing.domain.Device;
import com.xhzb.nursing.domain.vo.DeviceDetailVo;
import com.xhzb.nursing.domain.vo.ProductVo;

/**
 * 设备Service接口
 *
 * @author ruoyi
 * @date 2026-11-13
 */
public interface IDeviceService {
    /**
     * 查询设备列表
     *
     * @param device 设备查询条件
     * @return 设备集合
     */
    List<Device> selectDeviceList(Device device);

    /**
     * 从物联网平台同步产品下的设备列表
     */
    void syncProductList();

    /**
     * 查询所有产品列表
     *
     * @return 产品列表
     */
    List<ProductVo> allProduct();

    /**
     * 注册设备
     *
     * @param device 设备信息
     * @return 结果
     */
    int registerDevice(Device device);

    /**
     * 修改设备
     *
     * @param device 设备信息
     * @return 结果
     */
    int updateDevice(Device device);

    /**
     * 删除设备
     *
     * @param iotId 物联网设备ID
     * @return 结果
     */
    int deleteDevice(String iotId);

    /**
     * 查询设备详情
     *
     * @param iotId
     * @return
     */
    DeviceDetailVo queryDeviceDetail(String iotId);

    /**
     * 查询设备上报数据
     * @param iotId
     * @return
     */
    AjaxResult queryServiceProperties(String iotId);

    /**
     * 查询产品详情
     * @param productKey
     * @return
     */
    AjaxResult queryProduct(String productKey);
}