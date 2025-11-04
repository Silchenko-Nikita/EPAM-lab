package com.epam.service.messaging;

import com.epam.config.JmsConfig;
import com.epam.service.messaging.command.TrainingActionCommand;
import com.epam.service.messaging.command.TrainingActionResultEvent;
import com.epam.service.messaging.exception.AggregatorUnavailableException;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jms.JmsException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessageCreator;
import org.springframework.jms.support.converter.MessageConverter;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingActionJmsClientTest {
    @Mock
    JmsTemplate jmsTemplate;

    @Mock
    MessageConverter messageConverter;

    @Mock
    JmsAuthHeaderPostProcessor auth;

    @Mock
    Session session;

    @Mock
    Message outbound;

    @Mock
    Message reply;

    @Captor
    ArgumentCaptor<String> corrCaptor;

    TrainingActionJmsClient client;

    @BeforeEach
    void setUp() {
        client = new TrainingActionJmsClient(jmsTemplate, messageConverter, auth);
    }

    private void stubSendAndExecuteCreatorReturningReply(Message replyToReturn) {
        when(jmsTemplate.sendAndReceive(eq(JmsConfig.TRAINING_ACTION_CMD_Q), any(MessageCreator.class)))
                .thenAnswer(inv -> {
                    MessageCreator mc = inv.getArgument(1);
                    mc.createMessage(session);
                    return replyToReturn;
                });
    }

    @Test
    void postTrainingAction_success_buildsMessage_setsCorrelation_sendsAndReturnsEvent() throws Exception {
        TrainingActionCommand cmd = new TrainingActionCommand();

        when(messageConverter.toMessage(same(cmd), same(session))).thenReturn(outbound);
        when(auth.postProcessMessage(outbound)).thenReturn(outbound);

        TrainingActionResultEvent expected = new TrainingActionResultEvent();
        expected.setResult(TrainingActionResultEvent.Result.ADDED);
        when(messageConverter.fromMessage(reply)).thenReturn(expected);

        stubSendAndExecuteCreatorReturningReply(reply);

        TrainingActionResultEvent actual = client.postTrainingAction(cmd);

        verify(outbound).setJMSCorrelationID(corrCaptor.capture());
        String corrIdUsed = corrCaptor.getValue();
        assertThat(cmd.getCorrelationId()).isNotBlank();
        assertThat(corrIdUsed).isEqualTo(cmd.getCorrelationId());

        verify(messageConverter).toMessage(same(cmd), same(session));
        verify(auth).postProcessMessage(outbound);

        verify(jmsTemplate).sendAndReceive(eq(JmsConfig.TRAINING_ACTION_CMD_Q), any(MessageCreator.class));

        assertThat(actual).isSameAs(expected);
    }

    @Test
    void postTrainingAction_nullReply_throwsUnavailable() {
        TrainingActionCommand cmd = new TrainingActionCommand();

        when(jmsTemplate.sendAndReceive(eq(JmsConfig.TRAINING_ACTION_CMD_Q), any(MessageCreator.class)))
                .thenReturn(null);

        assertThatThrownBy(() -> client.postTrainingAction(cmd))
                .isInstanceOf(AggregatorUnavailableException.class)
                .hasMessageContaining("No reply");
    }

    @Test
    void postTrainingAction_unexpectedPayloadType_throwsUnavailable() throws JMSException {
        TrainingActionCommand cmd = new TrainingActionCommand();

        when(messageConverter.toMessage(any(), any())).thenReturn(outbound);
        when(auth.postProcessMessage(outbound)).thenReturn(outbound);
        stubSendAndExecuteCreatorReturningReply(reply);

        when(messageConverter.fromMessage(reply)).thenReturn("not-an-event");

        assertThatThrownBy(() -> client.postTrainingAction(cmd))
                .isInstanceOf(AggregatorUnavailableException.class)
                .hasMessageContaining("Unexpected reply type");
    }

    @Test
    void postTrainingAction_transportFailure_wrappedToUnavailable() {
        TrainingActionCommand cmd = new TrainingActionCommand();

        when(jmsTemplate.sendAndReceive(eq(JmsConfig.TRAINING_ACTION_CMD_Q), any(MessageCreator.class)))
                .thenThrow(new JmsException("broker down") {});

        assertThatThrownBy(() -> client.postTrainingAction(cmd))
                .isInstanceOf(AggregatorUnavailableException.class)
                .hasMessageContaining("JMS connection failure")
                .hasMessageContaining("broker down");
    }

    @Test
    void postTrainingAction_conversionFailure_wrappedToUnavailable() throws Exception {
        TrainingActionCommand cmd = new TrainingActionCommand();

        when(messageConverter.toMessage(any(), any()))
                .thenThrow(new JMSException("cannot convert"));

        stubSendAndExecuteCreatorReturningReply(reply);

        assertThatThrownBy(() -> client.postTrainingAction(cmd))
                .isInstanceOf(AggregatorUnavailableException.class)
                .hasMessageContaining("Failed to read JMS reply")
                .hasMessageContaining("cannot convert");
    }
}
