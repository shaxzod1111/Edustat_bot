package com.example.Edustat_bot.service;

import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.AnswerInlineQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;

public interface TelegramService {
    void sendMessage(SendMessage sendMessage);
    void sendPhoto(SendPhoto sendPhoto);
    void editMessageText(EditMessageText editMessageText);
    void answerInlineQuery(AnswerInlineQuery answerInlineQuery);
    void answerCallbackQuery(AnswerCallbackQuery answerCallbackQuery);
    void deleteMessage(String chatId, Integer messageId);
    boolean isUserSubscribedToChannel(long userId, String channelUsername);
}
