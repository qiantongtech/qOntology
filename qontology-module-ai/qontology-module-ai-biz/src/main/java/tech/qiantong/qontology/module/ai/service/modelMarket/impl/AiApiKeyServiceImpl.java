/*
 * This file is part of qOntology.
 *
 * Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qOntology logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qontology.cn/business/policy.html
 */

package tech.qiantong.qontology.module.ai.service.modelMarket.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tech.qiantong.qontology.core.domain.entity.SysDictData;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.DictUtils;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.ai.controller.admin.modelMarket.vo.AiApiKeyPageReqVO;
import tech.qiantong.qontology.module.ai.controller.admin.modelMarket.vo.AiApiKeySaveReqVO;
import tech.qiantong.qontology.module.ai.dal.dataobject.modelMarket.AiApiKeyDO;
import tech.qiantong.qontology.module.ai.dal.enums.AiPlatformEnum;
import tech.qiantong.qontology.module.ai.dal.enums.ApiKeyStatus;
import tech.qiantong.qontology.module.ai.dal.mapper.modelMarket.AiApiKeyMapper;
import tech.qiantong.qontology.module.ai.service.modelMarket.IAiApiKeyService;
import tech.qiantong.qontology.mybatis.core.util.MyBatisUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * API秘钥Service业务层处理
 *
 * @author qontology
 * @date 2025-12-23
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class AiApiKeyServiceImpl extends ServiceImpl<AiApiKeyMapper, AiApiKeyDO> implements IAiApiKeyService {

    @Resource
    private AiApiKeyMapper aiApiKeyMapper;

    /** 按提供方生成市场卡片，先应用全部筛选，再分页，确保总数与卡片状态一致。 */
    @Override
    public PageResult<AiApiKeyPageReqVO> getAiApiKeyPage(AiApiKeyPageReqVO pageReqVO) {
        List<SysDictData> platformDictList = DictUtils.getDictCache("ai_model_platform");
        if (CollUtil.isEmpty(platformDictList)) {
            return new PageResult<>(Collections.emptyList(), 0L);
        }

        // 一次查询所有可用提供方的密钥，只用于判断是否已配置，未配置提供方也需要展示。
        List<String> platforms = platformDictList.stream().map(SysDictData::getDictValue).toList();
        Set<String> configuredPlatforms = super.list(Wrappers.<AiApiKeyDO>lambdaQuery()
                        .in(AiApiKeyDO::getPlatform, platforms)).stream()
                .map(AiApiKeyDO::getPlatform).collect(Collectors.toSet());
        List<AiApiKeyPageReqVO> resultList = new ArrayList<>();
        String keyword = StrUtil.trimToEmpty(pageReqVO.getName());
        for (SysDictData item : platformDictList) {
            AiPlatformEnum platform = AiPlatformEnum.validatePlatform(item.getDictValue());
            // 名称同时匹配中文展示名与平台编码，支持“通义”和 DeepSeek 等输入。
            if (StrUtil.isNotBlank(keyword)
                    && !StrUtil.containsIgnoreCase(platform.getName(), keyword)
                    && !StrUtil.containsIgnoreCase(platform.getPlatform(), keyword)) {
                continue;
            }
            if (StrUtil.isNotBlank(pageReqVO.getPlatform())
                    && !platform.getPlatform().equalsIgnoreCase(pageReqVO.getPlatform())) {
                continue;
            }
            // 能力按完整标签值匹配，并在分页前过滤，保证总数与组合筛选结果一致。
            if (StrUtil.isNotBlank(pageReqVO.getPlatformTag())
                    && !Arrays.asList(platform.getPlatformTag().split(",")).contains(pageReqVO.getPlatformTag())) {
                continue;
            }
            Integer status = configuredPlatforms.contains(platform.getPlatform())
                    ? ApiKeyStatus.CONFIG.getCode() : ApiKeyStatus.NOT_CONFIG.getCode();
            // 0 是有效的“未配置”条件，不能以真值判断忽略该筛选。
            if (pageReqVO.getStatus() != null && !pageReqVO.getStatus().equals(status)) {
                continue;
            }
            AiApiKeyPageReqVO vo = new AiApiKeyPageReqVO();
            vo.setName(platform.getName());
            vo.setPlatform(platform.getPlatform());
            vo.setPlatformTag(platform.getPlatformTag());
            vo.setDescription(platform.getDescription());
            vo.setStatus(status);
            resultList.add(vo);
        }

        // 空结果或超出末页时返回空列表，避免原先 subList 起止位置错误导致查询异常。
        long total = resultList.size();
        int pageNum = Math.max(1, pageReqVO.getPageNum());
        int pageSize = pageReqVO.getPageSize();
        if (pageSize == -1) {
            return new PageResult<>(resultList, total);
        }
        pageSize = Math.max(1, pageSize);
        int fromIndex = (int) Math.min((long) (pageNum - 1) * pageSize, total);
        int toIndex = (int) Math.min((long) fromIndex + pageSize, total);
        return new PageResult<>(resultList.subList(fromIndex, toIndex), total);
    }

    /**
     * 查询接口只返回首尾片段，中间字符使用星号遮挡。
     *
     * @param apiKeyDO do 对象
     */
    private void maskApiKey(AiApiKeyDO apiKeyDO) {
        apiKeyDO.setApiKey(maskValue(apiKeyDO.getApiKey()));
    }

    private String maskValue(String apiKey) {
        if (StrUtil.isBlank(apiKey)) return apiKey;
        if (apiKey.length() <= 8) return "********************";
        int visible = apiKey.length() > 16 ? 8 : 4;
        return apiKey.substring(0, visible) + "********************"
                + apiKey.substring(apiKey.length() - visible);
    }

    @Override
    public int updateAiApiKey(AiApiKeySaveReqVO updateReqVO) {
        // 更新API秘钥
        AiApiKeyDO updateObj = BeanUtils.toBean(updateReqVO, AiApiKeyDO.class);
        AiApiKeyDO existing = updateReqVO.getId() == null ? null : aiApiKeyMapper.selectById(updateReqVO.getId());
        if (existing != null && Objects.equals(maskValue(existing.getApiKey()), updateObj.getApiKey())) {
            // 回传的脱敏值表示密钥未修改。
            updateObj.setApiKey(null);
        }
        updateObj.setStatus(ApiKeyStatus.CONFIG.getCode());
        // 需要进行验证，验证不成功的话，配置失败
        return aiApiKeyMapper.updateById(updateObj);
    }

    @Override
    public AiApiKeyDO getAiApiKeyById(Long id) {
        AiApiKeyDO aiApiKeyDO = aiApiKeyMapper.selectById(id);
        if (aiApiKeyDO != null) this.maskApiKey(aiApiKeyDO);
        return aiApiKeyDO;
    }

    /**
     * 移除 api 密钥
     *
     * @param id id
     * @return 操作是否成功
     */
    @Override
    public Boolean removeKey(Long id) {
        LambdaUpdateWrapper<AiApiKeyDO> updateWrapper = Wrappers.<AiApiKeyDO>lambdaUpdate()
                .eq(AiApiKeyDO::getId, id);
        return aiApiKeyMapper.delete(updateWrapper) > 0;
    }

    /**
     * 根据平台查询 api 密钥
     *
     * @param platform 平台
     * @return 该平台下的密钥信息
     */
    @Override
    public List<AiApiKeyDO> listByPlatform(String platform) {
        LambdaQueryWrapper<AiApiKeyDO> queryWrapper = Wrappers.<AiApiKeyDO>lambdaQuery()
                .eq(AiApiKeyDO::getPlatform, platform);
        List<AiApiKeyDO> list = super.list(queryWrapper);
        list.forEach(this::maskApiKey);
        return list;
    }

    /**
     * 查询平台基本信息
     *
     * @param platform 平台名
     * @return 平台基本信息
     */
    @Override
    public AiApiKeyDO queryByPlatform(String platform) {
        AiPlatformEnum platformEnum = AiPlatformEnum.validatePlatform(platform);
        AiApiKeyDO result = new AiApiKeyDO();
        result.setName(platformEnum.getName());
        result.setPlatform(platformEnum.getPlatform());
        result.setPlatformTag(platformEnum.getPlatformTag());
        result.setDescription(platformEnum.getDescription());
        return result;
    }

    /**
     * 新增 api 密钥
     *
     * @param aiApiKey apiKey
     * @return 新增是否成功
     */
    @Override
    public Boolean saveAiApiKey(AiApiKeySaveReqVO aiApiKey) {
        AiApiKeyDO aiApiKeyDO = BeanUtils.toBean(aiApiKey, AiApiKeyDO.class);
        aiApiKeyDO.setStatus(ApiKeyStatus.CONFIG.getCode());
        aiApiKeyDO.setDeployType("2");
        return super.save(aiApiKeyDO);
    }

    /**
     * 查询我的模型分页
     *
     * @param aiApiKey 查询字段
     * @return 分页数据
     */
    @Override
    public PageResult<AiApiKeyPageReqVO> queryMyModelPage(AiApiKeyPageReqVO aiApiKey) {
        // 卡片展示的是提供方，名称和能力按平台枚举匹配，避免误查用户自定义的密钥名称。
        String keyword = StrUtil.trimToEmpty(aiApiKey.getName());
        List<String> platforms = Arrays.stream(AiPlatformEnum.values())
                .filter(platform -> StrUtil.isBlank(keyword)
                        || StrUtil.containsIgnoreCase(platform.getName(), keyword)
                        || StrUtil.containsIgnoreCase(platform.getPlatform(), keyword))
                .filter(platform -> StrUtil.isBlank(aiApiKey.getPlatform())
                        || platform.getPlatform().equalsIgnoreCase(aiApiKey.getPlatform()))
                .filter(platform -> StrUtil.isBlank(aiApiKey.getPlatformTag())
                        || Arrays.asList(platform.getPlatformTag().split(",")).contains(aiApiKey.getPlatformTag()))
                .map(AiPlatformEnum::getPlatform).toList();
        // 没有匹配平台时直接返回，不生成空 IN 条件，也不回退到未筛选结果。
        if (platforms.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0L);
        }
        Page<AiApiKeyPageReqVO> page = MyBatisUtils.buildPage(aiApiKey);
        Page<AiApiKeyPageReqVO> resultPage = baseMapper.selectPage(page, aiApiKey, platforms);
        resultPage.getRecords().forEach(item -> {
            AiPlatformEnum aiPlatformEnum = AiPlatformEnum.validatePlatform(item.getPlatform());
            item.setStatus(ApiKeyStatus.CONFIG.getCode());
            item.setName(aiPlatformEnum.getName());
            item.setPlatform(aiPlatformEnum.getPlatform());
            item.setPlatformTag(aiPlatformEnum.getPlatformTag());
            item.setDescription(aiPlatformEnum.getDescription());
        });
        return new PageResult<>(resultPage.getRecords(), resultPage.getTotal());
    }

    /**
     * 批量提交 apiKey
     *
     * @param platform    平台
     * @param keyList     密钥列表
     * @param workSpaceId 工作空间id
     * @return 操作是否成功
     */
    @Override
    public Boolean submitBatch(String platform, List<AiApiKeySaveReqVO> keyList, Long workSpaceId) {
        // 首先根据平台查询出该平台下的密钥
        LambdaQueryWrapper<AiApiKeyDO> queryWrapper = Wrappers.<AiApiKeyDO>lambdaQuery()
                .eq(AiApiKeyDO::getPlatform, platform);
        List<AiApiKeyDO> sqlDOList = aiApiKeyMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(sqlDOList)) {
            // 全部新增
            List<AiApiKeyDO> apiKeyDOList = keyList.stream()
                    .peek(item -> {
                        item.setWorkspaceId(workSpaceId);
                        item.setStatus(ApiKeyStatus.CONFIG.getCode());
                    })
                    .map(item -> BeanUtils.toBean(item, AiApiKeyDO.class)).toList();
            return super.saveBatch(apiKeyDOList);
        }
        if (CollUtil.isEmpty(keyList)) {
            // 全部删除
            LambdaUpdateWrapper<AiApiKeyDO> wrapper = Wrappers.<AiApiKeyDO>lambdaUpdate()
                    .eq(AiApiKeyDO::getPlatform, platform);
            return super.remove(wrapper);
        }
        Map<Long, AiApiKeyDO> sqlDOMap = sqlDOList.stream()
                .collect(Collectors.toMap(AiApiKeyDO::getId, Function.identity(), (a, b) -> a));
        List<AiApiKeyDO> saveList = new ArrayList<>();
        List<AiApiKeyDO> updateList = new ArrayList<>();

        for (AiApiKeySaveReqVO vo : keyList) {
            if (StrUtil.isEmpty(vo.getName()) && StrUtil.isEmpty(vo.getApiKey()) && StrUtil.isEmpty(vo.getUrl())) {
                continue;
            }
            if (Objects.isNull(vo.getId())) {
                // 获取需要新增的
                AiApiKeyDO keyDO = BeanUtils.toBean(vo, AiApiKeyDO.class);
                keyDO.setWorkspaceId(workSpaceId);
                keyDO.setStatus(ApiKeyStatus.CONFIG.getCode());
                saveList.add(keyDO);
                continue;
            }
            AiApiKeyDO sqlDO = sqlDOMap.get(vo.getId());
            sqlDOMap.remove(vo.getId());
            if (Objects.isNull(sqlDO)) {
                continue;
            }
            if ((Objects.equals(maskValue(sqlDO.getApiKey()), vo.getApiKey())
                    || Objects.equals(sqlDO.getApiKey(), vo.getApiKey()))
                    && Objects.equals(sqlDO.getName(), vo.getName())
                    && Objects.equals(sqlDO.getUrl(), vo.getUrl())) {
                continue;
            }
            // 需要修改的
            AiApiKeyDO keyDO = BeanUtils.toBean(vo, AiApiKeyDO.class);
            if (Objects.equals(maskValue(sqlDO.getApiKey()), vo.getApiKey())) {
                keyDO.setApiKey(sqlDO.getApiKey());
            }
            keyDO.setStatus(ApiKeyStatus.CONFIG.getCode());
            updateList.add(keyDO);
        }
        if (CollUtil.isNotEmpty(sqlDOMap)) {
            super.removeByIds(sqlDOMap.keySet());
        }
        if (CollUtil.isNotEmpty(saveList)) {
            super.saveBatch(saveList);
        }
        if (CollUtil.isNotEmpty(updateList)) {
            super.updateBatchById(updateList);
        }
        return true;
    }
}
