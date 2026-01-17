package com.example.Edustat_bot.service.impl;

import com.example.Edustat_bot.service.TelegramService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.AnswerInlineQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;

@Service
public class TelegramServiceImpl implements TelegramService {

    @Value("${telegram.bot.token}")
    private String token;
    private final RestTemplate restTemplate = new RestTemplate();
    private static final String BASE_URL = "https://api.telegram.org/bot";

    private String getUrl(String method) {
        return BASE_URL + token + "/" + method;
    }

    @Override
    public void sendPhoto(SendPhoto sendPhoto) {
        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("chat_id", sendPhoto.getChatId());

            // Eng xavfsiz yo'l: InputFile metodlariga tayanmasdan,
            // rasm linkini to'g'ridan-to'g'ri matn sifatida beramiz.
            String photoLink = "https://i.ibb.co/SwkgMWP7/59542b82e944.jpg";
            body.add("photo", photoLink);

            body.add("caption", sendPhoto.getCaption());
            body.add("parse_mode", sendPhoto.getParseMode());

            if (sendPhoto.getReplyMarkup() != null) {
                body.add("reply_markup", sendPhoto.getReplyMarkup());
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            restTemplate.postForObject(getUrl("sendPhoto"), requestEntity, String.class);
        } catch (Exception e) {
            System.err.println("SendPhoto Error: " + e.getMessage());
        }
    }

    private <T, R> void executePost(String method, T payload, Class<R> responseClass) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<T> request = new HttpEntity<>(payload, headers);
            restTemplate.postForObject(getUrl(method), request, responseClass);
        } catch (Exception e) {
            System.err.println("API Error [" + method + "]: " + e.getMessage());
        }
    }

    @Override
    public void sendMessage(SendMessage message) {
        executePost("sendMessage", message, String.class);
    }

    @Override
    public void editMessageText(EditMessageText editMessageText) {
        executePost("editMessageText", editMessageText, String.class);
    }

    @Override
    public void answerInlineQuery(AnswerInlineQuery answerInlineQuery) {
        executePost("answerInlineQuery", answerInlineQuery, String.class);
    }

    @Override
    public void answerCallbackQuery(AnswerCallbackQuery answerCallbackQuery) {
        executePost("answerCallbackQuery", answerCallbackQuery, String.class);
    }

    @Override
    public void deleteMessage(String chatId, Integer messageId) {
        executePost("deleteMessage", new DeleteMessage(chatId, messageId), String.class);
    }

    @Override
    public boolean isUserSubscribedToChannel(long userId, String channelUsername) {
        return false; // Hozircha sodda holatda
    }
}