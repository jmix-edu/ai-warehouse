package com.company.aiwarehouse.view.warehouseagent;

import com.company.aiwarehouse.view.main.MainView;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import io.jmix.flowui.kit.component.button.JmixButton;
import io.jmix.flowui.view.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.concurrent.CompletableFuture;

@Route(value = "warehouse-agent", layout = MainView.class)
@ViewController("warehouseAgentView")
@ViewDescriptor("warehouse-agent-view.xml")
public class WarehouseAgentView extends StandardView {

    private static final String SESSION_QUESTION = "warehouseAgent.lastQuestion";
    private static final String SESSION_ANSWER = "warehouseAgent.lastAnswer";

    @Autowired
    private ChatClient warehouseAgentClient;

    @ViewComponent
    private TextArea questionField;
    @ViewComponent
    private TextArea answerField;
    @ViewComponent
    private ProgressBar progressBar;
    @ViewComponent
    private JmixButton askButton;

    @Subscribe
    public void onInit(InitEvent event) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) {
            return;
        }
        Object lastQuestion = session.getAttribute(SESSION_QUESTION);
        Object lastAnswer = session.getAttribute(SESSION_ANSWER);
        if (lastQuestion instanceof String q) {
            questionField.setValue(q);
        }
        if (lastAnswer instanceof String a) {
            answerField.setValue(a);
        }
    }

    @Subscribe(id = "askButton", subject = "clickListener")
    public void onAskButtonClick(ClickEvent<JmixButton> event) {
        String question = questionField.getValue();
        if (question == null || question.isBlank()) {
            return;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(SESSION_QUESTION, question);

        progressBar.setVisible(true);
        askButton.setEnabled(false);
        answerField.setValue("");

        UI ui = UI.getCurrent();
        CompletableFuture.supplyAsync(() -> {
            SecurityContext ctx = SecurityContextHolder.createEmptyContext();
            ctx.setAuthentication(auth);
            SecurityContextHolder.setContext(ctx);
            try {
                return warehouseAgentClient.prompt()
                        .user(question)
                        .call()
                        .content();
            } finally {
                SecurityContextHolder.clearContext();
            }
        }).whenComplete((answer, ex) -> ui.access(() -> {
            progressBar.setVisible(false);
            askButton.setEnabled(true);
            String text = ex != null ? "Error: " + ex.getMessage() : answer;
            answerField.setValue(text);
            session.setAttribute(SESSION_ANSWER, text);
        }));
    }
}
