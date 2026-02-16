package pro.sky.telegrambot.service;

import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationTaskService {

    private final NotificationTaskRepository repository;

    public NotificationTaskService(NotificationTaskRepository repository) {
        this.repository = repository;
    }

    public NotificationTask save(NotificationTask task) {
        return repository.save(task);
    }

    public List<NotificationTask> findTasksForTime(LocalDateTime dateTime) {
        return repository.findAllByDateTime(dateTime);
    }
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
