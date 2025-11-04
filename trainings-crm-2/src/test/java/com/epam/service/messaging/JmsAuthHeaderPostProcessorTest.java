package com.epam.service.messaging;

import com.epam.security.auth.ServiceTokenProvider;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JmsAuthHeaderPostProcessorTest {

    @Mock
    ServiceTokenProvider tokenProvider;

    @Mock
    Message jmsMessage;

    @InjectMocks
    JmsAuthHeaderPostProcessor postProcessor;

    @Test
    void postProcessMessage_setsAuthorizationHeader_andReturnsSameMessage() throws Exception {
        when(tokenProvider.getToken()).thenReturn("jwt-123");

        Message result = postProcessor.postProcessMessage(jmsMessage);

        verify(tokenProvider, times(1)).getToken();
        verify(jmsMessage, times(1))
                .setStringProperty("Authorization", "Bearer jwt-123");
        assertThat(result).isSameAs(jmsMessage);
        verifyNoMoreInteractions(tokenProvider, jmsMessage);
    }

    @Test
    void postProcessMessage_propagatesJmsException_fromSetProperty() throws Exception {
        when(tokenProvider.getToken()).thenReturn("jwt-err");
        doThrow(new JMSException("msg"))
                .when(jmsMessage)
                .setStringProperty("Authorization", "Bearer jwt-err");

        assertThatThrownBy(() -> postProcessor.postProcessMessage(jmsMessage))
                .isInstanceOf(JMSException.class)
                .hasMessageContaining("msg");
    }
}
