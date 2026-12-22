package com.xhzb.nursing.service.impl;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.huaweicloud.sdk.iotda.v5.IoTDAClient;

import com.huaweicloud.sdk.iotda.v5.model.*;
import com.xhzb.common.constant.CacheConstants;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.exception.base.BaseException;
import com.xhzb.common.utils.StringUtils;
import com.xhzb.nursing.domain.Device;
import com.xhzb.nursing.domain.vo.DeviceDetailVo;
import com.xhzb.nursing.domain.vo.ProductVo;
import com.xhzb.nursing.mapper.DeviceMapper;
import com.xhzb.nursing.service.IDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 设备Service业务层处理
 *
 * @author ruoyi
 * @date 2026-11-13
 */
@Service
public class DeviceServiceImpl implements IDeviceService
{
    /** 单次查询条数 */
    private static final int QUERY_LIMIT = 100;

    @Autowired
    private DeviceMapper deviceMapper;

    @Autowired
    private IoTDAClient iotDAClient;
    @Autowired
    private RedisTemplate<String,String> redisTemplate;


    /**
     * 查询设备列表
     *
     * @param device 设备查询条件
     * @return 设备集合
     */
    @Override
    public List<Device> selectDeviceList(Device device)
    {
        return deviceMapper.selectDeviceList(device);
    }

    /**
     * 同步产品列表
     */
    @Override
    public void syncProductList() {
        //请求参数
        ListProductsRequest listProductsRequest = new ListProductsRequest();
        //设置条数
        listProductsRequest.setLimit(50);
        //发起请求
        ListProductsResponse response = iotDAClient.listProducts(listProductsRequest);
        if(response.getHttpStatusCode() != 200){
            throw new BaseException("物联网接口 - 查询产品，同步失败");
        }
        //存储到redis
        redisTemplate.opsForValue().set(CacheConstants.IOT_ALL_PRODUCT_LIST, JSONUtil.toJsonStr(response.getProducts()));

    }

    /**
     * 查询所有产品列表
     *
     * @return
     */
    @Override
    public List<ProductVo> allProduct() {
        //从redis中查询数据
        String jsonStr = redisTemplate.opsForValue().get(CacheConstants.IOT_ALL_PRODUCT_LIST);
        //如果数据为空，则返回一个空集合
        if(StringUtils.isEmpty(jsonStr)){
            return Collections.emptyList();
        }
        //解析数据，并返回
        return JSONUtil.toList(jsonStr, ProductVo.class);
    }

