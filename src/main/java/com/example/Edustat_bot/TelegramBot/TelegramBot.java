package com.example.Edustat_bot.TelegramBot;

import com.example.Edustat_bot.entity.Institution;
import com.example.Edustat_bot.service.InstitutionService;
import com.example.Edustat_bot.service.TelegramService;
import com.example.Edustat_bot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.AnswerInlineQuery;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.inlinequery.InlineQuery;
import org.telegram.telegrambots.meta.api.objects.inlinequery.inputmessagecontent.InputTextMessageContent;
import org.telegram.telegrambots.meta.api.objects.inlinequery.result.InlineQueryResult;
import org.telegram.telegrambots.meta.api.objects.inlinequery.result.InlineQueryResultArticle;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.api.objects.webapp.WebAppInfo;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TelegramBot {

    private final UserService userService;
    private final TelegramService telegramService;
    private final InstitutionService institutionService;

    public BotApiMethod<?> onWebhookUpdateReceived(Update update) {
        if (update.hasMyChatMember() || update.hasChatMember()) return null;

        if (update.hasInlineQuery()) {
            handleInlineQuery(update.getInlineQuery());
            return null;
        }

        Long chatId = null;
        String userName = "";
        if (update.hasMessage()) {
            chatId = update.getMessage().getChatId();
            userName = update.getMessage().getFrom().getUserName();
        } else if (update.hasCallbackQuery()) {
            chatId = update.getCallbackQuery().getMessage().getChatId();
            userName = update.getCallbackQuery().getFrom().getUserName();
        }

        if (chatId == null) return null;
        userService.getOrCreateUser(chatId, userName);

        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText();
            if ("/start".equals(text) || "🔙 Ortga".equals(text)) {
                sendStartMessage(chatId);
            } else if ("📊 Ovoz berish".equals(text)) {
                sendVoteCategories(chatId, null);
            } else {
                handleSearch(chatId, text);
            }
        } else if (update.hasCallbackQuery()) {
            int messageId = update.getCallbackQuery().getMessage().getMessageId();
            String data = update.getCallbackQuery().getData();
            if ("back_to_start".equals(data)) {
                sendStartMessage(chatId);
            } else if ("vote".equals(data) || "back_to_categories".equals(data)) {
                sendVoteCategories(chatId, messageId);
            } else if (data.startsWith("category_")) {
                sendInstitutionsList(chatId, messageId, data.replace("category_", ""));
            } else if (data.startsWith("institution_")) {
                handleInstitutionSelection(chatId, messageId, data.replace("institution_", ""));
            }
        }
        return null;
    }

    private void handleInlineQuery(InlineQuery inlineQuery) {
        String query = inlineQuery.getQuery();
        List<InlineQueryResult> results = new ArrayList<>();

        if (!query.isEmpty()) {
            List<Institution> institutions = institutionService.searchByName(query);
            for (Institution inst : institutions) {
                results.add(InlineQueryResultArticle.builder()
                        .id(inst.getId().toString())
                        .title(inst.getName())
                        .description(inst.getCategory())
                        .inputMessageContent(InputTextMessageContent.builder()
                                .messageText("<b>" + inst.getName() + "</b> muassasasiga ovoz bering!")
                                .parseMode("HTML").build())
                        .replyMarkup(InlineKeyboardMarkup.builder()
                                .keyboardRow(List.of(InlineKeyboardButton.builder()
                                        .text("🗳 Ovoz berish").url(inst.getPollUrl()).build()))
                                .build())
                        .build());
            }
        }

        telegramService.answerInlineQuery(AnswerInlineQuery.builder()
                .inlineQueryId(inlineQuery.getId())
                .results(results)
                .cacheTime(1).build());
    }

    private void sendStartMessage(long chatId) {
        String id = String.valueOf(chatId);
        String caption = "<b>Ta'lim muassasalari reytingi — 2025 🎓</b>\n\n" +
                "Ushbu platforma Oliy ta'lim, fan va innovatsiyalar vazirligi tizimidagi muassasalar faoliyatini jamoatchilik fikri asosida baholash uchun yaratilgan.\n\n" +
                "<b>Bot imkoniyatlari:</b>\n" +
                "✅ O'zingiz tahsil olayotgan muassasaga ovoz berish;\n" +
                "📈 Real vaqt rejimidagi reyting natijalarini kuzatish;\n" +
                "📢 Ta'lim sifati haqida jamoatchilik fikrini shakllantirish.\n\n" +
                "<b>Qanday qilib ovoz beriladi?</b>\n" +
                "Har bir foydalanuvchi faqat bir marotaba ovoz berishi mumkin.\n\n" +
                "O'z tanlovingizni qiling va ta'lim rivojiga hissa qo'shing! 👇\n" +
                "<a href='https://i.ibb.co/SwkgMWP7/59542b82e944.jpg'>&#x200b;</a>";

        InlineKeyboardMarkup inlineBtn = InlineKeyboardMarkup.builder()
                .keyboardRow(List.of(InlineKeyboardButton.builder().text("📊 Ovoz berish").callbackData("vote").build()))
                .build();

        SendMessage sm = SendMessage.builder()
                .chatId(id)
                .text(caption)
                .parseMode("HTML")
                .replyMarkup(getReplyKeyboard())
                .build();
        sm.setReplyMarkup(inlineBtn);
        telegramService.sendMessage(sm);
    }

    private void sendVoteCategories(long chatId, Integer messageId) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        rows.add(List.of(InlineKeyboardButton.builder().text("1️⃣ Nodavlat oliygohlar").callbackData("category_nodavlat_oliygoh").build()));
        rows.add(List.of(InlineKeyboardButton.builder().text("2️⃣ Davlat oliygohlari").callbackData("category_davlat_oliygohi").build()));
        rows.add(List.of(InlineKeyboardButton.builder().text("3️⃣ Akademik litseylar").callbackData("category_akademik_litsey").build()));
        rows.add(List.of(InlineKeyboardButton.builder().text("4️⃣ Texnikumlar").callbackData("category_texnikum").build()));
        rows.add(List.of(InlineKeyboardButton.builder().text("5️⃣ Kasb-hunar maktablari").callbackData("category_kasb_hunar_maktabi").build()));
        rows.add(List.of(InlineKeyboardButton.builder().text("6️⃣ Xususiy maktablar").callbackData("category_xususiy_maktab").build()));
        rows.add(List.of(InlineKeyboardButton.builder().text("7️⃣ Kollejlar").callbackData("category_kollej").build()));
        rows.add(List.of(InlineKeyboardButton.builder().text("🔙 Ortga").callbackData("back_to_start").build()));

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(rows);
        String text = "👇 Quyidagi ro‘yxatdan o‘zingizga ma’qul ta’lim toifasini tanlang:";

        if (messageId != null) {
            telegramService.editMessageText(org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText.builder()
                    .chatId(String.valueOf(chatId)).messageId(messageId).text(text).replyMarkup(markup).build());
        } else {
            telegramService.sendMessage(SendMessage.builder().chatId(String.valueOf(chatId)).text(text).replyMarkup(markup).build());
        }
    }

    private void handleSearch(Long chatId, String text) {
        List<Institution> institutions = institutionService.searchByName(text);

        // Natija topilmasa, shunchaki qaytib ketadi (Xabar chiqarmaydi)
        if (institutions.isEmpty()) return;

        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (Institution inst : institutions) {
            rows.add(List.of(InlineKeyboardButton.builder()
                    .text(inst.getName())
                    .callbackData("institution_" + inst.getId())
                    .build()));
        }

        telegramService.sendMessage(SendMessage.builder()
                .chatId(chatId.toString())
                .text("🔍 <b>Qidiruv natijalari:</b>")
                .parseMode("HTML")
                .replyMarkup(new InlineKeyboardMarkup(rows))
                .build());
    }

    private void sendInstitutionsList(Long chatId, Integer messageId, String category) {
        List<Institution> institutions = institutionService.getInstitutionsByCategory(category);
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (Institution inst : institutions) {
            rows.add(List.of(InlineKeyboardButton.builder()
                    .text(inst.getName())
                    .callbackData("institution_" + inst.getId())
                    .build()));
        }
        rows.add(List.of(InlineKeyboardButton.builder().text("🔙 Ortga").callbackData("back_to_categories").build()));

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(rows);
        String text = "👇 Muassasani tanlang:";

        if (messageId != null) {
            telegramService.editMessageText(org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText.builder()
                    .chatId(chatId.toString()).messageId(messageId).text(text).replyMarkup(markup).build());
        } else {
            telegramService.sendMessage(SendMessage.builder().chatId(chatId.toString()).text(text).replyMarkup(markup).build());
        }
    }

    private void handleInstitutionSelection(Long chatId, Integer messageId, String idStr) {
        Long id = Long.parseLong(idStr);
        institutionService.findById(id).ifPresent(inst -> {
            String text = "<b>" + inst.getName() + "</b>\n\nOvoz berish uchun quyidagi tugmani bosing:";
            InlineKeyboardMarkup markup = InlineKeyboardMarkup.builder()
                    .keyboardRow(List.of(InlineKeyboardButton.builder().text("🗳 Ovoz berish").url(inst.getPollUrl()).build()))
                    .keyboardRow(List.of(InlineKeyboardButton.builder().text("🔙 Ortga").callbackData("category_" + inst.getCategory()).build()))
                    .build();

            telegramService.editMessageText(org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText.builder()
                    .chatId(chatId.toString()).messageId(messageId).text(text).parseMode("HTML").replyMarkup(markup).build());
        });
    }

    private ReplyKeyboardMarkup getReplyKeyboard() {
        List<KeyboardRow> rows = new ArrayList<>();
        KeyboardRow r1 = new KeyboardRow(); r1.add("📊 Ovoz berish"); rows.add(r1);

        KeyboardRow r2 = new KeyboardRow();
        KeyboardButton webAppBtn = new KeyboardButton("🔍 Ma'lumotlar");
        webAppBtn.setWebApp(new WebAppInfo("https://edu-stat.uz/yilning-eng-yaxshi-talim-muassasalari-2025/"));
        r2.add(webAppBtn);
        rows.add(r2);

        KeyboardRow r3 = new KeyboardRow(); r3.add("🔙 Ortga"); rows.add(r3);

        return ReplyKeyboardMarkup.builder()
                .keyboard(rows)
                .resizeKeyboard(true)
                .build();
    }
}