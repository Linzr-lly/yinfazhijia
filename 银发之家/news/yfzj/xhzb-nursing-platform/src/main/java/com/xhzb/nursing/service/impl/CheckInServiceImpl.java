package com.xhzb.nursing.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xhzb.common.exception.ServiceException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.StringUtils;
import com.xhzb.nursing.domain.Bed;
import com.xhzb.nursing.domain.CheckIn;
import com.xhzb.nursing.domain.CheckInConfig;
import com.xhzb.nursing.domain.Contract;
import com.xhzb.nursing.domain.Elder;
import com.xhzb.nursing.domain.HealthAssessment;
import com.xhzb.nursing.domain.HealthAssessmentReport;
import com.xhzb.nursing.domain.dto.CheckInApplyDto;
import com.xhzb.nursing.domain.dto.CheckInConfigDto;
import com.xhzb.nursing.domain.dto.CheckInContractDto;
import com.xhzb.nursing.domain.dto.CheckInElderDto;
import com.xhzb.nursing.domain.vo.CheckInConfigVo;
import com.xhzb.nursing.domain.vo.CheckInDetailVo;
import com.xhzb.nursing.domain.vo.CheckInElderVo;
import com.xhzb.nursing.domain.vo.ElderFamilyVo;
import com.xhzb.nursing.mapper.CheckInMapper;
import com.xhzb.nursing.service.IBedService;
import com.xhzb.nursing.service.ICheckInConfigService;
import com.xhzb.nursing.service.ICheckInService;
import com.xhzb.nursing.service.IContractService;
import com.xhzb.nursing.service.IElderService;
import com.xhzb.nursing.service.IHealthAssessmentReportService;
import com.xhzb.nursing.service.IHealthAssessmentService;
import com.xhzb.nursing.util.IDCardUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 入住Service业务层处理
 *
 * @author ruoyi
 * @date 2026-11-10
 */
@Service
public class CheckInServiceImpl extends ServiceImpl<CheckInMapper, CheckIn> implements ICheckInService
{
    @Autowired
    private CheckInMapper checkInMapper;

    @Autowired
    private IElderService elderService;

    @Autowired
    private IBedService bedService;

    @Autowired
    private ICheckInConfigService checkInConfigService;

    @Autowired
    private IContractService contractService;

    @Autowired
    private IHealthAssessmentService healthAssessmentService;

    @Autowired
    private IHealthAssessmentReportService reportService;

    /**
     * 查询入住
     *
     * @param id 入住主键
     * @return 入住
     */
    @Override
    public CheckIn selectCheckInById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询入住列表
     *
     * @param checkIn 入住
     * @return 入住
     */
    @Override
    public List<CheckIn> selectCheckInList(CheckIn checkIn)
    {
        return checkInMapper.selectCheckInList(checkIn);
    }

    /**
     * 新增入住
     *
     * @param checkIn 入住
     * @return 结果
     */
    @Override
    public int insertCheckIn(CheckIn checkIn)
    {
        return save(checkIn)? 1 : 0;
    }

    /**
     * 修改入住
     *
     * @param checkIn 入住
     * @return 结果
     */
    @Override
    public int updateCheckIn(CheckIn checkIn)
    {
        return updateById(checkIn)? 1 : 0;
    }

