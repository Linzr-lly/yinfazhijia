package com.xhzb.oss.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.CreateBucketRequest;
import com.aliyun.oss.model.SetBucketLoggingRequest;
import com.xhzb.oss.properties.AliOssConfigProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class OssAliyunAutoConfig {

    @Autowired
    AliOssConfigProperties aliOssConfigProperties;

    @Bean
    public OSS ossClient(){
        log.info("-----------------开始创建OSSClient--------------------");
        OSS ossClient = new OSSClientBuilder().build(aliOssConfigProperties.getEndpoint(),
                aliOssConfigProperties.getAccessKeyId(), aliOssConfigProperties.getAccessKeySecret());
        // 本地开发环境未配置真实 OSS 凭证时，跳过启动阶段的桶校验，避免无凭证无法启动
        String ak = aliOssConfigProperties.getAccessKeyId();
        if (ak == null || ak.isBlank() || "dummy".equalsIgnoreCase(ak)) {
            log.warn("OSS 凭证未配置（dummy/空），跳过 Bucket 初始化检查，OSS 相关上传功能不可用");
            return ossClient;
        }
        try {
            //判断容器是否存在,不存在就创建
            if (!ossClient.doesBucketExist(aliOssConfigProperties.getBucketName())) {
                ossClient.createBucket(aliOssConfigProperties.getBucketName());
                CreateBucketRequest createBucketRequest = new CreateBucketRequest(aliOssConfigProperties.getBucketName());
                //设置问公共可读
                createBucketRequest.setCannedACL(CannedAccessControlList.PublicRead);
                ossClient.createBucket(createBucketRequest);
            }

            //添加客户端访问日志
            SetBucketLoggingRequest request = new SetBucketLoggingRequest(aliOssConfigProperties.getBucketName());
            // 设置存放日志文件的存储空间。
            request.setTargetBucket(aliOssConfigProperties.getBucketName());
            // 设置日志文件存放的目录。
            request.setTargetPrefix(aliOssConfigProperties.getBucketName());
            ossClient.setBucketLogging(request);
        } catch (Exception e) {
            log.warn("OSS Bucket 初始化失败（不影响本地启动）：{}", e.getMessage());
        }

        log.info("-----------------结束创建OSSClient--------------------");
        return ossClient;
    }


}
