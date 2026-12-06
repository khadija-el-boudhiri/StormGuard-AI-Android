package com.example.meteo_projet.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo_projet.R;
import com.example.meteo_projet.models.ChatMessage;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_USER = ChatMessage.SENDER_USER;
    private static final int TYPE_ASSISTANT = ChatMessage.SENDER_ASSISTANT;
    private static final int TYPE_CONTEXT_CARD = ChatMessage.SENDER_CONTEXT_CARD;

    private final Context context;
    private final List<ChatMessage> messageList;

    public ChatAdapter(Context context, List<ChatMessage> messageList) {
        this.context = context;
        this.messageList = messageList;
    }

    @Override
    public int getItemViewType(int position) {
        return messageList.get(position).getSenderType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_USER) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_chat_user, parent, false);
            return new UserViewHolder(view);
        } else if (viewType == TYPE_CONTEXT_CARD) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_chat_context_card, parent, false);
            return new ContextCardViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_chat_assistant, parent, false);
            return new AssistantViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage message = messageList.get(position);
        if (holder instanceof UserViewHolder) {
            ((UserViewHolder) holder).tvUserMessage.setText(message.getText());
        } else if (holder instanceof AssistantViewHolder) {
            ((AssistantViewHolder) holder).tvAssistantMessage.setText(message.getText());
        } else if (holder instanceof ContextCardViewHolder) {
            ContextCardViewHolder cardHolder = (ContextCardViewHolder) holder;
            cardHolder.tvContextSubtitle.setText("Alerte suivie • " + message.getAlertLocation());
            cardHolder.tvContextTitle.setText(message.getAlertTitle());
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserMessage;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserMessage = itemView.findViewById(R.id.tvUserMessage);
        }
    }

    public static class AssistantViewHolder extends RecyclerView.ViewHolder {
        TextView tvAssistantMessage;

        public AssistantViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAssistantMessage = itemView.findViewById(R.id.tvAssistantMessage);
        }
    }

    public static class ContextCardViewHolder extends RecyclerView.ViewHolder {
        TextView tvContextSubtitle;
        TextView tvContextTitle;

        public ContextCardViewHolder(@NonNull View itemView) {
            super(itemView);
            tvContextSubtitle = itemView.findViewById(R.id.tvContextSubtitle);
            tvContextTitle = itemView.findViewById(R.id.tvContextTitle);
        }
    }
}