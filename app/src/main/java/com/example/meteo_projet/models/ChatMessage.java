package com.example.meteo_projet.models;

import java.io.Serializable;

public class ChatMessage implements Serializable {
    public static final int SENDER_USER = 1;
    public static final int SENDER_ASSISTANT = 2;
    public static final int SENDER_CONTEXT_CARD = 3;

    private String id;
    private int senderType;
    private String text;
    private long timestamp;
    private String alertContextId;
    private String alertTitle;
    private String alertLocation;

    public ChatMessage(String id, int senderType, String text, long timestamp) {
        this.id = id;
        this.senderType = senderType;
        this.text = text;
        this.timestamp = timestamp;
    }

    public static ChatMessage createContextCard(String alertId, String title, String location) {
        ChatMessage msg = new ChatMessage("ctx_" + System.currentTimeMillis(), SENDER_CONTEXT_CARD, "", System.currentTimeMillis());
        msg.alertContextId = alertId;
        msg.alertTitle = title;
        msg.alertLocation = location;
        return msg;
    }

    public String getId() {
        return id;
    }

    public int getSenderType() {
        return senderType;
    }

    public String getText() {
        return text;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getAlertContextId() {
        return alertContextId;
    }

    public String getAlertTitle() {
        return alertTitle;
    }

    public String getAlertLocation() {
        return alertLocation;
    }
}