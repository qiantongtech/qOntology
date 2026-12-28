package tech.qiantong.qontology.module.app.service;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.qiantong.qontology.core.domain.BaseEntity;
import tech.qiantong.qontology.core.domain.model.LoginUser;
import tech.qiantong.qontology.core.utils.SecurityUtils;
import tech.qiantong.qontology.module.app.dal.dataobject.appStructTask.AppStructTaskDO;
import tech.qiantong.qontology.module.app.dal.dataobject.appUnstructTask.AppUnstructTaskDO;
import tech.qiantong.qontology.module.app.extEnum.AppTaskStatus;
import tech.qiantong.qontology.module.system.api.message.service.IMessageApiService;

/** 将抽取执行人的身份从请求传递到后台任务，并隔离消息发送异常。 */
@Component
@Slf4j
public class ExtractionTaskNotifier {
    @Resource
    private IMessageApiService messageApiService;

    /** 手动执行时保存当前执行人，后台执行沿用最近执行人或创建人。 */
    public void captureOperator(BaseEntity task) {
        var authentication = SecurityUtils.getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser user) {
            task.setUpdaterId(user.getUserId());
            task.setUpdateBy(user.getUser().getNickName());
        }
    }

    /** 状态写入后调用，通知失败不影响任务及执行日志。 */
    public void send(AppStructTaskDO task, AppTaskStatus status, String error) {
        send(task, "结构化", task.getId(), task.getName(), status, error);
    }

    public void send(AppUnstructTaskDO task, AppTaskStatus status, String error) {
        send(task, "非结构化", task.getId(), task.getName(), status, error);
    }

    private void send(BaseEntity task, String type, Long id, String name, AppTaskStatus status, String error) {
        boolean hasOperator = task.getUpdaterId() != null;
        try {
            messageApiService.sendExtractionTaskStatus(
                    hasOperator ? task.getUpdaterId() : task.getCreatorId(),
                    hasOperator ? task.getUpdateBy() : task.getCreateBy(),
                    type, id, name, status.getValue(), error);
        } catch (Exception ex) {
            log.warn("发送{}抽取状态消息失败，taskId={}", type, id, ex);
        }
    }
}
