package habittracker.userservice.service.impl;

import habittracker.userservice.audit.UserActionLog;
import habittracker.userservice.model.User;
import habittracker.userservice.repository.UserActionLogRepository;
import habittracker.userservice.repository.UserRepository;
import habittracker.userservice.service.UserActionLogService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class UserActionLogServiceImpl implements UserActionLogService {

    UserActionLogRepository userActionLogRepository;
    UserRepository userRepository;

    @Autowired
    public UserActionLogServiceImpl(UserActionLogRepository userActionLogRepository, UserRepository userRepository) {
        this.userActionLogRepository = userActionLogRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void logAction(Long id, String action) {
        User user = userRepository.findByIdWithRoles(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));

        UserActionLog userActionLog = user.getUserActionLog();
        if (userActionLog == null) {
            userActionLog = new UserActionLog();
            userActionLog.setUser(user);
            user.setUserActionLog(userActionLog);
        }

        Map<LocalDateTime, String> actionLog = userActionLog.getActions();
        if (actionLog == null) {
            actionLog = new LinkedHashMap<>();
            userActionLog.setActions(actionLog);
        }

        actionLog.put(LocalDateTime.now(), action);
        userActionLogRepository.save(userActionLog);
    }
}
