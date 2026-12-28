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

package tech.qiantong.qontology.module.app.service.appUnstructTask.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import tech.qiantong.qontology.module.app.service.ExtractionTaskNotifier;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.exception.TikaException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qontology.ai.core.exception.AiException;
import tech.qiantong.qontology.common.exception.ServiceException;
import tech.qiantong.qontology.common.utils.FileReader;
import tech.qiantong.qontology.common.utils.StringUtils;
import tech.qiantong.qontology.core.domain.AjaxResult;
import tech.qiantong.qontology.core.page.PageResult;
import tech.qiantong.qontology.core.utils.object.BeanUtils;
import tech.qiantong.qontology.module.app.controller.admin.appUnstructTask.vo.AppUnstructTaskPageReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appUnstructTask.vo.AppUnstructTaskRespVO;
import tech.qiantong.qontology.module.app.controller.admin.appUnstructTask.vo.AppUnstructTaskSaveReqVO;
import tech.qiantong.qontology.module.app.controller.admin.appUnstructTaskDocRel.vo.AppUnstructTaskDocRelSaveReqVO;
import tech.qiantong.qontology.module.app.dal.dataobject.appUnstructTask.AppUnstructTaskDO;
import tech.qiantong.qontology.module.app.dal.dataobject.appUnstructTaskDocRel.AppUnstructTaskDocRelDO;
import tech.qiantong.qontology.module.app.dal.dataobject.appUnstructTaskText.AppUnstructTaskTextDO;
import tech.qiantong.qontology.module.app.dal.mapper.appUnstructTask.AppUnstructTaskMapper;
import tech.qiantong.qontology.module.app.extEnum.AppLogStatusEnum;
import tech.qiantong.qontology.module.app.extEnum.AppReleaseStatus;
import tech.qiantong.qontology.module.app.extEnum.AppTaskStatus;
import tech.qiantong.qontology.module.app.extEnum.AppTaskTypeEnum;
import tech.qiantong.qontology.module.app.service.appTaskLog.IAppTaskLogService;
import tech.qiantong.qontology.module.app.service.appUnstructTask.IAppUnstructTaskService;
import tech.qiantong.qontology.module.app.service.appUnstructTaskDocRel.IAppUnstructTaskDocRelService;
import tech.qiantong.qontology.module.app.service.appUnstructTaskText.IAppUnstructTaskTextService;
import tech.qiantong.qontology.module.app.service.extraction.AppExtractionModelService;
import tech.qiantong.qontology.module.app.service.extraction.ExtractionTypeColors;
import tech.qiantong.qontology.module.app.service.neo4j.AppNeo4jService;
import tech.qiantong.qontology.module.basic.api.dto.file.BasicFileRespDTO;
import tech.qiantong.qontology.module.basic.api.service.file.IBasicFileApiService;
import tech.qiantong.qontology.redis.service.IRedisService;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * 非结构化抽取任务Service业务层处理
 *
 * @author qOntology
 * @date 2026-10-20
 */
