package com.example.meteo_projet.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo_projet.R;
import com.example.meteo_projet.adapters.ChatAdapter;
import com.example.meteo_projet.data.MockWeatherRepository;
import com.example.meteo_projet.models.ChatMessage;
import com.example.meteo_projet.models.WeatherAlert;
import com.example.meteo_projet.services.AiAssistantService;

import java.util.ArrayList;
import java.util.List;

public class AiAssistantActivity extends AppCompatActivity {

    private WeatherAlert followedAlert;
    private final List<ChatMessage> messageList = new ArrayList<>();
    
    private RecyclerView rvChatMessages;
    private ChatAdapter chatAdapter;
    private EditText etMessageInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_assistant);

        String alertId = getIntent().getStringExtra(WeatherAlertsActivity.EXTRA_ALERT_ID);
        MockWeatherRepository repository = MockWeatherRepository.getInstance();

        if (alertId != null) {
            followedAlert = repository.getAlertById(alertId);
        } else {
            followedAlert = repository.getCriticalAlert();
        }

        initViews();
        setupInitialChat();
    }

    private void initViews() {
        ImageView btnHeaderBack = findViewById(R.id.btnHeaderBack);
        ImageView btnHeaderMenu = findViewById(R.id.btnHeaderMenu);

        btnHeaderBack.setOnClickListener(v -> finish());
        btnHeaderMenu.setOnClickListener(this::showOptionsMenu);

        rvChatMessages = findViewById(R.id.rvChatMessages);
        rvChatMessages.setLayoutManager(new LinearLayoutManager(this));

        chatAdapter = new ChatAdapter(this, messageList);
        rvChatMessages.setAdapter(chatAdapter);

        etMessageInput = findViewById(R.id.etMessageInput);
        View btnSend = findViewById(R.id.btnSend);

        btnSend.setOnClickListener(v -> sendMessage());

        etMessageInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        View chipForecast6h = findViewById(R.id.chipForecast6h);
        View chipUnderstandAlert = findViewById(R.id.chipUnderstandAlert);

        chipForecast6h.setOnClickListener(v -> sendPredefinedQuestion("Quel est la prévision pour les 6 prochaines heures ?"));
        chipUnderstandAlert.setOnClickListener(v -> sendPredefinedQuestion("Comment comprendre cette alerte ?"));
    }

    private void setupInitialChat() {
        messageList.clear();

        if (followedAlert != null) {
            messageList.add(ChatMessage.createContextCard(
                    followedAlert.getId(),
                    followedAlert.getTitle(),
                    followedAlert.getRegion() + ", Texas"
            ));
        }

        messageList.add(new ChatMessage("1", ChatMessage.SENDER_USER, "L'orage va-t-il s'intensifier ?", System.currentTimeMillis() - 60000));
        messageList.add(new ChatMessage("2", ChatMessage.SENDER_ASSISTANT, "Dans ce scénario simulé, le risque atteint son maximum vers 16:00, puis diminue progressivement.", System.currentTimeMillis() - 50000));

        messageList.add(new ChatMessage("3", ChatMessage.SENDER_USER, "Quelles précautions prendre ?", System.currentTimeMillis() - 30000));
        messageList.add(new ChatMessage("4", ChatMessage.SENDER_ASSISTANT, "Consultez les consignes officielles et évitez les déplacements non essentiels.", System.currentTimeMillis() - 10000));

        chatAdapter.notifyDataSetChanged();
        rvChatMessages.scrollToPosition(messageList.size() - 1);
    }

    private void sendMessage() {
        String query = etMessageInput.getText().toString().trim();
        if (TextUtils.isEmpty(query)) {
            Toast.makeText(this, "Veuillez saisir une question", Toast.LENGTH_SHORT).show();
            return;
        }

        sendPredefinedQuestion(query);
        etMessageInput.setText("");
    }

    private void sendPredefinedQuestion(String questionText) {
        ChatMessage userMsg = new ChatMessage("usr_" + System.currentTimeMillis(), ChatMessage.SENDER_USER, questionText, System.currentTimeMillis());
        messageList.add(userMsg);
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        rvChatMessages.smoothScrollToPosition(messageList.size() - 1);

        AiAssistantService.generateResponse(questionText, followedAlert, answer -> {
            ChatMessage assistantMsg = new ChatMessage("ai_" + System.currentTimeMillis(), ChatMessage.SENDER_ASSISTANT, answer, System.currentTimeMillis());
            messageList.add(assistantMsg);
            chatAdapter.notifyItemInserted(messageList.size() - 1);
            rvChatMessages.smoothScrollToPosition(messageList.size() - 1);
        });
    }

    private void showOptionsMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.menu_chat, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_clear_chat) {
                confirmClearChat();
                return true;
            } else if (itemId == R.id.action_user_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    private void confirmClearChat() {
        new AlertDialog.Builder(this)
                .setTitle("Effacer la conversation")
                .setMessage("Voulez-vous vraiment effacer l'historique de discussion ?")
                .setPositiveButton("Effacer", (dialog, which) -> setupInitialChat())
                .setNegativeButton("Annuler", null)
                .show();
    }
}