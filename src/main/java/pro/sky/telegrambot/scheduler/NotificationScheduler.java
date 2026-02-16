package pro.sky.telegrambot.scheduler;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.service.NotificationTaskService;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class NotificationScheduler {

    private static final Logger logger = LoggerFactory.getLogger(NotificationScheduler.class);

    private final NotificationTaskService notificationTaskService;

    private final TelegramBot telegramBot;

    public NotificationScheduler(NotificationTaskService notificationTaskService,
                                 TelegramBot telegramBot) { // ← изменён конструктор
        this.notificationTaskService = notificationTaskService;
        this.telegramBot = telegramBot; // ← New
    }

    @Scheduled(cron = "0 0/1 * * * *")
    public void checkNotifications() {
        LocalDateTime nowMinute = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

        List<NotificationTask> tasks = notificationTaskService.findTasksForTime(nowMinute);

        logger.info("Scheduler run. nowMinute={}, tasksToSend={}", nowMinute, tasks.size());

        for (NotificationTask task : tasks) {
            SendMessage message = new SendMessage(
                    task.getChatId(),
                    "🔔 " + task.getMessage()
            );

            SendResponse response = telegramBot.execute(message);

            if (response.isOk()) {
                logger.info("Notification sent. taskId={}", task.getId());

                notificationTaskService.deleteById(task.getId());
            } else {
                logger.warn(
                        "Failed to send notification. taskId={}, errorCode={}, description={}",
                        task.getId(),
                        response.errorCode(),
                        response.description()
                );
            }
        }
    }
}
