package org.example;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.HashSet;
import java.util.Set;


public class CurrencyBot extends TelegramLongPollingBot {
    private final CurrencyService currencyService = new CurrencyService();
    private final Set<Long> awaitingConvert = new HashSet<>();

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText();
            Long chatId = update.getMessage().getChatId();
            if (text.equals("/start")) {
                sendMessage(chatId, "Salam. Xos gelmisiniz");
            } else if (text.equals("/help")) {
                sendMessage(chatId, "Komandalar: " +
                        "/start " +
                        " /help " +
                        " /rate " +
                        " /convert");
            } else if (text.equals("/rate")) {
                sendMessage(chatId, currencyService.getRates("USD"));
            } else if (text.equals("/convert")) {
                awaitingConvert.add(chatId);
                sendMessage(chatId, "Neyi cevirmek isteyirsiniz? ");
            } else if (awaitingConvert.contains(chatId)) {
                awaitingConvert.remove(chatId);
                String[] part = text.split(" ");
                double amount = Double.parseDouble(part[0]);
                String from = part[1].toUpperCase();
                String to = part[2].toUpperCase();
                sendMessage(chatId, currencyService.convertAmount(from, to, amount));
            }

        }
    }

    @Override
    public String getBotUsername() {
        return BotConfig.BOT_USERNAME;
    }


    @Override
    public String getBotToken() {
        return BotConfig.BOT_TOKEN;
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
}
