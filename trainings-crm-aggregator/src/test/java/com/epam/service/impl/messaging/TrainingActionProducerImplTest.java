package com.epam.service.impl.messaging;

import com.epam.config.JmsConfig;
import com.epam.security.ServiceTokenProvider;
import com.epam.service.messaging.command.TrainingActionCommand;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessagePostProcessor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class TrainingActionProducerImplTest {

    @Mock
    private JmsTemplate jmsTemplate;

    @Mock
    private ServiceTokenProvider tokenProvider;

    @Captor
    private ArgumentCaptor<MessagePostProcessor> postProcessorCaptor;

    @InjectMocks
    private TrainingActionProducerImpl producer;

    @Test
    void send_setsCorrelationId_onCommand_andSendsToQueue_andSetsHeaders() throws JMSException {
        TrainingActionCommand cmd = new TrainingActionCommand();
        cmd.setActionType(TrainingActionCommand.ActionType.ADD);

        when(tokenProvider.getToken()).thenReturn("header.jwt");
        doNothing().when(jmsTemplate)
                .convertAndSend(eq(JmsConfig.TRAINING_ACTION_CMD_Q), same(cmd), postProcessorCaptor.capture());

        String returnedCorrelationId = producer.send(cmd);

        assertThat(cmd.getCorrelationId()).isNotBlank();
        assertThat(returnedCorrelationId).isEqualTo(cmd.getCorrelationId());

        verify(jmsTemplate, times(1))
                .convertAndSend(eq(JmsConfig.TRAINING_ACTION_CMD_Q), same(cmd), any(MessagePostProcessor.class));

        Message jmsMsg = mock(Message.class);
        MessagePostProcessor mpp = postProcessorCaptor.getValue();
        Message processed = mpp.postProcessMessage(jmsMsg);

        assertThat(processed).isSameAs(jmsMsg);
        verify(jmsMsg, times(1)).setJMSCorrelationID(returnedCorrelationId);
        verify(jmsMsg, times(1)).setStringProperty("actionType", "ADD");
        verify(jmsMsg, times(1)).setStringProperty("Authorization", "Bearer header.jwt");
        verify(tokenProvider, times(1)).getToken();

        verifyNoMoreInteractions(jmsMsg);
        verifyNoMoreInteractions(jmsTemplate);
    }

    @Test
    void send_setsActionTypeHeader_forDelete_andAuthorization() throws JMSException {
        TrainingActionCommand cmd = new TrainingActionCommand();
        cmd.setActionType(TrainingActionCommand.ActionType.DELETE);

        when(tokenProvider.getToken()).thenReturn("xyz.abc.123");
        doNothing().when(jmsTemplate)
                .convertAndSend(eq(JmsConfig.TRAINING_ACTION_CMD_Q), same(cmd), postProcessorCaptor.capture());

        String corrId = producer.send(cmd);

        Message jmsMsg = mock(Message.class);
        postProcessorCaptor.getValue().postProcessMessage(jmsMsg);

        verify(jmsMsg).setJMSCorrelationID(corrId);
        verify(jmsMsg).setStringProperty("actionType", "DELETE");
        verify(jmsMsg).setStringProperty("Authorization", "Bearer xyz.abc.123");
        verify(tokenProvider).getToken();

        verifyNoMoreInteractions(jmsMsg);
        verifyNoMoreInteractions(jmsTemplate);
    }
}
