package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.service.NotificationTaskService;


import javax.annotation.PostConstruct;
import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskService notificationTaskService;

    private static final Pattern NOTIFICATION_PATTERN =
            Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);

            if (update.message() == null) {
                return;
            }

            String text = update.message().text();
            if (text == null) {
                return;
            }

            Long chatId = update.message().chat().id();

            if ("/start".equals(text)) {
                telegramBot.execute(new SendMessage(
                        chatId,
                        "Привет! 👋 Я телеграм-бот и буду напоминать тебе о домашних заданиях."
                ));
                return;
            }

            Matcher matcher = NOTIFICATION_PATTERN.matcher(text);

            if (!matcher.matches()) {
                telegramBot.execute(new SendMessage(
                        chatId,
                        "ℹ️ Неверный формат. Пример: 01.01.2026 20:00 Сделать домашнюю работу"
                ));
                return;
            }

            String dateTimeString = matcher.group(1);
            String messageText = matcher.group(3);

            try {
                LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, DATE_TIME_FORMATTER);
                NotificationTask task = new NotificationTask();
                task.setChatId(chatId);
                task.setMessage(messageText);
                task.setDateTime(dateTime);
                notificationTaskService.save(task);

                telegramBot.execute(new SendMessage(
                        chatId,
                        "✅ Ок! Напоминание сохранено на " + dateTimeString
                ));
            } catch (DateTimeParseException e) {
                telegramBot.execute(new SendMessage(
                        chatId,
                        "❌ Не смог распознать дату/время. Формат: dd.MM.yyyy HH:mm"
                ));
            }
        });

        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }


}