    /**
     * 批量删除入住
     *
     * @param ids 需要删除的入住主键
     * @return 结果
     */
    @Override
    public int deleteCheckInByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids))? 1 : 0;
    }

    /**
     * 删除入住信息
     *
     * @param id 入住主键
     * @return 结果
     */
    @Override
    public int deleteCheckInById(Long id)
    {
        return removeById(id)? 1 : 0;
    }

    /**
     * 申请入住（10步业务逻辑）
     *
     * @param dto 申请入住请求模型
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void applyCheckIn(CheckInApplyDto dto)
    {
        CheckInElderDto elderDto = dto.getCheckInElderDto();
        CheckInConfigDto configDto = dto.getCheckInConfigDto();
        CheckInContractDto contractDto = dto.getCheckInContractDto();

        // 1. 判断评估是否完成，未完成不能入住
        HealthAssessment assessment = healthAssessmentService.getById(dto.getHealthAssessmentId());
        if (assessment == null)
        {
            throw new ServiceException("评估信息不存在");
        }
        if (assessment.getEvaluationProgress() == null || assessment.getEvaluationProgress() != 1)
        {
            throw new ServiceException("未完成评估不能入住");
        }

        // 2. 校验老人是否已入住（基于 check_in 表）
        Long checkInCount = this.lambdaQuery()
                .eq(CheckIn::getIdCardNo, elderDto.getIdCardNo())
                .eq(CheckIn::getStatus, 0)
                .count();
        if (checkInCount != null && checkInCount > 0)
        {
            throw new ServiceException("老人已入住");
        }

        // 3. 判断床位是否已入住（基于 bed 表）
        Bed bed = bedService.getById(configDto.getBedId());
        if (bed == null)
        {
            throw new ServiceException("床位不存在");
        }
        if (bed.getBedStatus() != null && bed.getBedStatus() == 1)
        {
            throw new ServiceException("有其他老人已入住");
        }

        // 4. 更新床位状态为已入住
        Bed updateBed = new Bed();
        updateBed.setId(bed.getId());
        updateBed.setBedStatus(1);
        bedService.updateById(updateBed);

        // 5. 新增或更新老人（老人可能已存在需更新）
        Elder elder = elderService.lambdaQuery().eq(Elder::getIdCardNo, elderDto.getIdCardNo()).one();
        if (elder == null)
        {
            elder = new Elder();
        }
        elder.setName(elderDto.getName());
        elder.setIdCardNo(elderDto.getIdCardNo());
        elder.setBirthday(elderDto.getBirthday());
        elder.setSex(elderDto.getSex() == null ? null : elderDto.getSex().longValue());
        elder.setPhone(elderDto.getPhone());
        elder.setAddress(elderDto.getAddress());
        elder.setImage(elderDto.getImage());
        elder.setIdCardNationalEmblemImg(elderDto.getIdCardNationalEmblemImg());
        elder.setIdCardPortraitImg(elderDto.getIdCardPortraitImg());
        elder.setNation(elderDto.getNation());
        elder.setEducationLevel(elderDto.getEducationLevel());
        elder.setSocialSecurityCard(elderDto.getSocialSecurityCard());
        elder.setLivingSituation(elderDto.getLivingSituation());
        elder.setReligiousBelief(elderDto.getReligiousBelief());
        elder.setEconomicSource(elderDto.getEconomicSource());
        elder.setMaritalStatus(elderDto.getMaritalStatus());
        elder.setMedicalPaymentMethod(elderDto.getMedicalPaymentMethod());
        elder.setCoreSuggestion(elderDto.getCoreSuggestion());
        elder.setBedId(bed.getId());
        elder.setBedNumber(bed.getBedNumber());
        elder.setStatus(1);
        elderService.saveOrUpdate(elder);

        // 6. 新增签约合同
        Contract contract = new Contract();
        contract.setElderId(elder.getId());
        contract.setContractName(contractDto.getContractName());
        contract.setContractNumber(this.generateContractNumber());
        contract.setAgreementPath(contractDto.getAgreementPath());
        contract.setThirdPartyPhone(contractDto.getThirdPartyPhone());
        contract.setThirdPartyName(contractDto.getThirdPartyName());
        contract.setElderName(elder.getName());
        contract.setStartDate(configDto.getStartDate() == null ? null : DateUtils.toDate(configDto.getStartDate()));
        contract.setEndDate(configDto.getEndDate() == null ? null : DateUtils.toDate(configDto.getEndDate()));
        contract.setSignDate(contractDto.getSignDate() == null ? null : DateUtils.toDate(contractDto.getSignDate()));
        contract.setSortOrder(0L);
        // 根据签约日期判断合同状态：<=当前时间=已生效(1)，否则未生效(0)
        Date signDate = contract.getSignDate();
        contract.setStatus(signDate != null && signDate.compareTo(new Date()) <= 0 ? 1 : 0);
        contractService.save(contract);

        // 7. 新增入住（家属信息转 JSON 保存到 Remark 字段）
        CheckIn checkIn = new CheckIn();
        checkIn.setElderName(elder.getName());
        checkIn.setElderId(elder.getId());
        checkIn.setIdCardNo(elder.getIdCardNo());
        checkIn.setStartDate(configDto.getStartDate());
        checkIn.setEndDate(configDto.getEndDate());
        checkIn.setNursingLevelName(configDto.getNursingLevelName());
        checkIn.setBedNumber(bed.getBedNumber());
        checkIn.setStatus(0);
        checkIn.setSortOrder(0L);
        checkIn.setRemark(dto.getElderFamilyDtoList() == null ? null : JSONUtil.toJsonStr(dto.getElderFamilyDtoList()));
        this.save(checkIn);

        // 8. 新增入住配置
        CheckInConfig checkInConfig = new CheckInConfig();
        checkInConfig.setCheckInId(checkIn.getId());
        checkInConfig.setNursingLevelId(configDto.getNursingLevelId());
        checkInConfig.setNursingLevelName(configDto.getNursingLevelName());
        checkInConfig.setFeeStartDate(configDto.getFeeStartDate());
        checkInConfig.setFeeEndDate(configDto.getFeeEndDate());
        // 费用类字段数据库为 NOT NULL 且无默认值，前端未传时统一按 0 处理
        checkInConfig.setDeposit(defaultZero(configDto.getDeposit()));
        checkInConfig.setNursingFee(defaultZero(configDto.getNursingFee()));
        checkInConfig.setBedFee(defaultZero(configDto.getBedFee()));
        checkInConfig.setInsurancePayment(defaultZero(configDto.getInsurancePayment()));
        checkInConfig.setGovernmentSubsidy(defaultZero(configDto.getGovernmentSubsidy()));
        checkInConfig.setOtherFees(defaultZero(configDto.getOtherFees()));
        checkInConfig.setSortOrder(0L);
        checkInConfigService.save(checkInConfig);

        // 9. 修改入住评估表并做老人关联
        HealthAssessment updateAssessment = new HealthAssessment();
        updateAssessment.setId(dto.getHealthAssessmentId());
        updateAssessment.setCheckInStatus(1);
        updateAssessment.setElderId(elder.getId());
        healthAssessmentService.updateById(updateAssessment);

        // 10. 修改入住评估结果表为已入住
        reportService.lambdaUpdate()
                .eq(HealthAssessmentReport::getHealthAssessmentId, dto.getHealthAssessmentId().toString())
                .set(HealthAssessmentReport::getCheckInStatus, 1)
                .update();
    }

    /**
     * 金额为空时返回 0，避免 NOT NULL 字段插入失败
     *
     * @param value 金额
     * @return 非空金额
     */
    private BigDecimal defaultZero(BigDecimal value)
    {
        return value == null ? BigDecimal.ZERO : value;
    }

    /**
     * 生成合同编号：HT + yyyyMMddHHmmss + 4位递增序号
     *
     * @return 合同编号
     */
    private String generateContractNumber()
    {
        // 前缀 = HT + 当前时间（yyyyMMddHHmmss）
        String prefix = "HT" + DateUtils.dateTimeNow("yyyyMMddHHmmss");
        // 查询当天已生成的合同数量，序号在此基础上 +1
        Long count = contractService.lambdaQuery()
                .likeRight(Contract::getContractNumber, prefix)
                .count();
        return prefix + String.format("%04d", (count == null ? 0L : count) + 1);
    }

    /**
     * 查询入住详情
     *
     * @param id 入住主键
     * @return 入住详情
     */
    @Override
    public CheckInDetailVo getCheckInDetail(Long id)
    {
        // 1. 查询入住记录
        CheckIn checkIn = this.getById(id);
        if (checkIn == null)
        {
            throw new ServiceException("入住信息不存在");
        }

        CheckInDetailVo vo = new CheckInDetailVo();

        // 2. 组装老人信息
        CheckInElderVo elderVo = new CheckInElderVo();
        Elder elder = elderService.getById(checkIn.getElderId());
        if (elder != null)
        {
            elderVo.setId(elder.getId());
            elderVo.setName(elder.getName());
            elderVo.setIdCardNo(elder.getIdCardNo());
            elderVo.setBirthday(elder.getBirthday());
            elderVo.setSex(elder.getSex() == null ? null : elder.getSex().intValue());
            elderVo.setPhone(elder.getPhone());
            elderVo.setAddress(elder.getAddress());
            elderVo.setImage(elder.getImage());
            elderVo.setIdCardNationalEmblemImg(elder.getIdCardNationalEmblemImg());
            elderVo.setIdCardPortraitImg(elder.getIdCardPortraitImg());
            elderVo.setNation(elder.getNation());
            elderVo.setEducationLevel(elder.getEducationLevel());
            elderVo.setSocialSecurityCard(elder.getSocialSecurityCard());
            elderVo.setLivingSituation(elder.getLivingSituation());
            elderVo.setReligiousBelief(elder.getReligiousBelief());
            elderVo.setEconomicSource(elder.getEconomicSource());
            elderVo.setMaritalStatus(elder.getMaritalStatus());
            elderVo.setMedicalPaymentMethod(elder.getMedicalPaymentMethod());
            elderVo.setCoreSuggestion(elder.getCoreSuggestion());
            // 年龄根据身份证号计算
            elderVo.setAge(this.getAgeByIdCard(elder.getIdCardNo()));
        }
        vo.setCheckInElderVo(elderVo);

        // 3. 组装家属信息（从入住记录 remark 字段解析 JSON）
        List<ElderFamilyVo> familyList = new ArrayList<>();
        if (StringUtils.isNotEmpty(checkIn.getRemark()))
        {
            familyList = JSONUtil.toList(checkIn.getRemark(), ElderFamilyVo.class);
        }
        vo.setElderFamilyVoList(familyList);

        // 4. 组装入住配置
        CheckInConfig config = checkInConfigService.lambdaQuery()
                .eq(CheckInConfig::getCheckInId, checkIn.getId())
                .one();
        CheckInConfigVo configVo = new CheckInConfigVo();
        if (config != null)
        {
            BeanUtil.copyProperties(config, configVo);
        }
        // 入住开始/结束时间、床位编号从入住记录补充
        configVo.setStartDate(checkIn.getStartDate());
        configVo.setEndDate(checkIn.getEndDate());
        configVo.setBedNumber(checkIn.getBedNumber());
        vo.setCheckInConfigVo(configVo);

        // 5. 组装合同（按老人查询最新一条合同）
        Contract contract = contractService.lambdaQuery()
                .eq(Contract::getElderId, checkIn.getElderId())
                .orderByDesc(Contract::getId)
                .last("limit 1")
                .one();
        vo.setContract(contract);

        return vo;
    }

    /**
     * 根据身份证号计算年龄（身份证号非法时返回 null）
     *
     * @param idCardNo 身份证号
     * @return 年龄
     */
    private Integer getAgeByIdCard(String idCardNo)
    {
        if (StringUtils.isNotEmpty(idCardNo) && idCardNo.length() == 18)
        {
            try
            {
                return IDCardUtils.getAgeByIdCard(idCardNo);
            }
            catch (Exception e)
            {
                return null;
            }
        }
        return null;
    }
}
