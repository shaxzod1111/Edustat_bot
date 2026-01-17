package com.example.Edustat_bot.service;

import com.example.Edustat_bot.entity.BotStep;
import com.example.Edustat_bot.entity.User;
import com.example.Edustat_bot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User findByChatId(Long chatId) {
        return userRepository.findByChatId(chatId).orElse(null);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public void getOrCreateUser(Long chatId, String username) {
        User user = findByChatId(chatId);
        if (user == null) {
            user = new User();
            user.setChatId(chatId);
            user.setUsername(username);
            user.setBotStep(BotStep.START);
            save(user);
        }
    }
}