    /**
     * 注册设备
     *
     * @param device 设备信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int registerDevice(Device device)
    {
        // 校验设备标识码（节点id）格式，避免中文等非法字符触发平台校验异常
        validateNodeId(device.getNodeId());

        // 校验设备名称是否重复
        Long nameCount = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceName, device.getDeviceName()));
        if (nameCount > 0)
        {
            throw new ServiceException("设备名称已存在");
        }

        // 校验设备标识符（节点id）是否重复
        Long nodeCount = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getNodeId, device.getNodeId()));
        if (nodeCount > 0)
        {
            throw new ServiceException("设备标识符已存在");
        }

        // 校验同一个位置是否已绑定相同产品
        Long locationCount = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getBindingLocation, device.getBindingLocation())
                .eq(Device::getLocationType, device.getLocationType())
                .eq(Device::getPhysicalLocationType, device.getPhysicalLocationType())
                .eq(Device::getProductKey, device.getProductKey()));
        if (locationCount > 0)
        {
            throw new ServiceException("该位置已绑定相同产品");
        }

        // 生成32位设备秘钥
        String secret = IdUtil.fastSimpleUUID();

        // 组装华为云物联网平台注册设备请求
        AddDevice addDevice = new AddDevice();
        addDevice.setDeviceName(device.getDeviceName());
        addDevice.setNodeId(device.getNodeId());
        addDevice.setProductId(device.getProductKey());
        AuthInfo authInfo = new AuthInfo();
        authInfo.setSecret(secret);
        addDevice.setAuthInfo(authInfo);

        AddDeviceRequest request = new AddDeviceRequest();
        request.setBody(addDevice);

        // 调用华为云注册设备接口，响应状态码201表示成功
        AddDeviceResponse response = iotDAClient.addDevice(request);
        if (response.getHttpStatusCode() != 201)
        {
            throw new BaseException("物联网接口 - 注册设备，注册失败");
        }

        // 组装设备数据并插入本地设备表
        device.setIotId(response.getDeviceId());
        device.setSecret(secret);
        return deviceMapper.insert(device);
    }

    @Override
    public DeviceDetailVo queryDeviceDetail(String iotId) {
        //查询本地设备数据
        Device device = deviceMapper.selectOne(Wrappers.<Device>lambdaQuery().eq(Device::getIotId, iotId));
        if(ObjectUtil.isEmpty(device)){
            return null;
        }
        //调用华为云接口查询设备详情
        ShowDeviceRequest request = new ShowDeviceRequest();
        request.setDeviceId(iotId);
        ShowDeviceResponse response;
        try {
            response = iotDAClient.showDevice(request);
        } catch (Exception e) {
            throw new BaseException("物联网接口 - 查询设备详情，调用失败");
        }
        //属性拷贝
        DeviceDetailVo deviceVo = BeanUtil.toBean(device, DeviceDetailVo.class);
        deviceVo.setDeviceStatus(response.getStatus());
        String activeTimeStr = response.getActiveTime();
        //日期转换：把世界时间转为北京时间的LocalDateTime
        if(StringUtils.isNotEmpty(activeTimeStr)){
            LocalDateTime activeTime = OffsetDateTime.parse(activeTimeStr)
                    .atZoneSameInstant(ZoneId.of("Asia/Shanghai"))
                    .toLocalDateTime();
            deviceVo.setActiveTime(activeTime);
        }

        return deviceVo;
    }

    @Override
    public AjaxResult queryServiceProperties(String iotId) {

        ShowDeviceShadowRequest request = new ShowDeviceShadowRequest();
        request.setDeviceId(iotId);
        ShowDeviceShadowResponse response = iotDAClient.showDeviceShadow(request);
        if(response.getHttpStatusCode() != 200){
            throw new BaseException("物联网接口 - 查询设备影子，调用失败");
        }
        List<DeviceShadowData> shadow = response.getShadow();
        if(CollUtil.isEmpty(shadow)){
            return AjaxResult.success(Collections.emptyList());
        }
        //获取上报数据的reported （参考返回的json数据）
        DeviceShadowProperties reported = shadow.get(0).getReported();
        //把数据转换为JSONObject(map)，方便处理
        JSONObject jsonObject = JSONUtil.parseObj(reported.getProperties());
        //遍历数据，封装到list中
        List<Map<String,Object>>  list = new ArrayList<>();
        //事件上报时间，由世界时间转为北京时间的LocalDateTime
        String eventTimeStr = reported.getEventTime();
        LocalDateTime eventTime = OffsetDateTime.parse(eventTimeStr,
                        DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssX"))
                .atZoneSameInstant(ZoneId.of("Asia/Shanghai"))
                .toLocalDateTime();

        // k:属性标识，v:属性值
        jsonObject.forEach((k,v)->{
            Map<String,Object> map = new HashMap<>();
            map.put("functionId",k);
            map.put("value",v);
            map.put("eventTime",eventTime);
            list.add(map);
        });

        //数据返回
        return AjaxResult.success(list);
    }

    /**
     * 修改设备
     *
     * @param device 设备信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateDevice(Device device)
    {
        // 校验设备标识码（节点id）格式，避免中文等非法字符触发平台校验异常
        validateNodeId(device.getNodeId());

        // 校验本地设备是否存在
        Device exists = deviceMapper.selectById(device.getId());
        if (ObjectUtil.isEmpty(exists))
        {
            throw new ServiceException("设备不存在");
        }

        // 校验修改之后不能在同一个位置绑定同一个产品（排除自身）
        Long locationCount = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getBindingLocation, device.getBindingLocation())
                .eq(Device::getLocationType, device.getLocationType())
                .eq(Device::getPhysicalLocationType, device.getPhysicalLocationType())
                .eq(Device::getProductKey, device.getProductKey())
                .ne(Device::getId, device.getId()));
        if (locationCount > 0)
        {
            throw new ServiceException("该位置已绑定相同产品");
        }

        // 先修改平台：组装华为云物联网平台修改设备请求
        UpdateDevice updateDevice = new UpdateDevice();
        updateDevice.setDeviceName(device.getDeviceName());
        updateDevice.setDescription(device.getDeviceDescription());
        UpdateDeviceRequest request = new UpdateDeviceRequest();
        request.setDeviceId(device.getIotId());
        request.setBody(updateDevice);

        UpdateDeviceResponse response = iotDAClient.updateDevice(request);
        if (response.getHttpStatusCode() != 200)
        {
            throw new BaseException("物联网接口 - 修改设备，修改失败");
        }

        // 再修改本地：更新本地设备表
        return deviceMapper.updateById(device);
    }

    /**
     * 删除设备
     *
     * @param iotId 物联网设备ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteDevice(String iotId)
    {
        // 先删除本地：查询并删除本地设备数据
        Device device = deviceMapper.selectOne(Wrappers.<Device>lambdaQuery().eq(Device::getIotId, iotId));
        if (ObjectUtil.isEmpty(device))
        {
            throw new ServiceException("设备不存在");
        }
        int rows = deviceMapper.delete(new LambdaQueryWrapper<Device>().eq(Device::getIotId, iotId));

        // 再删除平台：调用华为云删除设备接口
        DeleteDeviceRequest request = new DeleteDeviceRequest();
        request.setDeviceId(iotId);
        DeleteDeviceResponse response = iotDAClient.deleteDevice(request);
        if (response.getHttpStatusCode() != 204)
        {
            throw new BaseException("物联网接口 - 删除设备，删除失败");
        }
        return rows;
    }

    /**
     * 校验设备标识码（节点id）格式：只能包含字母、数字、下划线、冒号、短横线，不能包含中文
     *
     * @param nodeId 设备标识码
     */
    private void validateNodeId(String nodeId)
    {
        if (StringUtils.isEmpty(nodeId))
        {
            throw new ServiceException("设备标识码不能为空");
        }
        if (!nodeId.matches("^[a-zA-Z0-9:_-]{1,64}$"))
        {
            throw new ServiceException("设备标识码只能包含字母、数字、下划线、冒号、短横线，且长度不超过64位，不能包含中文");
        }
    }