@Slf4j
@Service
public class AppUnstructTaskServiceImpl extends ServiceImpl<AppUnstructTaskMapper, AppUnstructTaskDO>
        implements IAppUnstructTaskService {
    private static final String QUEUE_KEY = "app_unstruck";

    @Resource
    private ExtractionTaskNotifier taskNotifier;

    @Resource
    private AppUnstructTaskMapper appUnstructTaskMapper;
    @Resource
    private IAppUnstructTaskDocRelService appUnstructTaskDocRelService;
    @Resource
    private IAppUnstructTaskTextService appUnstructTaskTextService;
    @Resource
    private IAppTaskLogService appTaskLogService;
    @Resource
    private IBasicFileApiService basicFileApiService;
    @Resource
    private AppNeo4jService appNeo4jService;
    @Resource
    private IRedisService redisService;
    @Resource
    private AppExtractionModelService extractionModelService;

    @Value("${dromara.x-file-storage.local-plus[0].storage-path:}")
    private String storagePath;

    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "app-unstruct-task-thread");
        thread.setDaemon(true);
        return thread;
    });

    /**
     * 执行任务抽取，先放入Redis队列中
     *
     * @param createReqVO 抽取任务
     * @return 入队结果
     */
    @Override
    public AjaxResult executeExtraction(AppUnstructTaskSaveReqVO createReqVO) {
        Long taskId = createReqVO.getId();
        AppUnstructTaskDO unstructTaskDO = requireTask(taskId);
        if (AppReleaseStatus.PUBLISHED.getStatus().equals(unstructTaskDO.getPublishStatus())) {
            throw new ServiceException("已发布状态不能重新执行抽取");
        }
        if (AppTaskStatus.INPROGRESS.getValue().equals(unstructTaskDO.getStatus())) {
            throw new ServiceException("执行中不能重新执行抽取");
        }
        if (AppTaskStatus.QUEUE.getValue().equals(unstructTaskDO.getStatus())) {
            throw new ServiceException("队列中不能重新执行抽取");
        }
        if (appUnstructTaskDocRelService.findByTaskId(taskId).isEmpty()) {
            return AjaxResult.error("当前任务没有关联需要抽取的文件");
        }

        taskNotifier.captureOperator(unstructTaskDO);
        unstructTaskDO.setStatus(AppTaskStatus.QUEUE.getValue());
        appUnstructTaskMapper.updateAppUnstructTask(unstructTaskDO);
        taskNotifier.send(unstructTaskDO, AppTaskStatus.QUEUE, null);
        try {
            redisService.leftPush(QUEUE_KEY, String.valueOf(taskId));
        } catch (RuntimeException ex) {
            log.error("抽取任务入队失败，taskId={}", unstructTaskDO.getId(), ex);
            unstructTaskDO.setStatus(AppTaskStatus.ERROR.getValue());
            appUnstructTaskMapper.updateAppUnstructTask(unstructTaskDO);
            taskNotifier.send(unstructTaskDO, AppTaskStatus.ERROR, "加入执行队列失败");
            return AjaxResult.error("加入执行队列失败");
        }
        CompletableFuture.runAsync(this::consumeQueue, executor);
        return AjaxResult.success("操作成功，已放入队列中，当前队列排队数：" + redisService.getListSize(QUEUE_KEY));
    }

    /**
     * 消费队列中的非结构化抽取任务
     */
    @Override
    public void consumeQueue() {
        while (true) {
            String taskId = redisService.leftPop(QUEUE_KEY);
            if (StringUtils.isBlank(taskId)) {
                log.info("队列中没有等待抽取的任务");
                return;
            }
            executeTask(Long.valueOf(taskId));
        }
    }

    /** 获得非结构化抽取任务分页列表。 */
    @Override
    public PageResult<AppUnstructTaskDO> getAppUnstructTaskPage(AppUnstructTaskPageReqVO pageReqVO) {
        return appUnstructTaskMapper.selectPage(pageReqVO);
    }

    /** 创建非结构化抽取任务并保存文件关联。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAppUnstructTask(AppUnstructTaskSaveReqVO createReqVO) {
        AppUnstructTaskDO unstructTaskDO = BeanUtils.toBean(createReqVO, AppUnstructTaskDO.class);
        unstructTaskDO.setStatus(AppTaskStatus.UNEXECUTED.getValue());
        unstructTaskDO.setPublishStatus(AppReleaseStatus.UNPUBLISHED.getStatus());
        unstructTaskDO.setValidFlag(true);
        unstructTaskDO.setDelFlag(false);
        appUnstructTaskMapper.insert(unstructTaskDO);
        saveUnstructDocRel(createReqVO, unstructTaskDO.getId(), getDocIds(createReqVO));
        return unstructTaskDO.getId();
    }

    /** 更新非结构化抽取任务并重建文件关联。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateAppUnstructTask(AppUnstructTaskSaveReqVO updateReqVO) {
        requireTask(updateReqVO.getId());
        AppUnstructTaskDO updateObj = BeanUtils.toBean(updateReqVO, AppUnstructTaskDO.class);
        updateObj.setStatus(AppTaskStatus.UNEXECUTED.getValue());
        appUnstructTaskDocRelService.deletePhysicallyByTaskId(updateReqVO.getId());
        saveUnstructDocRel(updateReqVO, updateReqVO.getId(), getDocIds(updateReqVO));
        return appUnstructTaskMapper.updateById(updateObj);
    }

    /** 删除非结构化抽取任务及其关联数据。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int removeAppUnstructTask(Collection<Long> idList) {
        for (Long taskId : idList) {
            appUnstructTaskDocRelService.removeByTaskId(taskId);
            appUnstructTaskTextService.removeByTaskId(taskId);
            appNeo4jService.deleteUnstructExtraction(taskId);
        }
        return appUnstructTaskMapper.deleteByIds(idList);
    }

    /** 获得非结构化抽取任务详情。 */
    @Override
    public AppUnstructTaskDO getAppUnstructTaskById(Long id) {
        return appUnstructTaskMapper.selectById(id);
    }

    /** 导入非结构化抽取任务数据。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importAppUnstructTask(List<AppUnstructTaskRespVO> importExcelList,
                                        boolean isUpdateSupport, String operName) {
        if (importExcelList == null || importExcelList.isEmpty()) {
            throw new ServiceException("导入数据不能为空！");
        }
        int successNum = 0;
        for (AppUnstructTaskRespVO respVO : importExcelList) {
            AppUnstructTaskDO taskDO = BeanUtils.toBean(respVO, AppUnstructTaskDO.class);
            AppUnstructTaskDO existing = respVO.getId() == null
                    ? null : appUnstructTaskMapper.selectById(respVO.getId());
            if (existing != null) {
                if (!isUpdateSupport) {
                    throw new ServiceException("数据已存在，ID为 " + respVO.getId());
                }
                taskDO.setUpdateBy(operName);
                appUnstructTaskMapper.updateById(taskDO);
            } else {
                taskDO.setCreateBy(operName);
                appUnstructTaskMapper.insert(taskDO);
            }
            successNum++;
        }
        return "恭喜您，数据已全部导入成功！共 " + successNum + " 条。";
    }

    /** 发布非结构化抽取任务并同步发布 Neo4j 图谱数据。 */
    @Override
    public AjaxResult releaseByTaskId(AppUnstructTaskDO taskDO) {
        appNeo4jService.releaseUnstructExtraction(taskDO.getId());
        taskDO.setPublishStatus(AppReleaseStatus.PUBLISHED.getStatus());
        taskDO.setPublishTime(new Date());
        appUnstructTaskMapper.updateById(taskDO);
        return AjaxResult.success();
    }

    /** 取消发布非结构化抽取任务并同步取消发布 Neo4j 图谱数据。 */
    @Override
    public AjaxResult cancelReleaseByTaskId(AppUnstructTaskDO taskDO) {
        appNeo4jService.cancelReleaseUnstructExtraction(taskDO.getId());
        taskDO.setPublishStatus(AppReleaseStatus.UNPUBLISHED.getStatus());
        appUnstructTaskMapper.updateById(taskDO);
        appUnstructTaskMapper.clearPublishInfo(taskDO.getId());
        return AjaxResult.success();
    }

    /** 执行单个非结构化抽取任务并维护通用抽取日志。 */
    private void executeTask(Long taskId) {
        AppUnstructTaskDO unstructTaskDO = requireTask(taskId);
        Long logId = appTaskLogService.startInvoke(
                unstructTaskDO.getWorkspaceId(), taskId, unstructTaskDO.getName(), AppTaskTypeEnum.UNSTRUCTURED,
                unstructTaskDO.getCreateBy(), unstructTaskDO.getCreatorId());
        long startedAt = System.currentTimeMillis();
        try {
            unstructTaskDO.setStatus(AppTaskStatus.INPROGRESS.getValue());
            appUnstructTaskMapper.updateAppUnstructTask(unstructTaskDO);
            taskNotifier.send(unstructTaskDO, AppTaskStatus.INPROGRESS, null);
            appTaskLogService.recordStep(logId, "非结构化抽取任务开始");
            List<AppUnstructTaskDocRelDO> docRelDOList = appUnstructTaskDocRelService.findByTaskId(taskId);
            execTaskByModel(unstructTaskDO, docRelDOList, logId);
            unstructTaskDO.setStatus(AppTaskStatus.EXECUTED.getValue());
            unstructTaskDO.setLastExecuteTime(new Date());
            unstructTaskDO.setExecuteDuration((int) (System.currentTimeMillis() - startedAt)/1000);
            appUnstructTaskMapper.updateAppUnstructTask(unstructTaskDO);
            appTaskLogService.endInvoke(logId, AppLogStatusEnum.SUCCESS, "");
            taskNotifier.send(unstructTaskDO, AppTaskStatus.EXECUTED, null);
        } catch (Exception exception) {
            log.error("非结构化抽取失败，taskId={}", taskId, exception);
            String message = "系统执行非结构化抽取失败，请联系管理员查看任务日志";
            if (exception instanceof ExtractionFailure || exception instanceof ServiceException) {
                message = exception.getMessage();
            } else if (exception instanceof DataAccessException) {
                message = "非结构化抽取访问数据库失败，请联系管理员";
            }
            unstructTaskDO.setStatus(AppTaskStatus.ERROR.getValue());
            unstructTaskDO.setLastExecuteTime(new Date());
            unstructTaskDO.setExecuteDuration((int) (System.currentTimeMillis() - startedAt)/1000);
            appUnstructTaskMapper.updateAppUnstructTask(unstructTaskDO);
            taskNotifier.send(unstructTaskDO, AppTaskStatus.ERROR, message);
            appTaskLogService.recordStep(logId, message);
            appTaskLogService.endInvoke(logId, AppLogStatusEnum.FAIL, message);
        }

    }

    /**
     * 调用大模型执行抽取任务
     *
     * @param unstructTaskDO 抽取任务
     * @param docRelDOList 任务文件关联列表
     * @param logId 执行日志编号
     */
    private void execTaskByModel(AppUnstructTaskDO unstructTaskDO,
                                 List<AppUnstructTaskDocRelDO> docRelDOList,
                                 Long logId) {
        String ttl = readExtractionFile(unstructTaskDO.getTtlFilePath(), "本体 TTL 文件");
        if (docRelDOList.isEmpty()) {
            throw new ExtractionFailure("文件问题，任务没有关联抽取文件", null);
        }
        Map<String, ExtractionTypeColors.TypeStyle> typeStyles = ExtractionTypeColors.parse(ttl);
        List<Long> docIdList = docRelDOList.stream()
                .map(AppUnstructTaskDocRelDO::getDocId)
                .collect(Collectors.toList());
        Map<Long, BasicFileRespDTO> documentMap = basicFileApiService.getFileListByIds(docIdList).stream()
                .collect(Collectors.toMap(BasicFileRespDTO::getId, document -> document));

        try {
            appNeo4jService.deleteUnstructExtraction(unstructTaskDO.getId());
            appUnstructTaskTextService.removeByTaskId(unstructTaskDO.getId());
        } catch (RuntimeException exception) {
            throw new ExtractionFailure("清理任务的历史抽取结果失败，请联系管理员", exception);
        }
        for (int fileIndex = 0; fileIndex < docRelDOList.size(); fileIndex++) {
            AppUnstructTaskDocRelDO docRelDO = docRelDOList.get(fileIndex);
            String fileLabel = "第" + (fileIndex + 1) + "个文件";
            if (StringUtils.isNotBlank(docRelDO.getDocName())) {
                fileLabel += "（" + docRelDO.getDocName() + "）";
            }
            BasicFileRespDTO document = documentMap.get(docRelDO.getDocId());
            if (document == null) {
                throw new ExtractionFailure("文件问题，" + fileLabel + "的关联记录不存在或已删除", null);
            }

            String fileText = readExtractionFile(document.getFilePath(), fileLabel);
            List<String> segments = FileReader.splitText2(fileText, 3000, "\n\n");
            for (int segmentIndex = 0; segmentIndex < segments.size(); segmentIndex++) {
                String segment = segments.get(segmentIndex);
                if (StringUtils.isBlank(segment)) {
                    // 跳过无有效文本的分段。
                    continue;
                }
                int paragraphIndex = segmentIndex + 1;
                String segmentLabel = fileLabel + "的第" + paragraphIndex + "个分段";
                String step = "开始抽取" + segmentLabel;
                appTaskLogService.recordStep(logId, step);

                JSONObject result = extractSegment(ttl, segment, segmentLabel);
                ExtractionTypeColors.apply(result, typeStyles);
                log.info("非结构化抽取标准结果：{}", result.toJSONString());
                Long textId;
                try {
                    textId = saveTaskText(unstructTaskDO, docRelDO.getDocId(), paragraphIndex, segment);
                } catch (RuntimeException exception) {
                    throw new ExtractionFailure(segmentLabel + "的来源文本保存失败，请联系管理员", exception);
                }
                try {
                    appNeo4jService.saveUnstructExtraction(
                            unstructTaskDO.getId(), docRelDO.getDocId(), paragraphIndex, textId, result);
                } catch (RuntimeException exception) {
                    throw new ExtractionFailure(segmentLabel + "的图谱结果写入失败，请联系管理员", exception);
                }
                appTaskLogService.recordStep(logId, step + "，调用大模型抽取完成");
            }
        }
    }

    private String readExtractionFile(String storageAddress, String fileLabel) {
        Path path;
        try {
            path = Path.of(resolveFilePath(storageAddress));
        } catch (ServiceException | IllegalArgumentException exception) {
            String reason = exception instanceof ServiceException ? exception.getMessage() : "文件存储地址不合法";
            throw new ExtractionFailure("文件问题，" + fileLabel + "：" + reason, exception);
        }
        try {
            BasicFileAttributes attributes = Files.readAttributes(path, BasicFileAttributes.class);
            if (!attributes.isRegularFile() || !Files.isReadable(path)) {
                throw new ExtractionFailure("文件问题，" + fileLabel + "无法读取", null);
            }
            if (attributes.size() == 0) {
                throw new ExtractionFailure("文件问题，" + fileLabel + "为空文件", null);
            }
        } catch (NoSuchFileException exception) {
            throw new ExtractionFailure("文件问题，" + fileLabel + "在存储中不存在", exception);
        } catch (IOException | SecurityException exception) {
            throw new ExtractionFailure("文件问题，" + fileLabel + "无法读取", exception);
        }

        String text;
        try {
            text = FileReader.safeReadFile(path.toFile());
        } catch (FileNotFoundException | FileSystemException | SecurityException exception) {
            throw new ExtractionFailure("文件问题，" + fileLabel + "无法读取", exception);
        } catch (TikaException | IOException exception) {
            throw new ExtractionFailure("解析问题，" + fileLabel + "解析失败，请检查文件是否损坏或加密", exception);
        }
        if (StringUtils.isBlank(text)) {
            throw new ExtractionFailure("解析问题，" + fileLabel + "未解析出可抽取的文本", null);
        }
        return text;
    }

    private JSONObject extractSegment(String ttl, String segment, String segmentLabel) {
        try {
            return extractionModelService.extract(ttl, segment);
        } catch (AiException exception) {
            String reason = switch (exception.getCode()) {
                case MODEL_CONFIG_NOT_FOUND, PROVIDER_NOT_FOUND, CAPABILITY_NOT_SUPPORTED -> "请检查默认对话模型配置";
                default -> exception.getMessage();
            };
            throw new ExtractionFailure(segmentLabel + "：" + reason, exception);
        } catch (ServiceException exception) {
            throw new ExtractionFailure(segmentLabel + "：" + exception.getMessage(), exception);
        }
    }

    private static final class ExtractionFailure extends RuntimeException {
        private ExtractionFailure(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /** 保存抽取片段及其来源信息。 */
    private Long saveTaskText(AppUnstructTaskDO taskDO, Long docId, Integer paragraphIndex,
                              String text) {
        AppUnstructTaskTextDO taskTextDO = new AppUnstructTaskTextDO();
        taskTextDO.setWorkspaceId(taskDO.getWorkspaceId());
        taskTextDO.setTaskId(taskDO.getId());
        taskTextDO.setDocId(docId);
        taskTextDO.setParagraphIndex(paragraphIndex);
        taskTextDO.setText(text);
        taskTextDO.setValidFlag(true);
        taskTextDO.setDelFlag(false);
        taskTextDO.setCreateBy(taskDO.getUpdateBy());
        taskTextDO.setCreatorId(taskDO.getUpdaterId());
        if (!appUnstructTaskTextService.save(taskTextDO)) {
            throw new IllegalStateException("抽取片段未保存");
        }
        return taskTextDO.getId();
    }

    /** 保存任务与文件管理文件的关联。 */
    private void saveUnstructDocRel(AppUnstructTaskSaveReqVO reqVO, Long taskId, List<Long> docIds) {
        if (docIds.isEmpty()) {
            throw new ServiceException("请选择需要抽取的文件");
        }
        List<BasicFileRespDTO> documents = basicFileApiService.getFileListByIds(docIds);
        if (documents.size() != docIds.size()) {
            throw new ServiceException("部分关联文件不存在或已删除");
        }
        for (BasicFileRespDTO document : documents) {
            AppUnstructTaskDocRelSaveReqVO docRelReqVO = new AppUnstructTaskDocRelSaveReqVO();
            docRelReqVO.setWorkspaceId(reqVO.getWorkspaceId());
            docRelReqVO.setTaskId(taskId);
            docRelReqVO.setDocId(document.getId());
            docRelReqVO.setDocName(document.getFileName());
            docRelReqVO.setValidFlag(true);
            docRelReqVO.setCreateBy(reqVO.getCreateBy());
            docRelReqVO.setCreatorId(reqVO.getCreatorId());
            docRelReqVO.setUpdateBy(reqVO.getUpdateBy());
            docRelReqVO.setUpdaterId(reqVO.getUpdaterId());
            appUnstructTaskDocRelService.createAppUnstructTaskDocRel(docRelReqVO);
        }
    }

    /** 从qKnow同名params.docIds参数读取文件编号。 */
    private List<Long> getDocIds(AppUnstructTaskSaveReqVO reqVO) {
        Object value = reqVO.getParams().get("docIds");
        if (value == null || StringUtils.isBlank(String.valueOf(value))) {
            return Collections.emptyList();
        }
        return Arrays.stream(String.valueOf(value).split(","))
                .filter(StringUtils::isNotBlank)
                .map(Long::valueOf)
                .distinct()
                .collect(Collectors.toList());
    }

    /** 校验并返回非结构化抽取任务。 */
    private AppUnstructTaskDO requireTask(Long id) {
        AppUnstructTaskDO taskDO = appUnstructTaskMapper.selectById(id);
        if (taskDO == null) {
            throw new ServiceException("非结构化抽取任务不存在");
        }
        return taskDO;
    }

    /** 将上传地址或文件管理路径转换为本地存储绝对路径。 */
    private String resolveFilePath(String path) {
        if (StringUtils.isBlank(path)) {
            throw new ServiceException("文件存储地址为空");
        }
        if (StringUtils.isBlank(storagePath)) {
            throw new ServiceException("本地文件存储路径未配置");
        }
        String normalizedPath = path.trim().replace('\\', '/');
        if (normalizedPath.startsWith("http://") || normalizedPath.startsWith("https://")) {
            normalizedPath = URI.create(normalizedPath).getPath();
        }
        int profileIndex = normalizedPath.indexOf("/profile/");
        if (profileIndex >= 0) {
            normalizedPath = normalizedPath.substring(profileIndex + "/profile/".length());
        }
        Path storageRoot = new File(storagePath).toPath().toAbsolutePath().normalize();
        File file = new File(normalizedPath);
        if (file.isAbsolute()) {
            Path absolutePath = file.toPath().toAbsolutePath().normalize();
            if (absolutePath.startsWith(storageRoot)) {
                return absolutePath.toString();
            }
        }
        while (normalizedPath.startsWith("/")) {
            normalizedPath = normalizedPath.substring(1);
        }
        Path resolvedPath = storageRoot.resolve(normalizedPath).normalize();
        if (!resolvedPath.startsWith(storageRoot)) {
            throw new ServiceException("文件存储地址不合法");
        }
        return resolvedPath.toString();
    }
}