    /**
     * 新增或更新设备
     *
     * @param iotDevice 物联网平台设备
     * @param product   所属产品
     */
    private void saveOrUpdateDevice(QueryDeviceSimplify iotDevice, ProductSummary product)
    {
        Device exists = deviceMapper.selectOne(new LambdaQueryWrapper<Device>()
                .eq(Device::getIotId, iotDevice.getDeviceId())
                .last("limit 1"));
        if (exists == null)
        {
            Device device = new Device();
            device.setIotId(iotDevice.getDeviceId());
            device.setDeviceName(iotDevice.getDeviceName());
            device.setProductKey(product.getProductId());
            device.setProductName(product.getName());
            deviceMapper.insert(device);
        }
        else
        {
            exists.setDeviceName(iotDevice.getDeviceName());
            exists.setProductKey(product.getProductId());
            exists.setProductName(product.getName());
            deviceMapper.updateById(exists);
        }
    }
    /**
     * 查询产品详情
     * @param productKey
     * @return
     */
    @Override
    public AjaxResult queryProduct(String productKey) {
        //参数校验
        if(StringUtils.isEmpty(productKey)){
            throw new BaseException("请输入正确的参数");
        }
        //调用华为云物联网接口
        ShowProductRequest showProductRequest = new ShowProductRequest();
        showProductRequest.setProductId(productKey);
        ShowProductResponse response;

        try {
            response = iotDAClient.showProduct(showProductRequest);
        } catch (Exception e) {
            throw new BaseException("查询产品详情失败");
        }
        //判断是否存在服务数据
        List<ServiceCapability> serviceCapabilities = response.getServiceCapabilities();
        if(CollUtil.isEmpty(serviceCapabilities)){
            return AjaxResult.success(Collections.emptyList());
        }

        return AjaxResult.success(serviceCapabilities);
    }

}
